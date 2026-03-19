package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.ParkingOrder;
import com.parking.mapper.ParkingOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequireRole({"SUPER_ADMIN", "ADMIN"})
@RestController
@RequestMapping("/parking/order")
@RequiredArgsConstructor
public class ParkingOrderController {

    private final ParkingOrderMapper orderMapper;

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<ParkingOrder> list = orderMapper.selectPage(orderNo, payStatus, offset, pageSize);
        long total = orderMapper.countPage(orderNo, payStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<ParkingOrder> getById(@PathVariable Long id) {
        return Result.ok(orderMapper.selectById(id));
    }
}
