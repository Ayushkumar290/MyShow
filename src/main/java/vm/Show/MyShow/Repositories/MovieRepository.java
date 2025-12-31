package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vm.Show.MyShow.Models.Movies;
@Repository
public interface MovieRepository extends MongoRepository<Movies,String> {

}
