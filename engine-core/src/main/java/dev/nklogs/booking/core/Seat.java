package dev.nklogs.booking.core;

import java.util.UUID;

public record Seat(UUID id, UUID eventId, String section, String label) { }
