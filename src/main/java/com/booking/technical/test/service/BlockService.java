package com.booking.technical.test.service;

import com.booking.technical.test.dto.request.BlockRequest;
import com.booking.technical.test.dto.response.BlockResponse;

import java.util.List;
import java.util.Optional;

public interface BlockService {
    BlockResponse createBlock(BlockRequest blockRequest);

    Optional<BlockResponse> findBlockById(Long id);

    BlockResponse updateBlock(Long id, BlockRequest blockRequest);

    void deleteBlock(Long id);

    List<BlockResponse> findBlocksByProperty(Long propertyId);
}