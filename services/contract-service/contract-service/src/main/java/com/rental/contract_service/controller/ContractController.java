package com.rental.contract_service.controller;

import com.rental.contract_service.entity.Contract;
import com.rental.contract_service.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Slf4j
public class ContractController {

    private final ContractRepository contractRepository;

    @GetMapping("/{id}")
    public ResponseEntity<Contract> getContract(@PathVariable UUID id) {
        log.info("Request to get contract {}", id);
        return contractRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-booking/{bookingId}")
    public ResponseEntity<List<Contract>> getContractsByBooking(@PathVariable UUID bookingId) {
        log.info("Request to get contracts for booking {}", bookingId);

        return ResponseEntity.ok(contractRepository.findAll().stream()
                .filter(c -> c.getBookingId().equals(bookingId))
                .toList());
    }
}