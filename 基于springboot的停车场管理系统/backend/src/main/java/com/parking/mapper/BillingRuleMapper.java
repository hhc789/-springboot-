package com.parking.mapper;

import com.parking.entity.BillingRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BillingRuleMapper {
    int insert(BillingRule rule);
    int updateById(BillingRule rule);
    int deleteById(@Param("id") Long id);
    BillingRule selectById(@Param("id") Long id);
    List<BillingRule> selectAll();
    BillingRule selectDefault();
}
