package com.example.attendance.service.impl;

import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.TimeRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TimeRecordServiceImpl implements TimeRecordService {

    private static final int DAY_BOUNDARY_HOUR = 5;

    private final TimeRecordRepository timeRecordRepository;

    public TimeRecordServiceImpl(TimeRecordRepository timeRecordRepository) {
        this.timeRecordRepository = timeRecordRepository;
    }

    @Override
    public TimeRecord clockIn(Long employeeId, LocalDateTime clockTime) {
        LocalDate recordDate = resolveRecordDate(clockTime);
        ClockType lastType = getLastClockType(employeeId, recordDate);

        if (lastType == ClockType.CLOCK_IN) {
            throw new BusinessException("ALREADY_CLOCKED_IN", "既に出勤中です");
        }

        return saveRecord(employeeId, ClockType.CLOCK_IN, clockTime, recordDate);
    }

    @Override
    public TimeRecord clockOut(Long employeeId, LocalDateTime clockTime) {
        LocalDate recordDate = resolveRecordDate(clockTime);
        ClockType lastType = getLastClockType(employeeId, recordDate);

        if (lastType != ClockType.CLOCK_IN) {
            throw new BusinessException("NOT_CLOCKED_IN", "出勤していません");
        }

        return saveRecord(employeeId, ClockType.CLOCK_OUT, clockTime, recordDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeRecord> getRecords(Long employeeId, LocalDate date) {
        return timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date);
    }

    @Override
    public TimeRecord updateRecord(Long recordId, Long employeeId, LocalDateTime newClockTime, String note, Long version) {
        TimeRecord record = timeRecordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "打刻記録が見つかりません"));

        if (!record.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("FORBIDDEN", "他のユーザーの打刻は修正できません");
        }

        record.setClockTime(newClockTime);
        record.setNote(note);
        record.setVersion(version);

        return timeRecordRepository.save(record);
    }

    private ClockType getLastClockType(Long employeeId, LocalDate recordDate) {
        List<TimeRecord> records = timeRecordRepository
                .findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, recordDate);
        if (records.isEmpty()) {
            return null;
        }
        return records.get(records.size() - 1).getClockType();
    }

    private TimeRecord saveRecord(Long employeeId, ClockType type, LocalDateTime clockTime, LocalDate recordDate) {
        TimeRecord record = TimeRecord.builder()
                .employeeId(employeeId)
                .clockType(type)
                .clockTime(clockTime)
                .recordDate(recordDate)
                .build();
        return timeRecordRepository.save(record);
    }

    private LocalDate resolveRecordDate(LocalDateTime clockTime) {
        if (clockTime.getHour() < DAY_BOUNDARY_HOUR) {
            return clockTime.toLocalDate().minusDays(1);
        }
        return clockTime.toLocalDate();
    }
}
