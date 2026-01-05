package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.Getter;
import lombok.Setter;
import vm.Show.MyShow.Models.Seat;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class ShowResponseDTO {
    private String id;
    private String movieId;
    private String screenId;
    private Instant startTime;
    private Instant endTime;

    private List<Seat> seats;

}
