package vm.Show.MyShow.Repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import vm.Show.MyShow.Enum.BookingStatus;
import vm.Show.MyShow.Models.Booking;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends MongoRepository<Booking,String> {


    Optional<Booking> findByRazorpayOrderId(String razorpayOrderId);

    List<Booking> findByUserId(String userId);
    List<Booking> findByStatusAndBookingTimeBefore(BookingStatus status, Instant bookingTime);

}
