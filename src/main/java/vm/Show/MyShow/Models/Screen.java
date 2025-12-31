package vm.Show.MyShow.Models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "screens")
public class Screen {
    @Id
    private String id;

    @NotBlank(message = "Screen name is required")
    private String name;

    @NotNull(message = "Total seats required")
    @Min(value = 1, message = "Screen must have at least one seat")
    private Integer totalSeats;


}