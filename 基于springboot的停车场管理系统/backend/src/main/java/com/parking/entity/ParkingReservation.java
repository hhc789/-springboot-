package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ParkingReservation implements Serializable {
    private Long id;
    private Long userId;
    private String plateNumber;
    private Long zoneId;
    private Long spaceId;
    private LocalDateTime reservedStartTime;
    private LocalDateTime reservedEndTime;
    private BigDecimal depositAmount;
    private Integer depositPaid;
    /** 0待入场 1已入场 2已取消 3已过期 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
