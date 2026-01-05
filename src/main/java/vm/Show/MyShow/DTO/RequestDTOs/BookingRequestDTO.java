    package vm.Show.MyShow.DTO.RequestDTOs;

    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotEmpty;
    import lombok.Getter;
    import lombok.Setter;

    import java.util.List;

    @Getter
    @Setter
    public class BookingRequestDTO {


        @NotBlank
        private String showId;

        @NotEmpty
        private List<String> seatNumbers;
    }
