package com.event.ledger.repo.service;


import com.event.ledger.repo.model.Event;
import com.event.ledger.repo.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {
    private final
    EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Event processEvent(Event event) {
        // Idempotency check: return existing event if already processed
        Optional<Event> existingEvent = repository.findById(event.getEventId());
        if (existingEvent.isPresent()) {
            return existingEvent.get();
        }
        return repository.save(event);
    }

    public Optional<Event> getEventById(String id) {
        return repository.findById(id);
    }

    public List<Event> getEventsByAccountId(String accountId) {
        // Guaranteed chronological order by DB query
        return repository.findByAccountIdOrderByEventTimestampAsc(accountId);
    }

    public BigDecimal calculateBalance(String accountId) {
        List<Event> events = repository.findByAccountIdOrderByEventTimestampAsc(accountId);
        return events.stream()
                .map(e -> e.getType().equals("CREDIT") ? e.getAmount() : e.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
