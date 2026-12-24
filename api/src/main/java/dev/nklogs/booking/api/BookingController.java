package dev.nklogs.booking.api;

import dev.nklogs.booking.core.Booking;
import dev.nklogs.booking.core.NaiveBookingService;
import dev.nklogs.booking.core.SeatUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final NaiveBookingService bookingService = new NaiveBookingService(Clock.systemUTC());

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@RequestBody BookingRequest request) {
        try {
            Booking booking = bookingService.book(request.seatId(), request.buyerId());
            return new BookingResponse(booking.id(), booking.seatId(), booking.buyerId(), booking.createdAt());
        } catch (SeatUnavailableException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    public record BookingRequest(UUID seatId, String buyerId) { }
    public record BookingResponse(UUID id, UUID seatId, String buyerId, java.time.Instant createdAt) { }
}
