package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import vm.Show.MyShow.DTO.RequestDTOs.MovieRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.MovieResponseDTO;
import vm.Show.MyShow.Models.Movies;
import vm.Show.MyShow.Repositories.MovieRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    public MovieResponseDTO addMovie(MovieRequestDTO movieDto) {
        Movies movie = new Movies();
        movie.setTitle(movieDto.getTitle());
        movie.setDescription(movieDto.getDescription());
        movie.setGenre(movieDto.getGenre());
        movie.setDurationMinutes(movieDto.getDurationMinutes());
        movie.setLanguage(movieDto.getLanguage());
        movie.setRating(movieDto.getRating());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setPosterUrl(movieDto.getPosterUrl());

        Movies savedMovie = movieRepository.save(movie);
        return convertToDTO(savedMovie);
    }
    public List<MovieResponseDTO>getAllMovies(){
        return movieRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public Optional<MovieResponseDTO> getById(String id){
        return movieRepository.findById(id)
                .map(this::convertToDTO);
    }
    public MovieResponseDTO convertToDTO(Movies movie) {
        MovieResponseDTO dto = new MovieResponseDTO();
        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setDescription(movie.getDescription());
        dto.setGenre(movie.getGenre());
        dto.setDurationMinutes(movie.getDurationMinutes());
        dto.setLanguage(movie.getLanguage());
        dto.setRating(movie.getRating());
        dto.setReleaseDate(movie.getReleaseDate());
        dto.setPosterUrl(movie.getPosterUrl());


        return dto;
    }
    public MovieResponseDTO updateMovie(String id, MovieRequestDTO movieDto) {
        Movies existingMovie = movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie not found"));
        existingMovie.setTitle(movieDto.getTitle());
        existingMovie.setDescription(movieDto.getDescription());
        existingMovie.setGenre(movieDto.getGenre());
        existingMovie.setDurationMinutes(movieDto.getDurationMinutes());
        existingMovie.setLanguage(movieDto.getLanguage());
        existingMovie.setRating(movieDto.getRating());
        existingMovie.setReleaseDate(movieDto.getReleaseDate());
        existingMovie.setPosterUrl(movieDto.getPosterUrl());

        Movies updatedMovie = movieRepository.save(existingMovie);
        return convertToDTO(updatedMovie);
    }
    public void deleteMovie(String id) {
        movieRepository.deleteById(id);
    }

}
