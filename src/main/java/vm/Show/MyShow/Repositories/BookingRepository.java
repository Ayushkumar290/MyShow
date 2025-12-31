package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import vm.Show.MyShow.Models.Booking;

import java.util.List;

public interface BookingRepository extends MongoRepository<Booking,String> {
    List<Booking> findByUserId(String userId);
}
