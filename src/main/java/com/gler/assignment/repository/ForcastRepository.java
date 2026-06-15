package com.gler.assignment.repository;

import com.gler.assignment.entity.Forecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ForcastRepository extends JpaRepository<Forecast, Long> {
    Optional<Forecast> findByDate(LocalDate date);
}
