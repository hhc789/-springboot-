package com.parking.mapper;

import com.parking.entity.ParkingSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ParkingSpaceMapper {
    int insert(ParkingSpace space);
    int updateById(ParkingSpace space);
    int deleteById(@Param("id") Long id);
    ParkingSpace selectById(@Param("id") Long id);
    List<ParkingSpace> selectByZoneId(@Param("zoneId") Long zoneId);
    List<ParkingSpace> selectByZoneIdAndStatus(@Param("zoneId") Long zoneId, @Param("status") Integer status);
    int countByZoneIdAndStatus(@Param("zoneId") Long zoneId, @Param("status") Integer status);
}
