package vm.Show.MyShow.Models;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "screens")
public class Screen {
    @Id
    private String id;

    @NotBlank(message = "Screen name is required")
    private String name;

    private List<Seat> seatLayout;


}