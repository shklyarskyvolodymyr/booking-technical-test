package com.booking.technical.test.service.impl;

import com.booking.technical.test.domain.entity.Booking;
import com.booking.technical.test.domain.entity.Block;
import com.booking.technical.test.domain.entity.Guest;
import com.booking.technical.test.domain.enums.BookingStatus;
import com.booking.technical.test.dto.request.BookingRequest;
import com.booking.technical.test.dto.request.GuestRequest;
import com.booking.technical.test.dto.response.BookingResponse;
import com.booking.technical.test.exception.BookingException;
import com.booking.technical.test.exception.OverlapException;
import com.booking.technical.test.mapper.BookingMapper;
import com.booking.technical.test.repository.BookingRepository;
import com.booking.technical.test.repository.BlockRepository;
import com.booking.technical.test.service.BookingService;
import com.booking.technical.test.service.GuestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final BlockRepository blockRepository;
    private final GuestService guestService;
    private final BookingMapper bookingMapper;

    @Override
    public BookingResponse createBooking(BookingRequest bookingRequest) {
        log.info("Creating new booking for property: {}, dates: {} to {}",
            bookingRequest.getPropertyId(), bookingRequest.getStartDate(), bookingRequest.getEndDate());

        validateBookingDates(bookingRequest.getPropertyId(), bookingRequest.getStartDate(),
                bookingRequest.getEndDate(), null);
        log.debug("Date validation passed for booking");

        Guest guest = resolveGuest(bookingRequest.getGuest());

        Booking booking = Booking.builder()
                .propertyId(bookingRequest.getPropertyId())
                .guest(guest)
                .startDate(bookingRequest.getStartDate())
                .endDate(bookingRequest.getEndDate())
                .status(BookingStatus.ACTIVE)
                .build();

        String reserva = "booking_" + System.currentTimeMillis();
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully with id: {}, reserva identifier: {}", savedBooking.getId(), reserva);
        return bookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BookingResponse> findBookingById(Long id) {
        log.debug("Finding booking by id: {}", id);
        Optional<BookingResponse> booking = bookingRepository.findById(id).map(bookingMapper::toResponse);
        if (booking.isPresent()) {
            log.debug("Booking found with id: {}", id);
        } else {
            log.debug("Booking not found with id: {}", id);
        }
        return booking;
    }

    @Override
    public BookingResponse updateBooking(Long id, BookingRequest bookingRequest) {
        log.info("Updating booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found with id: " + id);
                });

        if (booking.getStatus() == BookingStatus.CANCELED) {
            log.warn("Attempt to update canceled booking with id: {}", id);
            throw new BookingException("Cannot update a canceled booking");
        }

        validateBookingDates(bookingRequest.getPropertyId(), bookingRequest.getStartDate(),
                bookingRequest.getEndDate(), id);
        log.debug("Date validation passed for booking update");

        booking.setPropertyId(bookingRequest.getPropertyId());
        booking.setStartDate(bookingRequest.getStartDate());
        booking.setEndDate(bookingRequest.getEndDate());

        Guest guest = resolveGuest(bookingRequest.getGuest());
        booking.setGuest(guest);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking updated successfully with id: {}", id);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    public void deleteBooking(Long id) {
        log.info("Deleting booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found with id: " + id);
                });
        bookingRepository.delete(booking);
        log.info("Booking deleted successfully with id: {}", id);
    }

    @Override
    public void cancelBooking(Long id) {
        log.info("Canceling booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found with id: " + id);
                });

        if (booking.getStatus() == BookingStatus.CANCELED) {
            log.warn("Attempt to cancel already canceled booking with id: {}", id);
            throw new BookingException("Booking is already canceled");
        }

        booking.setStatus(BookingStatus.CANCELED);
        booking.setOriginalStartDate(booking.getStartDate());
        booking.setOriginalEndDate(booking.getEndDate());
        bookingRepository.save(booking);
        log.info("Booking canceled successfully with id: {}", id);
    }

    @Override
    public BookingResponse rebookBooking(Long id) {
        log.info("Rebooking canceled booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found with id: " + id);
                });

        if (booking.getStatus() != BookingStatus.CANCELED) {
            log.warn("Attempt to rebook non-canceled booking with id: {}", id);
            throw new BookingException("Only canceled bookings can be rebooked");
        }

        validateBookingDates(booking.getPropertyId(), booking.getOriginalStartDate(),
                booking.getOriginalEndDate(), null);
        log.debug("Date validation passed for rebooking");

        booking.setStatus(BookingStatus.REBOOKED);
        Booking rebookedBooking = bookingRepository.save(booking);
        log.info("Booking rebooked successfully with id: {}", id);
        return bookingMapper.toResponse(rebookedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> findBookingsByProperty(Long propertyId) {
        log.debug("Finding all bookings for property: {}", propertyId);
        List<BookingResponse> bookings = bookingRepository.findByPropertyId(propertyId)
                .stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
        log.debug("Found {} bookings for property: {}", bookings.size(), propertyId);
        return bookings;
    }

    @Override
    public void validateBookingDates(Long propertyId, LocalDate startDate, LocalDate endDate, Long bookingIdToExclude) {
        log.debug("Validating booking dates for property: {}, startDate: {}, endDate: {}",
            propertyId, startDate, endDate);

        if (startDate.isAfter(endDate) || startDate.isEqual(endDate)) {
            log.warn("Invalid date range - start date must be before end date");
            throw new BookingException("Start date must be before end date");
        }

        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
                propertyId, startDate, endDate, BookingStatus.ACTIVE);

        if (!overlappingBookings.isEmpty()) {
            overlappingBookings = overlappingBookings.stream()
                    .filter(b -> !b.getId().equals(bookingIdToExclude))
                    .collect(Collectors.toList());

            if (!overlappingBookings.isEmpty()) {
                log.warn("Found {} overlapping active bookings for property: {}", overlappingBookings.size(), propertyId);
                throw new OverlapException("Booking overlaps with existing bookings on this property");
            }
        }

        List<Block> overlappingBlocks = blockRepository.findOverlappingBlocks(
                propertyId, startDate, endDate);

        if (!overlappingBlocks.isEmpty()) {
            log.warn("Found {} overlapping blocks for property: {}", overlappingBlocks.size(), propertyId);
            throw new OverlapException("Booking overlaps with existing blocks on this property");
        }

        log.debug("Date validation passed - no overlaps detected");
    }

    private Guest resolveGuest(GuestRequest guestRequest) {
        return guestService.findGuestByEmail(guestRequest.getEmail())
                .orElseGet(() -> {
                    log.debug("Guest not found by email, creating new guest");
                    return guestService.createGuest(guestRequest);
                });
    }
}