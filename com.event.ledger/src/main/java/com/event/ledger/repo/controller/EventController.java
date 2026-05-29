package com.event.ledger.repo.controller;

import com.event.ledger.repo.dto.EventRequest;
import com.event.ledger.repo.model.Event;
import com.event.ledger.repo.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody EventRequest request) {
        Event event = new Event();
        event.setEventId(request.eventId());
        event.setAccountId(request.accountId());
        event.setType(request.type());
        event.setAmount(request.amount());
        event.setCurrency(request.currency());
        event.setEventTimestamp(request.eventTimestamp());
        event.setMetadata(request.metadata());

        boolean isDuplicate = service.getEventById(event.getEventId()).isPresent();
        Event savedEvent = service.processEvent(event);

        // Return 200 OK for duplicates, 201 Created for new events
        HttpStatus status = isDuplicate ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(savedEvent);
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable String id) {
        return service.getEventById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAccountEvents(@RequestParam("account") String accountId) {
        return ResponseEntity.ok(service.getEventsByAccountId(accountId));
    }

    @GetMapping("/accounts/{accountId}/balance")
    public ResponseEntity<Map<String, BigDecimal>> getBalance(@PathVariable String accountId) {
        BigDecimal balance = service.calculateBalance(accountId);
        return ResponseEntity.ok(Map.of("balance", balance));
    }
}