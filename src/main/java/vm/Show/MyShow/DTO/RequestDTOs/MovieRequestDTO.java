package vm.Show.MyShow.DTO.RequestDTOs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vm.Show.MyShow.Enum.Roles;
import vm.Show.MyShow.Models.Screen;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MovieRequestDTO {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Genre is required")
    private String genre;

    private Set<Roles> role ;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration should be at least 1 minute")
    private Integer durationMinutes;

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Rating is required")
    private String rating;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;


    @NotBlank(message = "Poster URL is required")
    private String posterUrl;
}
