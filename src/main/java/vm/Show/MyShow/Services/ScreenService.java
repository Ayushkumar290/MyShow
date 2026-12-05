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

import java.util.ArrayList;
import java.util.List;

@Service
public class ScreenService {

    @Autowired
    private ScreenRepository screenRepository;

    public ScreenResponseDTO convertToDto(Screen screen){

        ScreenResponseDTO dto = new ScreenResponseDTO();
        dto.setId(screen.getId());
        dto.setName(screen.getName());

        if(screen.getSeatLayout() != null && !screen.getSeatLayout().isEmpty()) {
           int maxRowChar = screen.getSeatLayout().stream()
                   .mapToInt(s->s.getRow().charAt(0))
                   .max()
                   .orElse('A');

           int maxColChar = screen.getSeatLayout().stream()
                   .mapToInt(Seat::getNumber)
                   .max()
                   .orElse(0);
           dto.setTotalRows(maxRowChar - 'A' +1);
           dto.setTotalColumns(maxColChar);
           dto.setSeatLayout(screen.getSeatLayout());

        }else{
            dto.setTotalRows(0);
            dto.setTotalColumns(0);
            dto.setSeatLayout(new ArrayList<>());
        }
        return dto;
    }

    public ScreenResponseDTO addScreen(ScreenRequestDTO  dto) {
        Screen screen = new Screen();
        screen.setName(dto.getName());

        List<Seat> layout = generateSeatLayout(
                dto.getTotalRows(),
                dto.getTotalColumns(),
                dto.getDefaultPrice()
        );
        screen.setSeatLayout(layout);
        Screen savedScreen = screenRepository.save(screen);

        return convertToDto(savedScreen);
    }
    private List<Seat>  generateSeatLayout(int rows,int col, double price){
        List<Seat> seats = new ArrayList<>();
        for(int i = 0 ; i < rows; i++){
            char rowLabel   = (char)('A' +i);

            for(int j = 1;j <= col;j++ ){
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
        int currentRows = 0;
        int currentCols = 0;

        // calculate current dimensions using the same logic as convertToDto

        if (screen.getSeatLayout() != null && !screen.getSeatLayout().isEmpty()) {
            int maxRowChar = screen.getSeatLayout().stream()
                    .mapToInt(s -> s.getRow().charAt(0)).max().orElse('A');
            currentRows = maxRowChar - 'A' + 1;

            currentCols = screen.getSeatLayout().stream()
                    .mapToInt(Seat::getNumber).max().orElse(0);
        }

        if (dto.getTotalRows() != currentRows || dto.getTotalColumns() != currentCols) {
            List<Seat> newLayout = generateSeatLayout(
                    dto.getTotalRows(),
                    dto.getTotalColumns(),
                    dto.getDefaultPrice()
            );
            screen.setSeatLayout(newLayout);
        }

        Screen updated = screenRepository.save(screen);
        return convertToDto(updated);

    }

    public void deleteScreen(String id) {
        screenRepository.deleteById(id);
    }

}
