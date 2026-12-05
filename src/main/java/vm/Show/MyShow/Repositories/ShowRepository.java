package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import vm.Show.MyShow.Models.Show;

import java.util.List;

public interface ShowRepository extends MongoRepository<Show,String> {
    List<Show> findByMovieId(String movieId);
}
