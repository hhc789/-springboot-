package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserMonthlyCard implements Serializable {
    private Long id;
    private Long userId;
    private Long cardTypeId;
    private String plateNumber;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
