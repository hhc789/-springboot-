package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.ParkingEntryRecord;
import com.parking.entity.ParkingOrder;
import com.parking.service.ParkingEntryExitService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RequireRole({"SUPER_ADMIN", "ADMIN"})
@RestController
@RequestMapping("/parking/entry")
@RequiredArgsConstructor
public class ParkingEntryExitController {

    private final ParkingEntryExitService entryExitService;

    @PostMapping("/in")
    public Result<ParkingEntryRecord> entry(@RequestBody EntryReq req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(entryExitService.entry(req.getPlateNumber(), userId));
    }

    @PostMapping("/out")
    public Result<ParkingOrder> exit(@RequestBody ExitReq req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(entryExitService.exit(req.getPlateNumber(), req.getCouponId(), userId));
    }

    @PostMapping("/pay")
    public Result<ParkingOrder> pay(@RequestBody PayReq req) {
        return Result.ok(entryExitService.pay(req.getOrderId(), req.getPayType(), req.getTransactionId()));
    }

    @Data
    public static class EntryReq {
        private String plateNumber;
    }

    @Data
    public static class ExitReq {
        private String plateNumber;
        private Long couponId;
    }

    @Data
    public static class PayReq {
        private Long orderId;
        private String payType;
        private String transactionId;
    }
}
