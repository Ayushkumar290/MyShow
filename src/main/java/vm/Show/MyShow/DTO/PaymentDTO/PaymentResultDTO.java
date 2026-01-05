package vm.Show.MyShow.DTO.PaymentDTO;

import lombok.Data;

@Data
public class PaymentResultDTO {

    private String bookingId;
    private String paymentStatus; // SUCCESS / FAILED
    private String message;

}
