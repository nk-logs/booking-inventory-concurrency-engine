package dev.nklogs.booking.core;

import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Baseline only: availability check and insert are intentionally separate.
 * The synchronization hook makes the race deterministic in the demonstration test.
 */
public final class NaiveBookingService {
    private final Map<UUID, Booking> bookings = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Runnable afterAvailabilityCheck;

    public NaiveBookingService(Clock clock) {
        this(clock, () -> { });
    }

    public NaiveBookingService(Clock clock, Runnable afterAvailabilityCheck) {
        this.clock = clock;
        this.afterAvailabilityCheck = afterAvailabilityCheck;
    }

    public Booking book(UUID seatId, String buyerId) {
        if (bookings.containsKey(seatId)) {
            throw new SeatUnavailableException(seatId);
        }
        afterAvailabilityCheck.run();
        Booking booking = new Booking(UUID.randomUUID(), seatId, buyerId, clock.instant());
        bookings.put(seatId, booking);
        return booking;
    }

    public Map<UUID, Booking> snapshot() {
        return Map.copyOf(bookings);
    }
}
