package com.booking.technical.test.dto.response;

import com.booking.technical.test.domain.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private Long id;
    private Long propertyId;
    private GuestResponse guest;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
}