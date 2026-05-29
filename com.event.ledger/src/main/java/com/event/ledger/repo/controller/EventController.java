package com.event.ledger.repo.controller;

import com.event.ledger.repo.dto.EventRequest;
import com.event.ledger.repo.model.Event;
import com.event.ledger.repo.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping
@Tag(name = "Event Ledger", description = "API for managing financial transaction events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping("/events")
    @Operation(summary = "Submit a transaction event", description = "Handles out-of-order events and guarantees idempotency.")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody EventRequest request) {
        boolean isDuplicate = service.getEventById(request.eventId()).isPresent();

        Event event = new Event();
        event.setEventId(request.eventId());
        event.setAccountId(request.accountId());
        event.setType(request.type());
        event.setAmount(request.amount());
        event.setCurrency(request.currency());
        event.setEventTimestamp(request.eventTimestamp());
        event.setMetadata(request.metadata());

        Event savedEvent = service.processEvent(event);

        HttpStatus status = isDuplicate ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(savedEvent);
    }

    @GetMapping("/events/{id}")
    @Operation(summary = "Retrieve a single event by its ID")
    public ResponseEntity<Event> getEvent(@PathVariable String id) {
        return service.getEventById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/events")
    @Operation(summary = "List events for an account", description = "Returns paginated events ordered by event timestamp.")
    public ResponseEntity<Page<Event>> getAccountEvents(
            @RequestParam("account") String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Event> events = service.getEventsByAccountId(accountId, PageRequest.of(page, size));
        return ResponseEntity.ok(events);
    }

    @GetMapping("/accounts/{accountId}/balance")
    @Operation(summary = "Get the computed balance for an account")
    public ResponseEntity<Map<String, BigDecimal>> getBalance(@PathVariable String accountId) {
        BigDecimal balance = service.calculateBalance(accountId);
        return ResponseEntity.ok(Map.of("balance", balance));
    }
}