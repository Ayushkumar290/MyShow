package vm.Show.MyShow.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class Show {
    @Id
    private String id;

    @NotBlank
    private String movieId;  // Reference to Movies

    @NotBlank
    private String screenId; // Reference to Screen

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;

    private List<Seat> seats;


}
