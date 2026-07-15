package com.ems.employeemanagement.controller;

import com.ems.employeemanagement.dto.response.AttendanceResponse;
import com.ems.employeemanagement.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/checkin/{employeeId}")
    public ResponseEntity<AttendanceResponse> checkIn(@PathVariable Long employeeId) {
        return ResponseEntity.ok(attendanceService.checkIn(employeeId));
    }

    @PostMapping("/checkout/{employeeId}")
    public ResponseEntity<AttendanceResponse> checkOut(@PathVariable Long employeeId) {
        return ResponseEntity.ok(attendanceService.checkOut(employeeId));
    }

    @GetMapping("/history/{employeeId}")
    public ResponseEntity<Page<AttendanceResponse>> getHistory(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(attendanceService.getAttendanceHistory(employeeId, pageable));
    }

    @GetMapping("/monthly/{employeeId}")
    public ResponseEntity<List<AttendanceResponse>> getMonthly(
            @PathVariable Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(attendanceService.getMonthlyAttendance(employeeId, year, month));
    }

    @GetMapping("/today")
    public ResponseEntity<List<AttendanceResponse>> getToday() {
        return ResponseEntity.ok(attendanceService.getTodayAttendance());
    }
}