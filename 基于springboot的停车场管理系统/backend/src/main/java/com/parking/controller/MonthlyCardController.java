package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.MonthlyCardType;
import com.parking.entity.UserMonthlyCard;
import com.parking.mapper.MonthlyCardTypeMapper;
import com.parking.mapper.UserMonthlyCardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/monthly")
@RequiredArgsConstructor
public class MonthlyCardController {

    private final MonthlyCardTypeMapper cardTypeMapper;
    private final UserMonthlyCardMapper userCardMapper;

    @GetMapping("/type/list")
    public Result<List<MonthlyCardType>> typeList(@RequestParam(required = false) Integer status) {
        return Result.ok(cardTypeMapper.selectAll(status != null ? status : 1));
    }

    @GetMapping("/type/{id}")
    public Result<MonthlyCardType> typeById(@PathVariable Long id) {
        return Result.ok(cardTypeMapper.selectById(id));
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/type/save")
    public Result<Void> saveType(@RequestBody MonthlyCardType type) {
        if (type.getId() == null) cardTypeMapper.insert(type);
        else cardTypeMapper.updateById(type);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<UserMonthlyCard>> myCards(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userCardMapper.selectByUserId(userId));
    }

    @PostMapping("/purchase")
    public Result<UserMonthlyCard> purchase(@RequestBody PurchaseReq req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        MonthlyCardType t = cardTypeMapper.selectById(req.getCardTypeId());
        if (t == null || t.getStatus() != 1) throw new com.parking.common.BusinessException("套餐不存在或已下架");
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(t.getDurationDays());
        UserMonthlyCard c = new UserMonthlyCard();
        c.setUserId(userId);
        c.setCardTypeId(t.getId());
        c.setPlateNumber(req.getPlateNumber());
        c.setStartTime(start);
        c.setEndTime(end);
        c.setStatus(1);
        userCardMapper.insert(c);
        return Result.ok(c);
    }

    @lombok.Data
    public static class PurchaseReq {
        private Long cardTypeId;
        private String plateNumber;
    }
}
