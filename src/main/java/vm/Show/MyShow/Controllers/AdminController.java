package vm.Show.MyShow.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vm.Show.MyShow.DTO.RequestDTOs.MovieRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.MovieResponseDTO;
import vm.Show.MyShow.Services.MovieService;
import vm.Show.MyShow.Services.UserService;

@RestController
@RequestMapping("api/admin")

@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private MovieService movieService;
    @Autowired
    private UserService userService;
    @PostMapping("/movies")
    public ResponseEntity<MovieResponseDTO> createNewMovie(@RequestBody MovieRequestDTO movieDto) {
        MovieResponseDTO movieResponseDTO = movieService.addMovie(movieDto);

        return  ResponseEntity.status(201).body(movieResponseDTO);
    }

    @PutMapping("/movies/{id}")
    public ResponseEntity<MovieResponseDTO> updateMovies(@PathVariable String id, @RequestBody MovieRequestDTO movieRequestDTO){
        MovieResponseDTO update = movieService.updateMovie(id,movieRequestDTO);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable String id){
        movieService.deleteMovie(id);
        return ResponseEntity.ok("Movie Deleted Successfully");
    }
}
