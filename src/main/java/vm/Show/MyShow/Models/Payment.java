package vm.Show.MyShow.Models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.yaml.snakeyaml.events.Event;
import vm.Show.MyShow.Enum.PaymentStatus;

@Document(collection = "payments")
public class Payment {
    @Id
    private String id;
    private String bookingId;
    private double amount;
    private String razorpayOrderId;
    private PaymentStatus status;
}
