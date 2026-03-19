package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ParkingEntryRecord implements Serializable {
    private Long id;
    private String plateNumber;
    private Long zoneId;
    private Long spaceId;
    private LocalDateTime entryTime;
    /** 0临时车 1预约车 2月卡 */
    private Integer entryType;
    private Long reservationId;
    private Long monthlyCardId;
    private Long userId;
    private LocalDateTime exitTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
