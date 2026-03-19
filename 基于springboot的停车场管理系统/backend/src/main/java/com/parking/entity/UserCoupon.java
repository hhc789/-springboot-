package com.parking.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserCoupon implements Serializable {
    private Long id;
    private Long userId;
    private Long couponId;
    private Long orderId;
    /** 0未使用 1已使用 2已过期 */
    private Integer status;
    private LocalDateTime receiveTime;
    private LocalDateTime useTime;
}
