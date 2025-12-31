    package vm.Show.MyShow.Services;

    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.data.redis.core.RedisTemplate;
    import org.springframework.data.redis.core.script.DefaultRedisScript;
    import org.springframework.data.redis.core.script.RedisScript;
    import org.springframework.stereotype.Service;


    import java.util.ArrayList;
    import java.util.Collection;
    import java.util.Collections;
    import java.util.List;
    import java.util.concurrent.TimeUnit;
    import java.util.stream.Collectors;

    @Service
    public class SeatLockRedisService {

        @Autowired
        private RedisTemplate<String,Object> redisTemplate;

        private static final long LOCK_EXPIRATION_SECONDS = 600; // 10 minutes TTL
        private static final String UNLOCK_LUA = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        private static final String MULTI_DELETE_LUA =
                "return redis.call('del', unpack(KEYS))";



        private static final String BOOKED_SEATS_KEY = "showtime:%s:booked_seats";
        private String getKey(String showId,String seatNumber){
            return String.format("seatlock:%s:%s",showId,seatNumber);

        }
        // =======CORE METHODS========
        //check if seat locked or not
        public boolean isSeatLocked(String showId, String seatNumber) {
            return redisTemplate.hasKey(getKey(showId, seatNumber));
        }
        public boolean isSeatPermanentlyBooked(String showId, String seatNumber) {
            String key = String.format(BOOKED_SEATS_KEY, showId);
            // SISMEMBER command: Checks if a value is a member of a Set.
            return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, seatNumber));
        }
        private void releaseAcquiredLocks(List<String> acquiredKeys) {
            if(!acquiredKeys.isEmpty()){
                RedisScript<Long> script = new DefaultRedisScript<>(MULTI_DELETE_LUA, Long.class);
                redisTemplate.execute(script, acquiredKeys);
            }
        }
        public boolean lockSeats(String showId, List<String> seatNumbers, String userId){
            List<String>acquiredKeys = new ArrayList<>();

            for (String seat:seatNumbers){
                String key = getKey(showId,seat);

                if (isSeatPermanentlyBooked(showId, seat)) {
                    releaseAcquiredLocks(acquiredKeys);
                    return false;
                }


                Boolean success = redisTemplate.opsForValue().setIfAbsent(key,userId,LOCK_EXPIRATION_SECONDS, TimeUnit.SECONDS);
                if(Boolean.TRUE.equals(success)){
                    acquiredKeys.add(key);
                }else {
                    if(!acquiredKeys.isEmpty()){
                        // Use Lua script for atomic deletion of all acquired keys
                        RedisScript<Long> script = new DefaultRedisScript<>(MULTI_DELETE_LUA, Long.class);

                        // KEYS = acquiredKeys, ARGV is empty for this script
                        redisTemplate.execute(script, acquiredKeys);
                    }
                    return false;
                }
            }
            return true;
        }
        public void unlockSeats(String showId, List<String> seatNumbers, String userId) {
            seatNumbers.stream()
                    .map(seat->getKey(showId,seat))
                    .forEach(key->safeUnloack(key,userId));
        }

        private Long safeUnloack(String key, String userId) {
            RedisScript<Long> script = new DefaultRedisScript<>(UNLOCK_LUA, Long.class);
            // KEYS[1] = key, ARGV[1] = userId
            return  redisTemplate.execute(
                    script,
                    Collections.singletonList(key),
                    userId
            );
        }

        public void markSeatsAsBooked(String showId,List<String> seatNumbers){
            String key = String.format(BOOKED_SEATS_KEY,showId);
            redisTemplate.opsForSet().add(key,seatNumbers.toArray());
        }
        public void freeUpSeats(String showId,List<String> seatNumbers){
            String key = String.format(BOOKED_SEATS_KEY,showId);
            redisTemplate.opsForSet().remove(key,seatNumbers.toArray());
        }
        public Collection<Object> getPermanentlyBookedSeats(String showId) {
            String key = String.format(BOOKED_SEATS_KEY, showId);
            return redisTemplate.opsForSet().members(key);
        }

    }
