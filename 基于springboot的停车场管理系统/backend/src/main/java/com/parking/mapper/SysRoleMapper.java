package com.parking.mapper;

import com.parking.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMapper {
    List<SysRole> selectAll();
    SysRole selectById(@Param("id") Long id);
    SysRole selectByCode(@Param("roleCode") String roleCode);
    List<SysRole> selectByUserId(@Param("userId") Long userId);
    int insert(SysRole role);
    int updateById(SysRole role);
}
