package com.parking.mapper;

import com.parking.entity.ParkingEntryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ParkingEntryRecordMapper {
    int insert(ParkingEntryRecord r);
    int updateById(ParkingEntryRecord r);
    ParkingEntryRecord selectById(@Param("id") Long id);
    ParkingEntryRecord selectUnExitByPlate(@Param("plateNumber") String plateNumber);
    List<ParkingEntryRecord> selectPage(@Param("plateNumber") String plateNumber, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("plateNumber") String plateNumber);
    int countUnExit();
    List<ParkingEntryRecord> selectByEntryTimeRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
