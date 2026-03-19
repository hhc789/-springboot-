package com.parking.service;

import com.parking.common.BusinessException;
import com.parking.entity.SysUser;
import com.parking.mapper.SysUserMapper;
import com.parking.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;

    public Map<String, Object> page(String keyword, Integer status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<SysUser> list = userMapper.selectPage(keyword, status, offset, pageSize);
        long total = userMapper.countPage(keyword, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    public SysUser getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) user.setPassword(null);
        return user;
    }

    public List<Long> getRoleIdsByUserId(Long userId) {
        return userRoleMapper.selectRoleIdsByUserId(userId);
    }

    public void save(SysUser user) {
        if (user.getId() == null) {
            if (userMapper.selectByUsername(user.getUsername(), 0) != null) {
                throw new BusinessException("用户名已存在");
            }
            user.setPassword(StringUtils.hasText(user.getPassword()) ? user.getPassword() : "123456");
            user.setStatus(1);
            userMapper.insert(user);
        } else {
            SysUser exist = userMapper.selectById(user.getId());
            if (exist == null) throw new BusinessException("用户不存在");
            if (StringUtils.hasText(user.getPassword())) {
                user.setPassword(user.getPassword());
            } else {
                user.setPassword(null);
            }
            userMapper.updateById(user);
        }
    }

    public void updateRole(Long userId, List<Long> roleIds) {
        userRoleMapper.deleteByUserId(userId);
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                userRoleMapper.insert(userId, roleId);
            }
        }
    }

    public void deleteById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) return;
        user.setDeleted(1);
        userMapper.updateById(user);
    }
}
