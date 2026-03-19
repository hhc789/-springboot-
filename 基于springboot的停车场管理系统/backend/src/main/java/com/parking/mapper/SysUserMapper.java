package com.parking.mapper;

import com.parking.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper {
    int insert(SysUser user);
    int updateById(SysUser user);
    SysUser selectById(@Param("id") Long id);
    SysUser selectByUsername(@Param("username") String username, @Param("deleted") Integer deleted);
    SysUser selectByPhone(@Param("phone") String phone, @Param("deleted") Integer deleted);
    List<SysUser> selectPage(@Param("keyword") String keyword, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);
    long countPage(@Param("keyword") String keyword, @Param("status") Integer status);
}
