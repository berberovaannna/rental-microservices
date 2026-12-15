package com.rental.contract_service.kafka;

import com.rental.contract_service.entity.Contract;
import com.rental.contract_service.event.BookingEvent;
import com.rental.contract_service.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final ContractRepository contractRepository;

    @KafkaListener(topics = "booking.events", groupId = "contract-group")
    public void consumeBookingConfirmed(BookingEvent event) {
        log.info("Received event from Kafka: bookingId={}, status={}", event.getBookingId(), event.getStatus());

        if ("CONFIRMED".equals(event.getStatus())) {
            log.info("Generating contract for booking {}", event.getBookingId());

            Contract contract = new Contract();
            contract.setBookingId(event.getBookingId());
            contract.setStatus("GENERATED");

            contract.setFilePath("/contracts/" + event.getBookingId() + ".pdf");
            contract.setCreatedAt(LocalDateTime.now());

            contractRepository.save(contract);
            log.info("Contract generated and saved with id: {}", contract.getId());
        }
    }
}