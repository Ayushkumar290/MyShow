package vm.Show.MyShow.Services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import netscape.javascript.JSObject;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.Models.Booking;

@Service
public class PaymentService {

    @Autowired
    private RazorpayClient razorpayClient;


    @Value("${razorpay.key.secret}")
    private String keySecret;

    public String createOrder(String bookingId,double amount) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", (int) Math.round(amount * 100));
        orderRequest.put("currency","INR");
        orderRequest.put("receipt",bookingId);

        Order order = razorpayClient.orders.create(orderRequest);
        return order.get("id");

    }

    public boolean verifyPayment(String orderId,String paymentId,String signature) throws RazorpayException {
        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        return Utils.verifyPaymentSignature(options,keySecret);

    }
}
