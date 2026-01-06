package vm.Show.MyShow.Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.ParameterResolutionDelegate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vm.Show.MyShow.Enum.BookingStatus;
import vm.Show.MyShow.Models.Booking;
import vm.Show.MyShow.Repositories.BookingRepository;
import vm.Show.MyShow.Services.BookingService;
import vm.Show.MyShow.Services.SeatLockRedisService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component

public class BookingCleanupScheduler {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private SeatLockRedisService seatLockRedisService;

    @Scheduled(fixedRate = 60000) //Run every time
    public void cancelPendingBookings(){
        Instant cutOffTime = Instant.now().minus(10, ChronoUnit.MINUTES);

        List<Booking> expiredBookings = bookingRepository.findByStatusAndBookingTimeBefore(BookingStatus.PENDING_PAYMENT, cutOffTime);

        for(Booking b :expiredBookings){
            b.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(b);
            seatLockRedisService.unlockSeats(b.getShowId(),b.getSeatNumbers(),b.getUserId());
        }

    }

}
