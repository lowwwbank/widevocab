package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordExample;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WordExampleRepository extends JpaRepository<WordExample, Long> {
}
