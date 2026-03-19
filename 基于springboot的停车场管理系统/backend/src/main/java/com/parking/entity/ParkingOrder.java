package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ParkingOrder implements Serializable {
    private Long id;
    private String orderNo;
    private Long entryRecordId;
    private Long userId;
    private String plateNumber;
    private Long zoneId;
    private Long spaceId;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Integer durationMinutes;
    private Long billingRuleId;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private Long couponId;
    private BigDecimal finalAmount;
    /** 0未支付 1已支付 2已退款 3已取消 */
    private Integer payStatus;
    private String payType;
    private LocalDateTime payTime;
    private String transactionId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
