package dev.nklogs.booking.core;

import java.util.UUID;

public final class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(UUID seatId) {
        super("Seat is not available: " + seatId);
    }
}
