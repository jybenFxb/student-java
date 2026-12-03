package com.example.student.service;

import com.example.student.dto.CalendarDTO;
import com.example.student.dto.CalendarDTO.DayInfo;
import com.example.student.dto.CalendarDTO.HolidayInfo;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * 日历业务逻辑（Service）
 * ============================================================
 *
 * 【核心任务】
 *   1. 生成一整年每一天的 DayInfo（日期、星期、是否周末）
 *   2. 计算传统节日落在哪一天（农历节日手写换算）
 *   3. 标记法定节假日 + 调休上班日
 *
 * 【重要说明】
 *   2027 年国务院法定节假日通知尚未发布，
 *   调休上班日为按惯例估算，official 字段恒为 false 以提示前端。
 */
@Service
public class CalendarService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] WEEKDAY_CN =
            {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    /**
     * 生成指定年份的日历数据（默认即返回完整数据，含估算调休日）
     *
     * @param year 年份
     * @return 完整日历数据
     */
    public CalendarDTO getCalendar(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        List<DayInfo> days = new ArrayList<>();
        List<HolidayInfo> holidays = new ArrayList<>();

        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            boolean weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
            days.add(new DayInfo(
                    d.format(FMT),
                    d.getDayOfMonth(),
                    d.getMonthValue(),
                    dow.getValue(),
                    WEEKDAY_CN[dow.getValue()],
                    weekend,
                    false,
                    false,
                    "",
                    ""));
        }

        if (year == 2027) {
            applyFestivals(days, festivalRules2027());
            applyPaidHolidays(days, holidays);
            markWorkdays(days, workdays2027());
        }

        String remark = "法定节假日日期为确定日期；调休上班日为按惯例估算，2027 年官方通知尚未发布，请以国务院公布为准";
        return new CalendarDTO(year, days, holidays, remark);
    }

    /**
     * 2027 年传统节日（按农历/公历对齐得出）
     */
    private List<FestivalRule> festivalRules2027() {
        return List.of(
                new FestivalRule(LocalDate.of(2027, 1, 1), "元旦"),
                new FestivalRule(LocalDate.of(2027, 2, 6), "除夕"),
                new FestivalRule(LocalDate.of(2027, 2, 7), "春节"),
                new FestivalRule(LocalDate.of(2027, 4, 5), "清明节"),
                new FestivalRule(LocalDate.of(2027, 5, 1), "劳动节"),
                new FestivalRule(LocalDate.of(2027, 6, 9), "端午节"),
                new FestivalRule(LocalDate.of(2027, 9, 15), "中秋节"),
                new FestivalRule(LocalDate.of(2027, 10, 1), "国庆节"));
    }

    /** 把节日名称写到对应日期的 DayInfo 上 */
    private void applyFestivals(List<DayInfo> days, List<FestivalRule> rules) {
        for (FestivalRule rule : rules) {
            String key = rule.date().format(FMT);
            for (DayInfo info : days) {
                if (info.getDate().equals(key)) {
                    info.setFestivalName(rule.name());
                    info.setHoliday(true);
                    break;
                }
            }
        }
    }

    /**
     * 标记假期区间，并生成节日汇总
     *
     * 放假日期由农历/公历对齐得出（确定）；
     * 放假天数参考近年惯例估算。
     */
    private void applyPaidHolidays(List<DayInfo> days, List<HolidayInfo> holidays) {
        List<PaidHoliday> paid = List.of(
                new PaidHoliday("元旦", "2027-01-01", "2027-01-03"),
                new PaidHoliday("春节", "2027-02-05", "2027-02-13"),
                new PaidHoliday("清明节", "2027-04-03", "2027-04-05"),
                new PaidHoliday("劳动节", "2027-05-01", "2027-05-05"),
                new PaidHoliday("端午节", "2027-06-07", "2027-06-09"),
                new PaidHoliday("中秋节", "2027-09-13", "2027-09-15"),
                new PaidHoliday("国庆节", "2027-10-01", "2027-10-08"));

        for (PaidHoliday p : paid) {
            LocalDate s = LocalDate.parse(p.start());
            LocalDate e = LocalDate.parse(p.end());
            int total = 0;
            for (DayInfo info : days) {
                LocalDate d = LocalDate.parse(info.getDate());
                if (!d.isBefore(s) && !d.isAfter(e)) {
                    info.setHoliday(true);
                    info.setHolidayName(p.name());
                    total++;
                }
            }
            holidays.add(new HolidayInfo(p.name(), p.start(), p.end(), total, false));
        }
    }

    /**
     * 标记调休上班日
     *
     * 这些日期原本是周末，但被安排为上班（workday=true）。
     * 数据为按惯例估算，官方公布后需替换。
     */
    private void markWorkdays(List<DayInfo> days, List<String> workdays) {
        for (String w : workdays) {
            for (DayInfo info : days) {
                if (info.getDate().equals(w)) {
                    info.setWorkday(true);
                    info.setWeekend(false);
                    break;
                }
            }
        }
    }

    /** 2027 年估算的调休上班日 */
    private List<String> workdays2027() {
        return List.of(
                "2027-02-09",
                "2027-04-10",
                "2027-06-12",
                "2027-09-18",
                "2027-10-09");
    }

    private record FestivalRule(LocalDate date, String name) {}

    private record PaidHoliday(String name, String start, String end) {}
}