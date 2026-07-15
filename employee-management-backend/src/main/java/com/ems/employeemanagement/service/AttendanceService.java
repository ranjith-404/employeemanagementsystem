package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.response.AttendanceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse checkIn(Long employeeId);
    AttendanceResponse checkOut(Long employeeId);
    Page<AttendanceResponse> getAttendanceHistory(Long employeeId, Pageable pageable);
    List<AttendanceResponse> getMonthlyAttendance(Long employeeId, int year, int month);
    List<AttendanceResponse> getTodayAttendance();
}