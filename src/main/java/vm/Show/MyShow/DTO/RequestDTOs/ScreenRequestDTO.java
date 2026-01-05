package vm.Show.MyShow.DTO.RequestDTOs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScreenRequestDTO {
    @NotBlank
    private String name;

    @NotNull(message = "Total rows is required")
    @Min(value = 1, message = "Must have at least 1 row")
    private Integer totalRows; // e.g., 10 (Rows A to J)

    @NotNull(message = "Total columns is required")
    @Min(value = 1, message = "Must have at least 1 column")
    private Integer totalColumns; // e.g., 12 (Seats 1 to 12)

    @NotNull(message = "Default seat price is required")
    @Min(value = 0, message = "Price cannot be negative")
    private Double defaultPrice;

}
