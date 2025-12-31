package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import vm.Show.MyShow.Models.Show;

public interface ShowRepository extends MongoRepository<Show,String> {

}
