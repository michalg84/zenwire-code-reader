package com.galka.repo.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;

public interface EventRepo extends JpaRepository<EventEntity, Long> {

    @Query(value = "SELECT e FROM EventEntity e WHERE e.createDate BETWEEN :start AND :end ORDER BY e.createDate ASC")
    List<EventEntity> findAllByCreateDateOrderByCreateDateAsc(@Param("start") Timestamp start, @Param("end") Timestamp end);

    @Query("SELECT e FROM EventEntity e WHERE e.createDate BETWEEN :start AND :end AND e.type = 'WORKER' ORDER BY e.createDate ASC")
    List<EventEntity> findAllByCreateDateWhereTypeIsWorker(@Param("start") Timestamp start, @Param("end") Timestamp end);

    List<EventEntity> findLastByTypeOrderByCreateDateDesc(String name);

    List<EventEntity> findByTypeOrderByCreateDateDesc(String name);

    @Query(value = "SELECT e FROM EventEntity e WHERE e.type = :type AND e.createDate BETWEEN :start AND :end ORDER BY e.createDate ASC")
    List<EventEntity> findByTypeWhereCreateDateBetweenOrderByCreateDateDesc(@Param("type") String type, @Param("start") Timestamp start, @Param("end") Timestamp end);
}
