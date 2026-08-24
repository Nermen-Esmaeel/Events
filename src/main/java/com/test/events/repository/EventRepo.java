package com.test.events.repository;

import com.test.events.model.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventRepo extends JpaRepository<Event, Integer>, JpaSpecificationExecutor<Event> {

    Optional<Event> findByEventCode(String eventCode);

    List<Event> findByCategoryIgnoreCase(String category);

    List<Event> findByLocationContainingIgnoreCase(String location);

    @Query(value = "SELECT * FROM events WHERE deleted_at IS NOT NULL", nativeQuery = true)
    List<Event> findDeletedEvents();

    @Query(value = "SELECT * FROM events WHERE deleted_at IS NOT NULL AND event_id = :id", nativeQuery = true)
    Optional<Event> findDeletedEventById(@Param("id") Integer id);

}