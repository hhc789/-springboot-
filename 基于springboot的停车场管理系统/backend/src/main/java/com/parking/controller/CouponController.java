package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.Coupon;
import com.parking.entity.UserCoupon;
import com.parking.mapper.CouponMapper;
import com.parking.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Coupon> list = couponMapper.selectPage(keyword, status, offset, pageSize);
        long total = couponMapper.countPage(keyword, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Coupon coupon) {
        if (coupon.getReceivedCount() == null) coupon.setReceivedCount(0);
        if (coupon.getUsedCount() == null) coupon.setUsedCount(0);
        if (coupon.getId() == null) couponMapper.insert(coupon);
        else couponMapper.updateById(coupon);
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<UserCoupon>> myCoupons(HttpServletRequest request, @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userCouponMapper.selectByUserId(userId, status));
    }

    @PostMapping("/receive/{couponId}")
    public Result<Void> receive(@PathVariable Long couponId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Coupon c = couponMapper.selectById(couponId);
        if (c == null || c.getStatus() != 1) throw new com.parking.common.BusinessException("优惠券不存在或已结束");
        if (c.getEndTime().isBefore(LocalDateTime.now())) throw new com.parking.common.BusinessException("优惠券已过期");
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        userCouponMapper.insert(uc);
        c.setReceivedCount((c.getReceivedCount() == null ? 0 : c.getReceivedCount()) + 1);
        couponMapper.updateById(c);
        return Result.ok();
    }
}
