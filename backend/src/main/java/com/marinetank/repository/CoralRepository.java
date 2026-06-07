package com.marinetank.repository;

import com.marinetank.model.Coral;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoralRepository extends JpaRepository<Coral, Long> {
}
