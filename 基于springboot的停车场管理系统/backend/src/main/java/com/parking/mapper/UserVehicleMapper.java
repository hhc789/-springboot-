package com.parking.mapper;

import com.parking.entity.UserVehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserVehicleMapper {
    int insert(UserVehicle uv);
    int updateById(UserVehicle uv);
    int deleteById(@Param("id") Long id);
    UserVehicle selectById(@Param("id") Long id);
    List<UserVehicle> selectByUserId(@Param("userId") Long userId);
}
