package com.booking.technical.test.service;

import com.booking.technical.test.domain.entity.Guest;
import com.booking.technical.test.dto.request.GuestRequest;

import java.util.Optional;

public interface GuestService {
    Guest createGuest(GuestRequest guestRequest);

    Optional<Guest> findGuestByEmail(String email);
}