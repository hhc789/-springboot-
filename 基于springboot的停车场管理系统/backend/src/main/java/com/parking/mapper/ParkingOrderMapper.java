package com.parking.mapper;

import com.parking.entity.ParkingOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ParkingOrderMapper {
    int insert(ParkingOrder order);
    int updateById(ParkingOrder order);
    ParkingOrder selectById(@Param("id") Long id);
    ParkingOrder selectByOrderNo(@Param("orderNo") String orderNo);
    ParkingOrder selectByEntryRecordId(@Param("entryRecordId") Long entryRecordId);
    List<ParkingOrder> selectPage(@Param("orderNo") String orderNo, @Param("payStatus") Integer payStatus, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("orderNo") String orderNo, @Param("payStatus") Integer payStatus);
    BigDecimal sumPaidAmountByTimeRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    int countPaidByTimeRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
