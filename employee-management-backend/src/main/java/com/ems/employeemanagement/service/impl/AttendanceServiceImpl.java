package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.response.AttendanceResponse;
import com.ems.employeemanagement.entity.Attendance;
import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.enums.AttendanceStatus;
import com.ems.employeemanagement.exception.BusinessRuleException;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.AttendanceRepository;
import com.ems.employeemanagement.repository.EmployeeRepository;
import com.ems.employeemanagement.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    // A shift starting after this time is marked HALF_DAY instead of PRESENT
    private static final LocalTime LATE_THRESHOLD = LocalTime.of(11, 0);

    @Override
    @Transactional
    public AttendanceResponse checkIn(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        LocalDate today = LocalDate.now();

        // Business rule: cannot check in twice on the same day
        attendanceRepository.findByEmployee_EmployeeIdAndAttDate(employeeId, today)
                .ifPresent(a -> {
                    throw new BusinessRuleException("Employee has already checked in today");
                });

        LocalTime now = LocalTime.now();
        AttendanceStatus status = now.isAfter(LATE_THRESHOLD)
                ? AttendanceStatus.HALF_DAY
                : AttendanceStatus.PRESENT;

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .attDate(today)
                .checkInTime(now)
                .status(status)
                .build();

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional
    public AttendanceResponse checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployee_EmployeeIdAndAttDate(employeeId, today)
                .orElseThrow(() -> new BusinessRuleException(
                        "Employee has not checked in today — cannot check out"));

        // Business rule: cannot check out twice
        if (attendance.getCheckOutTime() != null) {
            throw new BusinessRuleException("Employee has already checked out today");
        }

        attendance.setCheckOutTime(LocalTime.now());
        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponse> getAttendanceHistory(Long employeeId, Pageable pageable) {
        return attendanceRepository.findByEmployee_EmployeeId(employeeId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMonthlyAttendance(Long employeeId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        return attendanceRepository
                .findByEmployee_EmployeeIdAndAttDateBetween(employeeId, start, end)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getTodayAttendance() {
        return attendanceRepository.findByAttDate(LocalDate.now())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
                .attendanceId(a.getAttendanceId())
                .employeeId(a.getEmployee().getEmployeeId())
                .employeeName(a.getEmployee().getFirstName() + " " + a.getEmployee().getLastName())
                .attDate(a.getAttDate())
                .checkInTime(a.getCheckInTime())
                .checkOutTime(a.getCheckOutTime())
                .status(a.getStatus())
                .build();
    }
}