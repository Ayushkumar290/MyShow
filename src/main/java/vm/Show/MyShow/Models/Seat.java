package vm.Show.MyShow.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vm.Show.MyShow.Enum.SeatStatus;
import vm.Show.MyShow.Enum.SeatType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Seat {
    private String seatNumber; // "A1", "B4"
    private String row;        // "A"
    private int number;

    private SeatType type;     // VIP or REGULAR
    private double price;      // Base price (can be overridden in Show)
    private SeatStatus status;

    public Seat(Seat original){
        this.seatNumber = original.seatNumber;
        this.row = original.row;
        this.number = original.number;
        this.type = original.type;
        this.price = original.price;
        this.status = original.status;

    }
}
