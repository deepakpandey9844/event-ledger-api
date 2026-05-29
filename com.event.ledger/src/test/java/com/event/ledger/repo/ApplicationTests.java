package com.event.ledger.repo;

import com.event.ledger.repo.model.Event;
import com.event.ledger.repo.repository.EventRepository;
import com.event.ledger.repo.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private EventService eventService;

	@Autowired
	private EventRepository eventRepository;

	@BeforeEach
	void setUp() {
		eventRepository.deleteAll();
	}

	@Test
	void testIdempotency() {
		// Create an event
		Event event = new Event();
		event.setEventId("evt-001");
		event.setAccountId("acct-123");
		event.setType("CREDIT");
		event.setAmount(new BigDecimal("150.00"));
		event.setCurrency("USD");
		event.setEventTimestamp(Instant.now());

		// 1. Process it the first time
		eventService.processEvent(event);
		assertEquals(1, eventRepository.count());

		// 2. Process the EXACT same event again (Simulating duplicate POST)
		eventService.processEvent(event);

		// 3. Verify the database still only has 1 record
		assertEquals(1, eventRepository.count());
	}

	@Test
	void testBalanceComputation() {
		// 1. Add a CREDIT of 150
		Event creditEvent = new Event();
		creditEvent.setEventId("evt-1");
		creditEvent.setAccountId("acct-999");
		creditEvent.setType("CREDIT");
		creditEvent.setAmount(new BigDecimal("150.00"));
		creditEvent.setCurrency("USD");
		creditEvent.setEventTimestamp(Instant.now());
		eventService.processEvent(creditEvent);

		// 2. Add a DEBIT of 50
		Event debitEvent = new Event();
		debitEvent.setEventId("evt-2");
		debitEvent.setAccountId("acct-999");
		debitEvent.setType("DEBIT");
		debitEvent.setAmount(new BigDecimal("50.00"));
		debitEvent.setCurrency("USD");
		debitEvent.setEventTimestamp(Instant.now());
		eventService.processEvent(debitEvent);

		// 3. Calculate balance and verify it equals 100
		BigDecimal balance = eventService.calculateBalance("acct-999");
		assertEquals(new BigDecimal("100.00"), balance);
	}
}