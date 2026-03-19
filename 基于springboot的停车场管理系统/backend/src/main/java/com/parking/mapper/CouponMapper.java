package com.parking.mapper;

import com.parking.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CouponMapper {
    int insert(Coupon c);
    int updateById(Coupon c);
    int deleteById(@Param("id") Long id);
    Coupon selectById(@Param("id") Long id);
    List<Coupon> selectPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("keyword") String keyword, @Param("status") Integer status);
}
