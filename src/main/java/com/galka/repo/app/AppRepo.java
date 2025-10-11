package com.galka.repo.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppRepo extends JpaRepository<ApplicationEntity, Long> {
    @Query("SELECT a FROM ApplicationEntity a WHERE a.date BETWEEN :start AND :end ORDER BY a.date ASC")
    List<ApplicationEntity> findAllByCreateDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
