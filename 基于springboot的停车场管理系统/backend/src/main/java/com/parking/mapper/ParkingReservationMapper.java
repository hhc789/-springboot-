package com.parking.mapper;

import com.parking.entity.ParkingReservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ParkingReservationMapper {
    int insert(ParkingReservation r);
    int updateById(ParkingReservation r);
    ParkingReservation selectById(@Param("id") Long id);
    List<ParkingReservation> selectPage(@Param("userId") Long userId, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("userId") Long userId, @Param("status") Integer status);
    List<ParkingReservation> selectActiveByPlateAndTime(@Param("plateNumber") String plateNumber, @Param("start") java.time.LocalDateTime start, @Param("end") java.time.LocalDateTime end);
}
