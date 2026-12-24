package dev.nklogs.booking.core;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NaiveBookingServiceTest {
    @Test
    void concurrentCheckThenInsertCanCreateTwoBookingsForOneSeat() throws Exception {
        CountDownLatch bothCheckedAvailable = new CountDownLatch(2);
        CountDownLatch allowInsert = new CountDownLatch(1);
        NaiveBookingService service = new NaiveBookingService(Clock.systemUTC(), () -> {
            bothCheckedAvailable.countDown();
            try {
                if (!allowInsert.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to release both buyers");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        });
        UUID seatId = UUID.randomUUID();

        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> service.book(seatId, "buyer-1"));
            var second = pool.submit(() -> service.book(seatId, "buyer-2"));
            assertTrue(bothCheckedAvailable.await(5, TimeUnit.SECONDS));
            allowInsert.countDown();
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);
        }

        // The map ends with one visible row, but both clients received success.
        assertEquals(1, service.snapshot().size());
    }
}
