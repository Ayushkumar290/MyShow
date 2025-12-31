package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.DTO.RequestDTOs.BookingRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.BookingResponseDTO;
import vm.Show.MyShow.Enum.BookingStatus;
import vm.Show.MyShow.Models.Booking;
import vm.Show.MyShow.Repositories.BookingRepository;


import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {
    @Autowired
    private SeatLockRedisService seatLockRedisService;

    @Autowired
    private BookingRepository bookingRepository;

    private BookingResponseDTO convertToResponseDTO(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUserId());
        dto.setShowId(booking.getShowId());
        dto.setSeatNumbers(booking.getSeatNumbers());
        dto.setStatus(String.valueOf(BookingStatus.valueOf(booking.getStatus().name().toUpperCase())));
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

    public BookingResponseDTO createBooking(BookingRequestDTO bookingRequest){
        List<String> seatsToBook = bookingRequest.getSeatNumbers();
        String showId = bookingRequest.getShowId();
        String userId = getUserId();
        // Attempt to lock seats in Redis
        boolean locked = seatLockRedisService.lockSeats(showId,seatsToBook,userId);
        if(!locked){
            throw new RuntimeException("One  or more seats are already booked or locked.");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setShowId(showId);
        booking.setSeatNumbers(seatsToBook);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookingTime(Instant.now());
        Booking savedBooking =  bookingRepository.save(booking);

        seatLockRedisService.unlockSeats(showId,seatsToBook,userId);

        return convertToResponseDTO(savedBooking);

    }

    public BookingResponseDTO cancelBooking(String bookingId){
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (BookingStatus.CANCELLED.name().equalsIgnoreCase(String.valueOf(booking.getStatus()))){
            throw new RuntimeException("Booking already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        seatLockRedisService.unlockSeats(booking.getShowId(), booking.getSeatNumbers(),booking.getUserId());

        return convertToResponseDTO(booking);
    }

}
