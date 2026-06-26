package com.poc.query.controller;

import com.poc.query.service.OrderQueryService;
import com.poc.query.tools.OrderViewResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/queries/orders")
public class OrderQueryController {

    private final OrderQueryService orderQueryService;

    public OrderQueryController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping
    public List<OrderViewResponse> getOrders() {
        return orderQueryService.getAll();
    }

    @GetMapping("/{id}")
    public OrderViewResponse getOrder(@PathVariable UUID id) {
        return orderQueryService.getById(id);
    }
}
