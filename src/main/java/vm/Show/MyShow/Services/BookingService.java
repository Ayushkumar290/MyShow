package vm.Show.MyShow.Services;

import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vm.Show.MyShow.DTO.PaymentDTO.PaymentOrderDTO;
import vm.Show.MyShow.DTO.PaymentDTO.PaymentVarificationDTO;
import vm.Show.MyShow.DTO.RequestDTOs.BookingRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.BookingResponseDTO;
import vm.Show.MyShow.Enum.BookingStatus;
import vm.Show.MyShow.Enum.SeatStatus;
import vm.Show.MyShow.Models.Booking;
import vm.Show.MyShow.Models.Seat;
import vm.Show.MyShow.Models.Show;
import vm.Show.MyShow.Repositories.BookingRepository;
import vm.Show.MyShow.Repositories.ShowRepository;


import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BookingService {
    @Autowired
    private SeatLockRedisService seatLockRedisService;

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private  PaymentService paymentService;
    @Autowired
    private ShowRepository showRepository;
    private BookingResponseDTO convertToResponseDTO(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUserId());
        dto.setShowId(booking.getShowId());
        dto.setSeatNumbers(booking.getSeatNumbers());
        dto.setStatus(booking.getStatus().name());
        dto.setBookingTime(booking.getBookingTime());
        return dto;
    }

    public  String getUserId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    public List<BookingResponseDTO> getBookingsForCurrentUser() {
        String userId = getUserId();
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }


    public BookingResponseDTO getBookingById(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return convertToResponseDTO(booking);
    }
    @Transactional
    public PaymentOrderDTO createBooking(BookingRequestDTO bookingRequest) throws RazorpayException {
        List<String> seatsToBook = bookingRequest.getSeatNumbers();
        String showId = bookingRequest.getShowId();
        String userId = getUserId();

        // Attempt to lock seats in Redis
        boolean locked = seatLockRedisService.lockSeats(showId, seatsToBook, userId);
        if (!locked) {
            throw new RuntimeException("One or more seats are already booked or locked.");
        }

        Booking savedBooking = null;
        try {
            Show show = showRepository.findById(showId)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            double totalAmount = calculateTotalAmount(show, seatsToBook);

            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setShowId(showId);
            booking.setSeatNumbers(seatsToBook);
            booking.setStatus(BookingStatus.PENDING_PAYMENT);
            booking.setBookingTime(Instant.now());
            savedBooking = bookingRepository.save(booking);

            String orderId = paymentService.createOrder(savedBooking.getId(), totalAmount);
            savedBooking.setRazorpayOrderId(orderId);
            bookingRepository.save(savedBooking);

            PaymentOrderDTO response = new PaymentOrderDTO();
            response.setBookingId(savedBooking.getId());
            response.setRazorpayOrderId(orderId);
            response.setAmount(totalAmount);
            response.setCurrency("INR");
            return response;
        } catch (Exception e) {
            // Release Redis locks immediately if booking/payment order creation fails
            seatLockRedisService.unlockSeats(showId, seatsToBook, userId);
            if (savedBooking != null) {
                savedBooking.setStatus(BookingStatus.FAILED);
                bookingRepository.save(savedBooking);
            }
            throw e;
        }
    }

    private double calculateTotalAmount(Show show, List<String> seatsToBook) {
        Map<String,Seat> seatMap = show.getSeats().stream()
                .collect(Collectors.toMap(Seat::getSeatNumber, Function.identity()));
        double total = 0;
        for(String seatNum: seatsToBook){
            Seat seat = seatMap.get(seatNum);
            if(seat == null){
                throw new RuntimeException("Seat " + seatNum + " does not exist in this show.");
            }
            if(seat.getStatus() == SeatStatus.BOOKED){
                throw new RuntimeException("Seat " + seatNum + " is already booked.");
            }
            total = total + seat.getPrice();
        }

        return total;
    }

    @Transactional
    public BookingResponseDTO confirmBooking(PaymentVarificationDTO paymentDetails) throws RazorpayException {

        boolean isValid = paymentService.verifyPayment(
                paymentDetails.getRazorpayOrderId(),
                paymentDetails.getRazorpayPaymentId(),
                paymentDetails.getRazorpaySignature()
        );

        if(!isValid){
            throw new RuntimeException("Payment Verification Failed");
        }

        Booking booking = bookingRepository.findById(paymentDetails.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Show show = showRepository.findById(booking.getShowId()).get();
        List<Seat> showSeats = show.getSeats();
        for(String seatNum : booking.getSeatNumbers()){
            showSeats.stream()
                    .filter(s->s.getSeatNumber().equals(seatNum))
                    .findFirst()
                    .ifPresent(s->{
                        if (s.getStatus() == SeatStatus.BOOKED){
                            throw new RuntimeException("Seat " + seatNum + " is already permanently booked!");
                        }
                        s.setStatus(SeatStatus.BOOKED);
                    });
        }
        show.setSeats(showSeats);
        showRepository.save(show);
        booking.setStatus(BookingStatus.CONFIRMED);
        Booking savedBooking = bookingRepository.save(booking);

        seatLockRedisService.unlockSeats(booking.getShowId(),booking.getSeatNumbers(), booking.getUserId());

        return convertToResponseDTO(savedBooking);
    }

    @Transactional
    public BookingResponseDTO cancelBooking(String bookingId){
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (BookingStatus.CANCELLED.name().equalsIgnoreCase(String.valueOf(booking.getStatus()))){
            throw new RuntimeException("Booking already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        Show show = showRepository.findById(booking.getShowId())
                .orElseThrow(() -> new RuntimeException("Show not found"));
        List<Seat> showSeats = show.getSeats();
        for (String seatNum : booking.getSeatNumbers()) {
            showSeats.stream()
                    .filter(s -> s.getSeatNumber().equals(seatNum))
                    .findFirst()
                    .ifPresent(s -> s.setStatus(SeatStatus.AVAILABLE)); // Mark as Available
        }
        show.setSeats(showSeats);
        showRepository.save(show);

        seatLockRedisService.unlockSeats(booking.getShowId(), booking.getSeatNumbers(),booking.getUserId());

        return convertToResponseDTO(booking);
    }

}
