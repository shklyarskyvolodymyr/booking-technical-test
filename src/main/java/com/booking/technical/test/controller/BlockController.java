package com.booking.technical.test.controller;

import com.booking.technical.test.dto.request.BlockRequest;
import com.booking.technical.test.dto.response.BlockResponse;
import com.booking.technical.test.service.BlockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/blocks")
@RequiredArgsConstructor
@Tag(name = "Blocks", description = "Block management endpoints")
public class BlockController {
    private final BlockService blockService;

    @PostMapping
    @Operation(summary = "Create a new block")
    public ResponseEntity<BlockResponse> createBlock(@Valid @RequestBody BlockRequest blockRequest) {
        log.info("Received request to create block for property: {}", blockRequest.getPropertyId());
        BlockResponse response = blockService.createBlock(blockRequest);
        log.info("Block created successfully with response id: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get block by ID")
    public ResponseEntity<BlockResponse> getBlock(@PathVariable Long id) {
        log.debug("Received request to get block with id: {}", id);
        return blockService.findBlockById(id)
                .map(block -> {
                    log.debug("Block found and returning");
                    return ResponseEntity.ok(block);
                })
                .orElseGet(() -> {
                    log.warn("Block not found for id: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a block")
    public ResponseEntity<BlockResponse> updateBlock(@PathVariable Long id,
                                                     @Valid @RequestBody BlockRequest blockRequest) {
        log.info("Received request to update block with id: {}", id);
        BlockResponse response = blockService.updateBlock(id, blockRequest);
        log.info("Block updated successfully with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a block")
    public ResponseEntity<Void> deleteBlock(@PathVariable Long id) {
        log.info("Received request to delete block with id: {}", id);
        blockService.deleteBlock(id);
        log.info("Block deleted successfully with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/property/{propertyId}")
    @Operation(summary = "Get all blocks for a property")
    public ResponseEntity<List<BlockResponse>> getBlocksByProperty(@PathVariable Long propertyId) {
        log.debug("Received request to get all blocks for property: {}", propertyId);
        List<BlockResponse> blocks = blockService.findBlocksByProperty(propertyId);
        log.debug("Returning {} blocks for property: {}", blocks.size(), propertyId);
        return ResponseEntity.ok(blocks);
    }
}