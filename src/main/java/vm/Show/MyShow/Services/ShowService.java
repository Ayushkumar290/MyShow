package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.DTO.RequestDTOs.ScreenRequestDTO;
import vm.Show.MyShow.DTO.RequestDTOs.ShowRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.ShowResponseDTO;
import vm.Show.MyShow.Enum.SeatStatus;
import vm.Show.MyShow.Models.Screen;
import vm.Show.MyShow.Models.Seat;
import vm.Show.MyShow.Models.Show;
import vm.Show.MyShow.Repositories.ScreenRepository;
import vm.Show.MyShow.Repositories.ShowRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowService {
    @Autowired
    public ShowRepository showRepository;
    @Autowired
    public ScreenRepository screenRepository;


    private ShowResponseDTO convertToDTO(Show show) {
        ShowResponseDTO dto = new ShowResponseDTO();
        dto.setId(show.getId());
        dto.setMovieId(show.getMovieId());
        dto.setScreenId(show.getScreenId());
        dto.setStartTime(show.getStartTime());
        dto.setEndTime(show.getEndTime());
        dto.setSeats(show.getSeats());
        return dto;
    }
    public ShowResponseDTO addShow(ShowRequestDTO dto) {
        // Validate no conflicting show times for this screen (implement conflict check method)
        Screen screen = screenRepository.findById(dto.getScreenId())
                .orElseThrow(()->new RuntimeException("Screen not found with ID: " + dto.getScreenId()));


        Show show = new Show();
        show.setMovieId(dto.getMovieId());
        show.setScreenId(dto.getScreenId());
        show.setStartTime(dto.getStartTime());
        show.setEndTime(dto.getEndTime());

        if(screen.getSeatLayout() == null || screen.getSeatLayout().isEmpty()){
            throw new RuntimeException("The selected screen has no seats defined!");
        }
        List<Seat> showSeats = screen.getSeatLayout().stream()
                        .map(seat->{
                            Seat newSeat = new Seat(seat);

                            if(seat.getStatus()!= SeatStatus.AVAILABLE){
                                newSeat.setStatus(SeatStatus.BLOCKED);
                            }else {
                                newSeat.setStatus(SeatStatus.AVAILABLE);
                            }
                            return newSeat;

                        })
                                .collect(Collectors.toList());
        show.setSeats(showSeats);

        Show saved = showRepository.save(show);
        return convertToDTO(saved);
    }
    public void deleteShow(String id){
        showRepository.deleteById(id);
    }
    public List<ShowResponseDTO> getAllShow(){
        return showRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public List<ShowResponseDTO> getShowsByMovieId(String movieId) {
        return showRepository.findByMovieId(movieId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public ShowResponseDTO getShowById(String id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));
        return convertToDTO(show);
    }
    public ShowResponseDTO updateShow(String id, ShowRequestDTO dto) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));
        show.setMovieId(dto.getMovieId());
        show.setScreenId(dto.getScreenId());
        show.setStartTime(dto.getStartTime());
        show.setEndTime(dto.getEndTime());
        Show updated = showRepository.save(show);
        return convertToDTO(updated);
    }
}
