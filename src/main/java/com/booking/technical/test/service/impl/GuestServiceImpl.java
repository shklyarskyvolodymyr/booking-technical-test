package com.booking.technical.test.service.impl;

import com.booking.technical.test.domain.entity.Guest;
import com.booking.technical.test.dto.request.GuestRequest;
import com.booking.technical.test.exception.BookingException;
import com.booking.technical.test.mapper.GuestMapper;
import com.booking.technical.test.repository.GuestRepository;
import com.booking.technical.test.service.GuestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GuestServiceImpl implements GuestService {
    private final GuestRepository guestRepository;
    private final GuestMapper guestMapper;

    @Override
    public Guest createGuest(GuestRequest guestRequest) {
        log.debug("Creating guest with email: {}", guestRequest.getEmail());
        if (guestRepository.findByEmail(guestRequest.getEmail()).isPresent()) {
            log.warn("Attempt to create guest with duplicate email: {}", guestRequest.getEmail());
            throw new BookingException("Guest with email " + guestRequest.getEmail() + " already exists");
        }
        Guest guest = guestMapper.toEntity(guestRequest);
        Guest savedGuest = guestRepository.save(guest);
        log.info("Guest created successfully with id: {} and email: {}", savedGuest.getId(), savedGuest.getEmail());
        return savedGuest;
    }

      @Override
    @Transactional(readOnly = true)
    public Optional<Guest> findGuestByEmail(String email) {
        log.debug("Finding guest by email: {}", email);
        return guestRepository.findByEmail(email);
    }
}