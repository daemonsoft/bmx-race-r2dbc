package com.daemonsoft.bmxrace.infrastructure.persistence.repository;

import com.daemonsoft.bmxrace.infrastructure.persistence.entity.EventEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface SpringDataEventRepository extends ReactiveCrudRepository<EventEntity, UUID> {
}
