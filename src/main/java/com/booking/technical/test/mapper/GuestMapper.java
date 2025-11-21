package com.booking.technical.test.mapper;

import com.booking.technical.test.domain.entity.Guest;
import com.booking.technical.test.dto.request.GuestRequest;
import com.booking.technical.test.dto.response.GuestResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GuestMapper {
    Guest toEntity(GuestRequest request);

    GuestResponse toResponse(Guest entity);
}