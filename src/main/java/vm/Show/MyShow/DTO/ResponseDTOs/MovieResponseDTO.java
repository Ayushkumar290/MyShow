package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MovieResponseDTO {
    private String id;
    private String title;
    private String description;
    private String genre;
    private Integer durationMinutes;
    private String language;
    private String rating;
    private LocalDate releaseDate;
    private String posterUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
