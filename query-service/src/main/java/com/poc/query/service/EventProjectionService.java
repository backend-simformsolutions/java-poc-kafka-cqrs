package com.poc.query.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poc.query.entity.EventAuditEntity;
import com.poc.query.entity.OrderViewEntity;
import com.poc.query.repository.EventAuditRepository;
import com.poc.query.repository.OrderViewRepository;
import com.poc.query.tools.OrderPlacedEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProjectionService {

    private final ObjectMapper objectMapper;
    private final OrderViewRepository orderViewRepository;
    private final EventAuditRepository eventAuditRepository;

    public EventProjectionService(
            ObjectMapper objectMapper,
            OrderViewRepository orderViewRepository,
            EventAuditRepository eventAuditRepository
    ) {
        this.objectMapper = objectMapper;
        this.orderViewRepository = orderViewRepository;
        this.eventAuditRepository = eventAuditRepository;
    }

    @KafkaListener(topics = "orders.events", groupId = "query-service-group")
    @Transactional
    public void onOrderEvent(ConsumerRecord<String, String> record) {
        OrderPlacedEvent event = parseEvent(record.value());

        OrderViewEntity orderView = new OrderViewEntity();
        orderView.setId(event.orderId());
        orderView.setCustomerId(event.customerId());
        orderView.setTotalAmount(event.totalAmount());
        orderView.setStatus(event.status());
        orderView.setCreatedAt(event.createdAt());
        orderViewRepository.save(orderView);

        EventAuditEntity audit = new EventAuditEntity();
        audit.setEventType("ORDER_PLACED");
        audit.setAggregateId(event.orderId().toString());
        audit.setPayload(record.value());
        eventAuditRepository.save(audit);
    }

    private OrderPlacedEvent parseEvent(String payload) {
        try {
            return objectMapper.readValue(payload, OrderPlacedEvent.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Invalid event payload", ex);
        }
    }
}
