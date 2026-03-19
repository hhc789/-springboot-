package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ParkingZone implements Serializable {
    private Long id;
    private String zoneName;
    private String zoneCode;
    private Integer totalSpaces;
    private String description;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
