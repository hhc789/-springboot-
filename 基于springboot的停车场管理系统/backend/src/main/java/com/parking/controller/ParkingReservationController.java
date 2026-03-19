package com.parking.controller;

import com.parking.common.Result;
import com.parking.common.BusinessException;
import com.parking.entity.ParkingReservation;
import com.parking.entity.ParkingSpace;
import com.parking.mapper.ParkingReservationMapper;
import com.parking.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/parking/reservation")
@RequiredArgsConstructor
public class ParkingReservationController {

    private final ParkingReservationMapper reservationMapper;
    private final ParkingSpaceMapper spaceMapper;

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            HttpServletRequest request,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        int offset = (pageNum - 1) * pageSize;
        List<ParkingReservation> list = reservationMapper.selectPage(userId, status, offset, pageSize);
        long total = reservationMapper.countPage(userId, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @PostMapping("/save")
    public Result<ParkingReservation> save(@RequestBody ParkingReservation req, HttpServletRequest request) {
        req.setUserId((Long) request.getAttribute("userId"));
        req.setDepositPaid(1);
        req.setStatus(0);
        if (req.getSpaceId() == null && req.getZoneId() != null) {
            List<ParkingSpace> free = spaceMapper.selectByZoneIdAndStatus(req.getZoneId(), 0);
            if (!free.isEmpty()) req.setSpaceId(free.get(0).getId());
        }
        reservationMapper.insert(req);
        return Result.ok(req);
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id, HttpServletRequest request) {
        ParkingReservation r = reservationMapper.selectById(id);
        if (r == null || !r.getUserId().equals(request.getAttribute("userId"))) {
            throw new BusinessException("预约不存在或无权操作");
        }
        if (r.getStatus() != 0) throw new BusinessException("当前状态不可取消");
        r.setStatus(2);
        reservationMapper.updateById(r);
        return Result.ok();
    }
}
