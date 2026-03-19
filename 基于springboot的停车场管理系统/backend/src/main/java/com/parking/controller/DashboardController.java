package com.parking.controller;

import com.parking.common.Result;
import com.parking.mapper.ParkingEntryRecordMapper;
import com.parking.mapper.ParkingOrderMapper;
import com.parking.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ParkingEntryRecordMapper entryMapper;
    private final ParkingOrderMapper orderMapper;
    private final ParkingSpaceMapper spaceMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        int unExitCount = entryMapper.countUnExit();
        BigDecimal todayRevenue = orderMapper.sumPaidAmountByTimeRange(todayStart, todayEnd);
        int todayOrderCount = orderMapper.countPaidByTimeRange(todayStart, todayEnd);

        List<Map<String, Object>> zoneStats = new ArrayList<>();
        // 简化：总车位数与占用数需要按 zone 统计，这里用 entry 在场数近似
        Map<String, Object> map = new HashMap<>();
        map.put("totalSpaces", 0);
        map.put("occupied", unExitCount);
        map.put("free", 0);
        zoneStats.add(map);

        Map<String, Object> result = new HashMap<>();
        result.put("todayRevenue", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
        result.put("todayOrderCount", todayOrderCount);
        result.put("currentParkingCount", unExitCount);
        result.put("zoneStats", zoneStats);
        return Result.ok(result);
    }

    @GetMapping("/revenue")
    public Result<Map<String, Object>> revenue(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        List<Map<String, Object>> list = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            LocalDateTime s = d.atStartOfDay();
            LocalDateTime e = d.plusDays(1).atStartOfDay();
            BigDecimal sum = orderMapper.sumPaidAmountByTimeRange(s, e);
            Map<String, Object> item = new HashMap<>();
            item.put("date", d.toString());
            item.put("amount", sum != null ? sum : BigDecimal.ZERO);
            item.put("count", orderMapper.countPaidByTimeRange(s, e));
            list.add(item);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        return Result.ok(result);
    }

    @GetMapping("/heat")
    public Result<List<Map<String, Object>>> heat(@RequestParam(required = false) String date) {
        LocalDate d = date != null ? LocalDate.parse(date) : LocalDate.now();
        List<Map<String, Object>> list = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            LocalDateTime s = d.atTime(hour, 0);
            LocalDateTime e = d.atTime(hour, 59, 59);
            List<com.parking.entity.ParkingEntryRecord> entries = entryMapper.selectByEntryTimeRange(s, e.plusSeconds(1));
            Map<String, Object> item = new HashMap<>();
            item.put("hour", hour);
            item.put("label", hour + ":00");
            item.put("count", entries.size());
            list.add(item);
        }
        return Result.ok(list);
    }
}
