package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserVehicle implements Serializable {
    private Long id;
    private Long userId;
    private String plateNumber;
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
