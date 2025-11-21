package com.booking.technical.test.service;

import com.booking.technical.test.domain.entity.Booking;
import com.booking.technical.test.dto.request.BookingRequest;
import com.booking.technical.test.dto.response.BookingResponse;

import java.util.List;
import java.util.Optional;

public interface BookingService {
    BookingResponse createBooking(BookingRequest bookingRequest);

    Optional<BookingResponse> findBookingById(Long id);

    BookingResponse updateBooking(Long id, BookingRequest bookingRequest);

    void deleteBooking(Long id);

    void cancelBooking(Long id);

    BookingResponse rebookBooking(Long id);

    List<BookingResponse> findBookingsByProperty(Long propertyId);

    void validateBookingDates(Long propertyId, java.time.LocalDate startDate, java.time.LocalDate endDate, Long bookingIdToExclude);
}