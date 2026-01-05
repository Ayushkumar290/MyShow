package vm.Show.MyShow.DTO.PaymentDTO;

import lombok.Data;

@Data
public class PaymentOrderDTO {
    private String bookingId;
    private String razorpayOrderId;
    private double amount;
    private String currency;
}
