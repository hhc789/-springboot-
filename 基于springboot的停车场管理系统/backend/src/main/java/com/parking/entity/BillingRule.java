package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class BillingRule implements Serializable {
    private Long id;
    private String ruleName;
    /** 1按小时 2按次 3日夜不同价 4高峰期分段 */
    private Integer ruleType;
    private BigDecimal basePrice;
    private BigDecimal unitPrice;
    private Integer freeMinutes;
    private BigDecimal maxDailyAmount;
    private LocalTime peakStartTime;
    private LocalTime peakEndTime;
    private BigDecimal peakUnitPrice;
    private Integer isDefault;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
