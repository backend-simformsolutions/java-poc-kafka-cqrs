package com.poc.command.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.proc.SecurityContext;
import com.poc.command.entity.OrderEntity;
import com.poc.command.entity.OutboxEventEntity;
import com.poc.command.repository.OrderRepository;
import com.poc.command.repository.OutboxEventRepository;
import com.poc.command.tools.CreateOrderRequest;
import com.poc.command.tools.OrderCreatedResponse;
import com.poc.command.tools.OrderPlacedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderCommandService {

    private static final String ORDER_PLACED_EVENT = "ORDER_PLACED";

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderCommandService(
            OrderRepository orderRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderCreatedResponse createOrder(CreateOrderRequest request) {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setCustomerId(request.getCustomerId());
        orderEntity.setTotalAmount(request.getTotalAmount());
        orderEntity.setStatus("PLACED");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        orderEntity.setCreatedBy(((Jwt) (auth).getPrincipal()).getClaimAsString("name"));
        OrderEntity saved = orderRepository.save(orderEntity);

        OrderPlacedEvent event = new OrderPlacedEvent(
                saved.getId(),
                saved.getCustomerId(),
                saved.getTotalAmount(),
                saved.getStatus(),
                saved.getCreatedAt(),
                saved.getCreatedBy()
        );

        OutboxEventEntity outbox = new OutboxEventEntity();
        outbox.setAggregateType("ORDER");
        outbox.setAggregateId(saved.getId().toString());
        outbox.setEventType(ORDER_PLACED_EVENT);
        outbox.setPayload(toJson(event));
        outbox.setPublished(false);
        outboxEventRepository.save(outbox);

        return new OrderCreatedResponse(
                saved.getId(),
                saved.getCustomerId(),
                saved.getTotalAmount(),
                saved.getCreatedAt()
        );
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize event payload", ex);
        }
    }
}
