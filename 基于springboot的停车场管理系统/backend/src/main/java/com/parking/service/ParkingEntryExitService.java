package com.parking.service;

import com.parking.common.BusinessException;
import com.parking.entity.*;
import com.parking.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParkingEntryExitService {

    private final BlacklistMapper blacklistMapper;
    private final ParkingEntryRecordMapper entryMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final ParkingZoneMapper zoneMapper;
    private final ParkingReservationMapper reservationMapper;
    private final UserMonthlyCardMapper monthlyCardMapper;
    private final BillingRuleMapper billingRuleMapper;
    private final ParkingOrderMapper orderMapper;

    private static final int STATUS_FREE = 0;
    private static final int STATUS_OCCUPIED = 1;
    private static final int ENTRY_TEMP = 0;
    private static final int ENTRY_RESERVATION = 1;
    private static final int ENTRY_MONTHLY = 2;

    @Transactional(rollbackFor = Exception.class)
    public ParkingEntryRecord entry(String plateNumber, Long userId) {
        plateNumber = normalizePlate(plateNumber);
        if (blacklistMapper.selectByPlateAndStatus(plateNumber, 1) != null) {
            throw new BusinessException("该车牌已在黑名单中，禁止入场");
        }
        if (entryMapper.selectUnExitByPlate(plateNumber) != null) {
            throw new BusinessException("该车辆已在场，请勿重复入场");
        }
        ParkingReservation activeRes = null;
        UserMonthlyCard validCard = monthlyCardMapper.selectValidByPlate(plateNumber, LocalDateTime.now());
        List<ParkingZone> zones = zoneMapper.selectAll();
        Long zoneId = null;
        Long spaceId = null;
        int entryType = ENTRY_TEMP;
        Long reservationId = null;
        Long monthlyCardId = null;

        if (validCard != null) {
            entryType = ENTRY_MONTHLY;
            monthlyCardId = validCard.getId();
        } else {
            List<ParkingReservation> resList = reservationMapper.selectActiveByPlateAndTime(plateNumber, LocalDateTime.now(), LocalDateTime.now().plusHours(2));
            activeRes = (resList != null && !resList.isEmpty()) ? resList.get(0) : null;
            if (activeRes != null) {
                entryType = ENTRY_RESERVATION;
                reservationId = activeRes.getId();
                zoneId = activeRes.getZoneId();
                spaceId = activeRes.getSpaceId();
            }
        }

        if (zoneId == null) {
            for (ParkingZone z : zones) {
                List<ParkingSpace> free = spaceMapper.selectByZoneIdAndStatus(z.getId(), STATUS_FREE);
                if (!free.isEmpty()) {
                    zoneId = z.getId();
                    spaceId = free.get(0).getId();
                    break;
                }
            }
        }
        if (zoneId == null || spaceId == null) {
            throw new BusinessException("暂无可用车位");
        }

        ParkingSpace space = spaceMapper.selectById(spaceId);
        space.setStatus(STATUS_OCCUPIED);
        spaceMapper.updateById(space);

        ParkingEntryRecord record = new ParkingEntryRecord();
        record.setPlateNumber(plateNumber);
        record.setZoneId(zoneId);
        record.setSpaceId(spaceId);
        record.setEntryTime(LocalDateTime.now());
        record.setEntryType(entryType);
        record.setReservationId(reservationId);
        record.setMonthlyCardId(monthlyCardId);
        record.setUserId(userId);
        entryMapper.insert(record);

        if (activeRes != null) {
            activeRes.setStatus(1);
            reservationMapper.updateById(activeRes);
        }
        return record;
    }

    @Transactional(rollbackFor = Exception.class)
    public ParkingOrder exit(String plateNumber, Long couponId, Long userId) {
        plateNumber = normalizePlate(plateNumber);
        ParkingEntryRecord record = entryMapper.selectUnExitByPlate(plateNumber);
        if (record == null) {
            throw new BusinessException("未找到该车辆的入场记录");
        }
        LocalDateTime exitTime = LocalDateTime.now();
        long minutes = Duration.between(record.getEntryTime(), exitTime).toMinutes();
        record.setExitTime(exitTime);
        entryMapper.updateById(record);

        ParkingSpace space = spaceMapper.selectById(record.getSpaceId());
        space.setStatus(STATUS_FREE);
        spaceMapper.updateById(space);

        BigDecimal originalAmount = BigDecimal.ZERO;
        BillingRule rule = billingRuleMapper.selectDefault();
        if (rule != null && (record.getEntryType() == null || record.getEntryType() == ENTRY_TEMP)) {
            originalAmount = calculateFee(rule, minutes);
        }
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (couponId != null && originalAmount.compareTo(BigDecimal.ZERO) > 0) {
            discountAmount = originalAmount.multiply(BigDecimal.valueOf(0.1)); // 简化：优惠10%
        }
        BigDecimal finalAmount = originalAmount.subtract(discountAmount).max(BigDecimal.ZERO);

        ParkingOrder order = new ParkingOrder();
        order.setOrderNo("P" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8));
        order.setEntryRecordId(record.getId());
        order.setUserId(userId != null ? userId : record.getUserId());
        order.setPlateNumber(record.getPlateNumber());
        order.setZoneId(record.getZoneId());
        order.setSpaceId(record.getSpaceId());
        order.setEntryTime(record.getEntryTime());
        order.setExitTime(exitTime);
        order.setDurationMinutes((int) minutes);
        order.setBillingRuleId(rule != null ? rule.getId() : null);
        order.setOriginalAmount(originalAmount);
        order.setDiscountAmount(discountAmount);
        order.setCouponId(couponId);
        order.setFinalAmount(finalAmount);
        order.setPayStatus(0);
        orderMapper.insert(order);
        return order;
    }

    public ParkingOrder pay(Long orderId, String payType, String transactionId) {
        ParkingOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        if (order.getPayStatus() == 1) throw new BusinessException("订单已支付");
        order.setPayStatus(1);
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        order.setTransactionId(transactionId != null ? transactionId : "MOCK-" + System.currentTimeMillis());
        orderMapper.updateById(order);
        return order;
    }

    private BigDecimal calculateFee(BillingRule rule, long minutes) {
        if (rule.getFreeMinutes() != null && minutes <= rule.getFreeMinutes()) {
            return BigDecimal.ZERO;
        }
        BigDecimal base = rule.getBasePrice() != null ? rule.getBasePrice() : BigDecimal.ZERO;
        BigDecimal unit = rule.getUnitPrice() != null ? rule.getUnitPrice() : BigDecimal.ZERO;
        if (rule.getRuleType() != null && rule.getRuleType() == 2) {
            return base.add(unit);
        }
        long chargeMinutes = minutes - (rule.getFreeMinutes() != null ? rule.getFreeMinutes() : 0);
        long hours = (chargeMinutes + 59) / 60;
        if (hours <= 0) return base;
        BigDecimal amount = base.add(unit.multiply(BigDecimal.valueOf(hours - 1)));
        if (rule.getMaxDailyAmount() != null && amount.compareTo(rule.getMaxDailyAmount()) > 0) {
            return rule.getMaxDailyAmount();
        }
        return amount;
    }

    private String normalizePlate(String plate) {
        return plate != null ? plate.trim().toUpperCase() : "";
    }
}
