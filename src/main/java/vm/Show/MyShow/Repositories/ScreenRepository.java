package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vm.Show.MyShow.Models.Screen;

@Repository
public interface ScreenRepository extends MongoRepository<Screen,String> {


}
