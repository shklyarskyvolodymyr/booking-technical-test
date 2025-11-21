package com.booking.technical.test.service.impl;

import com.booking.technical.test.domain.entity.Block;
import com.booking.technical.test.dto.request.BlockRequest;
import com.booking.technical.test.dto.response.BlockResponse;
import com.booking.technical.test.exception.BlockException;
import com.booking.technical.test.mapper.BlockMapper;
import com.booking.technical.test.repository.BlockRepository;
import com.booking.technical.test.service.BlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BlockServiceImpl implements BlockService {
    private final BlockRepository blockRepository;
    private final BlockMapper blockMapper;

    @Override
    public BlockResponse createBlock(BlockRequest blockRequest) {
        log.info("Creating new block for property: {}, dates: {} to {}, reason: {}",
            blockRequest.getPropertyId(), blockRequest.getStartDate(), blockRequest.getEndDate(), blockRequest.getReason());

        validateBlockDates(blockRequest.getStartDate(), blockRequest.getEndDate());

        Block block = blockMapper.toEntity(blockRequest);
        Block savedBlock = blockRepository.save(block);
        log.info("Block created successfully with id: {}", savedBlock.getId());
        return blockMapper.toResponse(savedBlock);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BlockResponse> findBlockById(Long id) {
        log.debug("Finding block by id: {}", id);
        Optional<BlockResponse> block = blockRepository.findById(id).map(blockMapper::toResponse);
        if (block.isPresent()) {
            log.debug("Block found with id: {}", id);
        } else {
            log.debug("Block not found with id: {}", id);
        }
        return block;
    }

    @Override
    public BlockResponse updateBlock(Long id, BlockRequest blockRequest) {
        log.info("Updating block with id: {}", id);
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Block not found with id: {}", id);
                    return new BlockException("Block not found with id: " + id);
                });

        validateBlockDates(blockRequest.getStartDate(), blockRequest.getEndDate());

        block.setPropertyId(blockRequest.getPropertyId());
        block.setStartDate(blockRequest.getStartDate());
        block.setEndDate(blockRequest.getEndDate());
        block.setReason(blockRequest.getReason());

        Block updatedBlock = blockRepository.save(block);
        log.info("Block updated successfully with id: {}", id);
        return blockMapper.toResponse(updatedBlock);
    }

    @Override
    public void deleteBlock(Long id) {
        log.info("Deleting block with id: {}", id);
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Block not found with id: {}", id);
                    return new BlockException("Block not found with id: " + id);
                });
        blockRepository.delete(block);
        log.info("Block deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BlockResponse> findBlocksByProperty(Long propertyId) {
        log.debug("Finding all blocks for property: {}", propertyId);
        List<BlockResponse> blocks = blockRepository.findByPropertyId(propertyId)
                .stream()
                .map(blockMapper::toResponse)
                .collect(Collectors.toList());
        log.debug("Found {} blocks for property: {}", blocks.size(), propertyId);
        return blocks;
    }

    private void validateBlockDates(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate.isAfter(endDate) || startDate.isEqual(endDate)) {
            log.warn("Invalid date range for block - start date must be before end date");
            throw new BlockException("Start date must be before end date");
        }
    }
}