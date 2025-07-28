package com.devteria.electric.repository;

import com.devteria.electric.entity.ElectricityHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ElectricityHistoryRepository extends JpaRepository<ElectricityHistory, Long> {
    List<ElectricityHistory> findByUserId(Long userId);
}



