package vm.Show.MyShow.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vm.Show.MyShow.DTO.RequestDTOs.ShowRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.ShowResponseDTO;
import vm.Show.MyShow.Models.Show;
import vm.Show.MyShow.Services.ShowService;

import java.util.List;

@RestController
@RequestMapping("/api/show")
public class ShowController {

    @Autowired
    public ShowService showService;

    @PostMapping
    public ResponseEntity<ShowResponseDTO> addShow(@RequestBody ShowRequestDTO dto){
        ShowResponseDTO responseDTO = showService.addShow(dto);
        return ResponseEntity.ok(responseDTO);
    }
    @GetMapping
    public ResponseEntity<List<ShowResponseDTO>> getAllShows() {
        return ResponseEntity.ok(showService.getAllShow());
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowResponseDTO>> getShowsByMovie(@PathVariable String movieId) {
        return ResponseEntity.ok(showService.getShowsByMovieId(movieId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowResponseDTO> getShowById(@PathVariable String id) {
        return ResponseEntity.ok(showService.getShowById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShowResponseDTO> updateShow(@PathVariable String id, @RequestBody ShowRequestDTO dto) {
        ShowResponseDTO response = showService.updateShow(id, dto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteShow(@PathVariable String id) {
        showService.deleteShow(id);
        return ResponseEntity.ok().build();
    }

}
