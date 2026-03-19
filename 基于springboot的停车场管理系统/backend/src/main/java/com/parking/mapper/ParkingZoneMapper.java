package com.parking.mapper;

import com.parking.entity.ParkingZone;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ParkingZoneMapper {
    int insert(ParkingZone zone);
    int updateById(ParkingZone zone);
    int deleteById(@Param("id") Long id);
    ParkingZone selectById(@Param("id") Long id);
    List<ParkingZone> selectAll();
    ParkingZone selectByCode(@Param("zoneCode") String zoneCode);
}
