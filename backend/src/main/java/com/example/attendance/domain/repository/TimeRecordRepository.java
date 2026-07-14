package com.example.attendance.domain.repository;

import com.example.attendance.domain.model.TimeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TimeRecordRepository extends JpaRepository<TimeRecord, Long> {

    List<TimeRecord> findByEmployeeIdAndRecordDateOrderByClockTimeAsc(Long employeeId, LocalDate recordDate);

    List<TimeRecord> findByEmployeeIdAndRecordDateBetweenOrderByClockTimeAsc(
            Long employeeId, LocalDate startDate, LocalDate endDate);
}
