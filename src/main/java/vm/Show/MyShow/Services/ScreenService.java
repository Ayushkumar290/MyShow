package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.DTO.RequestDTOs.ScreenRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.ScreenResponseDTO;
import vm.Show.MyShow.Enum.SeatStatus;
import vm.Show.MyShow.Enum.SeatType;
import vm.Show.MyShow.Models.Screen;
import vm.Show.MyShow.Models.Seat;
import vm.Show.MyShow.Repositories.ScreenRepository;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ScreenService {

    @Autowired
    private ScreenRepository screenRepository;


    public Screen addScreen(ScreenRequestDTO  dto) {
        Screen screen = new Screen();
        screen.setName(dto.getName());

        List<Seat> layout = generateSeatLayout(
                dto.getTotalRows(),
                dto.getTotalColumns(),
                dto.getDefaultPrice()
        );
        screen.setSeatLayout(layout);

        return screenRepository.save(screen);
    }
    private List<Seat>  generateSeatLayout(int rows,int col, double price){
        List<Seat> seats = new ArrayList<>();
        for(int i = 0 ; i < rows; i++){
            char rowLabel   = (char)('A' +i);

            for(int j = 0;j < col;j++ ){
                String seatNumber = "" + rowLabel +j;
                Seat seat = new Seat();
                seat.setSeatNumber(seatNumber);
                seat.setRow(String.valueOf(rowLabel));
                seat.setNumber(j);
                seat.setPrice(price);
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setType(SeatType.REGULAR);
                seats.add(seat);


            }

        }
        return seats;
    }

    public ScreenResponseDTO updateScreen(String id, ScreenRequestDTO dto) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen not found"));
        screen.setName(dto.getName());
        screen.setTotalSeats(dto.getTotalSeats());
        Screen updated = screenRepository.save(screen);
        return convertToDTO(updated);
    }

    public void deleteScreen(String id) {
        screenRepository.deleteById(id);
    }

}
