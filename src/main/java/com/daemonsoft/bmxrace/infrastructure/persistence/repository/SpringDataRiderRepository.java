package com.daemonsoft.bmxrace.infrastructure.persistence.repository;

import com.daemonsoft.bmxrace.infrastructure.persistence.entity.RiderEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface SpringDataRiderRepository extends ReactiveCrudRepository<RiderEntity, UUID> {
}
