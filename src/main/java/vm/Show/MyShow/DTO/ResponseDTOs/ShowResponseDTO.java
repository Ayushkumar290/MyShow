package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ShowResponseDTO {
    private String id;
    private String movieId;
    private String screenId;
    private Instant startTime;
    private Instant endTime;
}
