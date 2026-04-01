package com.example.discovery.repo;

import com.example.discovery.entity.EndpointResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EndpointResultRepository extends JpaRepository<EndpointResult, Long> {
    List<EndpointResult> findByJobIdOrderByNormalizedPathAscMethodAsc(String jobId);
}
