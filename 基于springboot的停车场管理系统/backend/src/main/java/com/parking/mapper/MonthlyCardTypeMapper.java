package com.parking.mapper;

import com.parking.entity.MonthlyCardType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MonthlyCardTypeMapper {
    int insert(MonthlyCardType t);
    int updateById(MonthlyCardType t);
    int deleteById(@Param("id") Long id);
    MonthlyCardType selectById(@Param("id") Long id);
    List<MonthlyCardType> selectAll(@Param("status") Integer status);
}
