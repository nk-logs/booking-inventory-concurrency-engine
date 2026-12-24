package dev.nklogs.booking.core;

import java.time.Instant;
import java.util.UUID;

public record Booking(UUID id, UUID seatId, String buyerId, Instant createdAt) { }
