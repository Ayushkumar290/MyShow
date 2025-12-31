package vm.Show.MyShow.DTO.RequestDTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ShowRequestDTO {
    @NotBlank(message = "Movie ID is required")
    private String movieId;

    @NotBlank(message = "Screen ID is required")
    private String screenId;

    @NotNull(message = "Start time is required")
    private Instant startTime;

    @NotNull(message = "End time is required")
    private Instant endTime;
}
