package com.example.ticketing_api.repository;

import com.example.ticketing_api.entity.Event;
import com.example.ticketing_api.entity.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface EventRepository extends JpaRepository<Event, Long> {
    boolean existsByName(String name);

    Page<Event> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndStatusAndEventDateBetween(
            String name,
            String category,
            EventStatus status,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );

    Page<Event> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(
            String name,
            String category,
            Pageable pageable
    );
}
