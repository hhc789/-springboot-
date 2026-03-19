package com.parking.mapper;

import com.parking.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserCouponMapper {
    int insert(UserCoupon uc);
    int updateById(UserCoupon uc);
    UserCoupon selectById(@Param("id") Long id);
    List<UserCoupon> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status);
}
