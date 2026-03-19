package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MonthlyCardType implements Serializable {
    private Long id;
    private String cardName;
    /** 1月卡 2季卡 3年卡 */
    private Integer cardType;
    private Integer durationDays;
    private BigDecimal price;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
