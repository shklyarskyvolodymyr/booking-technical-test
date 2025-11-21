package com.booking.technical.test.mapper;

import com.booking.technical.test.domain.entity.Block;
import com.booking.technical.test.dto.request.BlockRequest;
import com.booking.technical.test.dto.response.BlockResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockMapper {
    Block toEntity(BlockRequest request);

    BlockResponse toResponse(Block entity);
}