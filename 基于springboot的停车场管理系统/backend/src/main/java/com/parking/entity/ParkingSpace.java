package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ParkingSpace implements Serializable {
    private Long id;
    private Long zoneId;
    private String spaceCode;
    private Integer spaceNumber;
    /** 0空闲 1占用 2维护 3预约锁定 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
