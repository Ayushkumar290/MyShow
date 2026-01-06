package vm.Show.MyShow.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import vm.Show.MyShow.Enum.BookingStatus;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class Booking {
    @Id
    private String id;

    @NotBlank
    private String userId;  // Reference to User

    @NotBlank
    private String showId;  // Reference to Show

    @NotNull
    private List<String> seatNumbers;  // List of seat numbers chosen for booking

    @NotBlank
    private BookingStatus status;  // E.g., "PENDING", "CONFIRMED", "CANCELLED"

    @NotNull
    private Instant bookingTime;

    @NotNull
    private String razorpayOrderId;
}
