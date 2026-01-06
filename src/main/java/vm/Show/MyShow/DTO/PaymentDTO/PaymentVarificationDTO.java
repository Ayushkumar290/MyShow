package vm.Show.MyShow.DTO.PaymentDTO;

import lombok.Data;

@Data
public class PaymentVarificationDTO{
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
    private String BookingId;

}
