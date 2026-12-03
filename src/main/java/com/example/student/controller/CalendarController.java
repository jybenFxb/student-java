package com.example.student.controller;

import com.example.student.dto.CalendarDTO;
import com.example.student.service.CalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ============================================================
 * 日历接口控制器
 * ============================================================
 *
 * 【前端调用】
 *   GET /api/calendar/2027
 *
 * 返回全年每一天的完整数据（含周末、节日、调休日）。
 */
@RestController
@RequestMapping("/api/calendar")
@CrossOrigin(origins = "*")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    /**
     * GET /api/calendar/{year} —— 获取某年日历数据
     *
     * @param year 年份，如 2027
     */
    @GetMapping("/{year}")
    public ResponseEntity<CalendarDTO> getCalendar(@PathVariable int year) {
        return ResponseEntity.ok(calendarService.getCalendar(year));
    }
}