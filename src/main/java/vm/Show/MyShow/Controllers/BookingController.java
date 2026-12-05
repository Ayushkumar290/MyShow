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
import java.util.Map;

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
    public ResponseEntity<?> createBooking(@RequestBody BookingRequestDTO bookingRequest) {
        try {
            PaymentOrderDTO response = bookingService.createBooking(bookingRequest);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(Map.of("message", "Razorpay error: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage() != null ? e.getMessage() : "Booking creation failed"));
        }
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> confirmBooking(@RequestBody PaymentVarificationDTO paymentDetails) {
        try {
            BookingResponseDTO responseDTO = bookingService.confirmBooking(paymentDetails);
            return ResponseEntity.ok(responseDTO);
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body(Map.of("message", "Razorpay verification error: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage() != null ? e.getMessage() : "Booking confirmation failed"));
        }
    }

    @PutMapping("/cancel/{bookingId}")
    public ResponseEntity<?> cancelBooking(@PathVariable String bookingId) {
        try {
            BookingResponseDTO cancelledBooking = bookingService.cancelBooking(bookingId);
            return ResponseEntity.ok(cancelledBooking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage() != null ? e.getMessage() : "Cancellation failed"));
        }
    }
}
