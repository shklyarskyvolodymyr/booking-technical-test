package com.booking.technical.test.controller;

import com.booking.technical.test.dto.request.BookingRequest;
import com.booking.technical.test.dto.response.BookingResponse;
import com.booking.technical.test.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking management endpoints")
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a new booking")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest bookingRequest) {
        log.info("Received request to create booking for property: {}", bookingRequest.getPropertyId());
        BookingResponse response = bookingService.createBooking(bookingRequest);
        log.info("Booking created successfully with response id: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        log.debug("Received request to get booking with id: {}", id);
        return bookingService.findBookingById(id)
                .map(booking -> {
                    log.debug("Booking found and returning");
                    return ResponseEntity.ok(booking);
                })
                .orElseGet(() -> {
                    log.warn("Booking not found for id: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update booking dates and guest details")
    public ResponseEntity<BookingResponse> updateBooking(@PathVariable Long id,
                                                         @Valid @RequestBody BookingRequest bookingRequest) {
        log.info("Received request to update booking with id: {}", id);
        BookingResponse response = bookingService.updateBooking(id, bookingRequest);
        log.info("Booking updated successfully with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a booking from the system")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        log.info("Received request to delete booking with id: {}", id);
        bookingService.deleteBooking(id);
        log.info("Booking deleted successfully with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) {
        log.info("Received request to cancel booking with id: {}", id);
        bookingService.cancelBooking(id);
        log.info("Booking canceled successfully with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/rebook")
    @Operation(summary = "Rebook a canceled booking")
    public ResponseEntity<BookingResponse> rebookBooking(@PathVariable Long id) {
        log.info("Received request to rebook canceled booking with id: {}", id);
        BookingResponse response = bookingService.rebookBooking(id);
        log.info("Booking rebooked successfully with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/property/{propertyId}")
    @Operation(summary = "Get all bookings for a property")
    public ResponseEntity<List<BookingResponse>> getBookingsByProperty(@PathVariable Long propertyId) {
        log.debug("Received request to get all bookings for property: {}", propertyId);
        List<BookingResponse> bookings = bookingService.findBookingsByProperty(propertyId);
        log.debug("Returning {} bookings for property: {}", bookings.size(), propertyId);
        return ResponseEntity.ok(bookings);
    }
}