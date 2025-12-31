package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vm.Show.MyShow.DTO.RequestDTOs.ScreenRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.ScreenResponseDTO;
import vm.Show.MyShow.Models.Screen;
import vm.Show.MyShow.Repositories.ScreenRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ScreenService {

    @Autowired
    private ScreenRepository screenRepository;

    private ScreenResponseDTO convertToDTO(Screen screen) {
        ScreenResponseDTO dto = new ScreenResponseDTO();
        dto.setId(screen.getId());
        dto.setName(screen.getName());
        dto.setTotalSeats(screen.getTotalSeats());
        return dto;
    }

    public ScreenResponseDTO addScreen(ScreenRequestDTO  dto) {
        Screen screen = new Screen();
        screen.setName(dto.getName());
        screen.setTotalSeats(dto.getTotalSeats());
        Screen saved = screenRepository.save(screen);
        return convertToDTO(saved);
    }

    public List<ScreenResponseDTO> getAllScreens() {
        return screenRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    public ScreenResponseDTO getScreenById(String id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Screen not found"));
        return convertToDTO(screen);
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
