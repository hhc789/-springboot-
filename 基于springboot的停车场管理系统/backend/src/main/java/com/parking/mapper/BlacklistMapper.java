package com.parking.mapper;

import com.parking.entity.Blacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BlacklistMapper {
    int insert(Blacklist b);
    int updateById(Blacklist b);
    Blacklist selectById(@Param("id") Long id);
    Blacklist selectByPlateAndStatus(@Param("plateNumber") String plateNumber, @Param("status") Integer status);
    List<Blacklist> selectPage(@Param("plateNumber") String plateNumber, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("plateNumber") String plateNumber, @Param("status") Integer status);
}
