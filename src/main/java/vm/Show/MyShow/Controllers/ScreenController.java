package vm.Show.MyShow.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vm.Show.MyShow.DTO.RequestDTOs.ScreenRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.ScreenResponseDTO;
import vm.Show.MyShow.Models.Screen;
import vm.Show.MyShow.Services.ScreenService;

import java.util.List;

@RestController
@RequestMapping("/api/screen")
public class ScreenController {

    @Autowired
    private ScreenService screenService;

    @PostMapping
    public ResponseEntity<ScreenResponseDTO> addScreen(@RequestBody ScreenRequestDTO dto) {
        return ResponseEntity.ok(screenService.addScreen(dto));
    }

    @GetMapping
    public ResponseEntity<List<ScreenResponseDTO>> getAllScreens() {
        return ResponseEntity.ok(screenService.getAllScreens());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponseDTO> getScreenById(@PathVariable String id) {
        return ResponseEntity.ok(screenService.getScreenById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScreenResponseDTO> updateScreen(@PathVariable String id, @RequestBody ScreenRequestDTO dto) {
        return ResponseEntity.ok(screenService.updateScreen(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScreen(@PathVariable String id) {
        screenService.deleteScreen(id);
        return ResponseEntity.ok().build();
    }


}
