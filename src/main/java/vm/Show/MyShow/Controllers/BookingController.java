package vm.Show.MyShow.Controllers;

import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vm.Show.MyShow.DTO.PaymentDTO.PaymentOrderDTO;
import vm.Show.MyShow.DTO.PaymentDTO.PaymentVarificationDTO;
import vm.Show.MyShow.DTO.RequestDTOs.BookingRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.BookingResponseDTO;

import vm.Show.MyShow.Services.BookingService;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable String id){
        BookingResponseDTO booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(booking);

    }

    @GetMapping("/me")
    public ResponseEntity<List<BookingResponseDTO>> getMyBookings() {
        List<BookingResponseDTO> bookings = bookingService.getBookingsForCurrentUser();
        return ResponseEntity.ok(bookings);
    }


    @PostMapping("/create")
    public ResponseEntity<PaymentOrderDTO> createBooking(@RequestBody BookingRequestDTO bookingRequest) {
        try {
            PaymentOrderDTO response = bookingService.createBooking(bookingRequest);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.internalServerError().build();
        }
        catch (RuntimeException e){
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/confirm")
    public ResponseEntity<BookingResponseDTO> confirmBooking(@RequestBody PaymentVarificationDTO paymentDetails)  {
        try {
            BookingResponseDTO responseDTO = bookingService.confirmBooking(paymentDetails);
            return ResponseEntity.ok(responseDTO);
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(null);
        }catch (RuntimeException e){
            return ResponseEntity.status(400).body(null);
        }
    }

    @PutMapping("/cancel/{bookingId}")
    public ResponseEntity<BookingResponseDTO> cancelBooking(@PathVariable String id) {
        try {
            BookingResponseDTO cancelledBooking = bookingService.cancelBooking(id);
            return ResponseEntity.ok(cancelledBooking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
