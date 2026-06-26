package com.poc.query.repository;

import com.poc.query.entity.OrderViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderViewRepository extends JpaRepository<OrderViewEntity, UUID> {
}
