package com.event.ledger.repo.service;

import com.event.ledger.repo.model.Event;
import com.event.ledger.repo.repository.EventRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {
    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Event processEvent(Event event) {
        try {
            if (!repository.existsById(event.getEventId())) {
                return repository.save(event);
            }
            return repository.findById(event.getEventId()).get();
        } catch (DataIntegrityViolationException e) {
            return repository.findById(event.getEventId()).orElseThrow();
        }
    }

    public Optional<Event> getEventById(String id) {
        return repository.findById(id);
    }

    public Page<Event> getEventsByAccountId(String accountId, Pageable pageable) {
        return repository.findByAccountIdOrderByEventTimestampAsc(accountId, pageable);
    }

    public BigDecimal calculateBalance(String accountId) {
        List<Event> events = repository.findByAccountIdOrderByEventTimestampAsc(accountId);
        return events.stream()
                .map(e -> e.getType().equals("CREDIT") ? e.getAmount() : e.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}