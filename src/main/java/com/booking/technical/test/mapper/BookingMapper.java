package com.booking.technical.test.mapper;

import com.booking.technical.test.domain.entity.Booking;
import com.booking.technical.test.dto.request.BookingRequest;
import com.booking.technical.test.dto.response.BookingResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = GuestMapper.class)
public interface BookingMapper {

    BookingResponse toResponse(Booking entity);
}