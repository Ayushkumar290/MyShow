package vm.Show.MyShow.Services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

// Use SpringBootTest to load the actual service and RedisTemplate configuration
@SpringBootTest
public class SeatLockRedisServiceConcurrentTest {

    @Autowired
    private SeatLockRedisService seatLockRedisService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_SHOW_ID = "S999";
    private static final String TEST_SEAT_CODE = "A1";
    private static final int NUM_THREADS = 10;
    private static final int TIMEOUT_SECONDS = 5;

    // Helper method to ensure a clean state before each test
    private void cleanupRedis() {
        // Find and delete any keys matching the test pattern
        redisTemplate.keys("seatlock:" + TEST_SHOW_ID + "*")
                .forEach(redisTemplate::delete);
    }

    // --- Concurrent Test Case: Ensure Only One Lock is Acquired ---

    @Test
    void onlyOneThreadShouldAcquireLockSuccessfully() throws InterruptedException {
        cleanupRedis();

        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);

        try {
            // 1. Setup: Create and submit concurrent tasks
            for (int i = 1; i <= NUM_THREADS; i++) {
                final String userId = "user" + i;

                executor.submit(() -> {
                    try {
                        // Wait for the latch to be released, ensuring near-simultaneous start
                        latch.await();

                        // 2. Action: Attempt to acquire the lock
                        boolean success = seatLockRedisService.lockSeats(
                                TEST_SHOW_ID, List.of(TEST_SEAT_CODE), userId
                        );

                        if (success) {
                            successCount.incrementAndGet();
                        }

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            // 3. Release the latch to start all threads at once
            latch.countDown();

            // 4. Wait for all threads to complete
            executor.shutdown();
            assertTrue(executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS),
                    "Threads did not complete in time.");

            // 5. Verification
            assertEquals(1, successCount.get(),
                    "Exactly one thread must succeed in acquiring the lock.");

            // Final check on Redis state: The key must exist and be owned by one of the users
            String lockKey = String.format("seatlock:%s:%s", TEST_SHOW_ID, TEST_SEAT_CODE);
            assertTrue(redisTemplate.hasKey(lockKey), "Lock key must exist in Redis.");

        } finally {
            executor.shutdownNow();
            cleanupRedis();
        }
    }
}