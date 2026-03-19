package com.parking.mapper;

import com.parking.entity.UserMonthlyCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMonthlyCardMapper {
    int insert(UserMonthlyCard c);
    int updateById(UserMonthlyCard c);
    UserMonthlyCard selectById(@Param("id") Long id);
    List<UserMonthlyCard> selectByUserId(@Param("userId") Long userId);
    UserMonthlyCard selectValidByPlate(@Param("plateNumber") String plateNumber, @Param("now") LocalDateTime now);
}
