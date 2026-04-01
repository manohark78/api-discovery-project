package com.example.discovery.repo;

import com.example.discovery.entity.DiscoveryJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscoveryJobRepository extends JpaRepository<DiscoveryJob, String> {
}
