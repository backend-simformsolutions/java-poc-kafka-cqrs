package com.poc.query.controller;

import com.poc.query.repository.EventAuditRepository;
import com.poc.query.tools.EventAuditResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/queries/events")
public class EventAuditController {

    private final EventAuditRepository eventAuditRepository;

    public EventAuditController(EventAuditRepository eventAuditRepository) {
        this.eventAuditRepository = eventAuditRepository;
    }

    @GetMapping
    public List<EventAuditResponse> getRecentEvents() {
        return eventAuditRepository.findTop20ByOrderByConsumedAtDesc().stream()
                .map(audit -> new EventAuditResponse(
                        audit.getId(),
                        audit.getEventType(),
                        audit.getAggregateId(),
                        audit.getPayload(),
                        audit.getConsumedAt()
                ))
                .toList();
    }
}
