package vm.Show.MyShow.DTO.ResponseDTOs;

import lombok.Getter;
import lombok.Setter;
import vm.Show.MyShow.Models.Seat;

import java.util.List;

@Getter
@Setter
public class ScreenResponseDTO {
    private String id;
    private String name;
    private int totalRows;
    private int totalColumns;
    private List<Seat> seatLayout;
}
