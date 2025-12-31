package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
@Getter
@Setter
public class BookingResponseDTO {
    private String id;
    private String userId;
    private String showId;
    private List<String> seatNumbers;
    private String status;
    private Instant bookingTime;
}
