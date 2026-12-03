package com.example.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ============================================================
 * CalendarDTO —— 日历接口返回结构
 * ============================================================
 *
 * 【前端类比】
 *   interface CalendarResponse {
 *     year: number;
 *     days: CalendarDay[];
 *     holidays: HolidayInfo[];
 *     remark: string;
 *   }
 *
 * 【设计思路】
 *   一次性把全年每一天都返回，前端拿到直接渲染，
 *   不用前端再自己算周末和节日。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalendarDTO {

    /** 年份，如 2027 */
    private Integer year;

    /** 全年每一天的数据（含周末、节日标记） */
    private List<DayInfo> days;

    /** 全年节日汇总（方便前端画图例、节日列表） */
    private List<HolidayInfo> holidays;

    /** 数据说明，例如"调休上班日为按惯例估算" */
    private String remark;

    /**
     * 单日数据结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayInfo {
        /** 日期，格式 YYYY-MM-DD */
        private String date;
        /** 日（1~31） */
        private Integer day;
        /** 月（1~12） */
        private Integer month;
        /** 星期几：1=周一 ... 7=周日 */
        private Integer weekday;
        /** 中文星期，如"周二" */
        private String weekdayName;
        /** true=周末（周六或周日） */
        private Boolean weekend;
        /** true=法定节假日（放假日） */
        private Boolean holiday;
        /** true=调休上班日（本应休息却要上班） */
        private Boolean workday;
        /** 当天匹配到的节日名称，普通日为空串 */
        private String festivalName;
        /** 所属假期区间名，普通日为空串 */
        private String holidayName;
    }

    /**
     * 节日汇总结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HolidayInfo {
        /** 节日名，如"国庆节" */
        private String name;
        /** 放假开始日期 YYYY-MM-DD */
        private String startDate;
        /** 放假结束日期 YYYY-MM-DD */
        private String endDate;
        /** 放假天数 */
        private Integer days;
        /** 是否官方确定（false=按惯例估算） */
        private Boolean official;
    }
}