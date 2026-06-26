package com.poc.query.service;

import com.poc.query.entity.OrderViewEntity;
import com.poc.query.repository.OrderViewRepository;
import com.poc.query.tools.OrderViewResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderQueryService {

    private final OrderViewRepository orderViewRepository;

    public OrderQueryService(OrderViewRepository orderViewRepository) {
        this.orderViewRepository = orderViewRepository;
    }

    public OrderViewResponse getById(UUID id) {
        OrderViewEntity entity = orderViewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return toResponse(entity);
    }

    public List<OrderViewResponse> getAll() {
        return orderViewRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderViewResponse toResponse(OrderViewEntity entity) {
        return new OrderViewResponse(
                entity.getId(),
                entity.getCustomerId(),
                entity.getTotalAmount(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
