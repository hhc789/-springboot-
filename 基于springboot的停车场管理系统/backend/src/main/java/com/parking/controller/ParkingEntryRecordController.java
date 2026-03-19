package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.ParkingEntryRecord;
import com.parking.mapper.ParkingEntryRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequireRole({"SUPER_ADMIN", "ADMIN"})
@RestController
@RequestMapping("/parking/record")
@RequiredArgsConstructor
public class ParkingEntryRecordController {

    private final ParkingEntryRecordMapper recordMapper;

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(required = false) String plateNumber,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<ParkingEntryRecord> list = recordMapper.selectPage(plateNumber, offset, pageSize);
        long total = recordMapper.countPage(plateNumber);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<ParkingEntryRecord> getById(@PathVariable Long id) {
        return Result.ok(recordMapper.selectById(id));
    }
}
