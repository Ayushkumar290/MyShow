package vm.Show.MyShow.Controllers;

import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vm.Show.MyShow.Enum.BookingStatus;
import vm.Show.MyShow.Models.Booking;
import vm.Show.MyShow.Services.PaymentService;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    public PaymentService paymentService;

    public Booking booking;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String,Object> data)  {

        try {
            int amt =  Integer.parseInt(data.get("Amount").toString());
            String orderResponse = paymentService.createOrder(amt);
            return ResponseEntity.ok(orderResponse);
        }
        catch (RazorpayException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String,String> data) throws RazorpayException {
        try {
            String orderId = data.get("razorpay_order_id");
            String paymentId = data.get("razorpay_payment_id");
            String signature = data.get("razorpay_signature");

            boolean isValid = paymentService.veriftPayment(orderId,paymentId,signature);
            if (isValid) {

                booking.setStatus(BookingStatus.CONFIRMED);

                return ResponseEntity.ok("Payment Successful");
            } else {
                return ResponseEntity.badRequest().body("Payment Verification Failed");
            }
        } catch (RazorpayException e) {
            return ResponseEntity.badRequest().body("Error verifying payment: " + e.getMessage());
        }


    }
}
