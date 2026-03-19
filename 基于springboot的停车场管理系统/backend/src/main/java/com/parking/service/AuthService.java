package com.parking.service;

import com.parking.common.BusinessException;
import com.parking.entity.SysRole;
import com.parking.entity.SysUser;
import com.parking.mapper.SysRoleMapper;
import com.parking.mapper.SysUserMapper;
import com.parking.mapper.SysUserRoleMapper;
import com.parking.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final JwtUtil jwtUtil;

    public LoginVO login(String username, String password) {
        SysUser user = userMapper.selectByUsername(username, 0);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }
        if (!password.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        List<SysRole> roles = roleMapper.selectByUserId(user.getId());
        String roleCode = roles.isEmpty() ? "USER" : roles.get(0).getRoleCode();
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roleCode);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRoleCode(roleCode);
        vo.setRoleNames(roles.stream().map(SysRole::getRoleName).collect(Collectors.joining(",")));
        return vo;
    }

    public void register(String username, String password, String phone, String nickname) {
        if (userMapper.selectByUsername(username, 0) != null) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setPhone(phone);
        user.setNickname(nickname != null ? nickname : username);
        user.setStatus(1);
        userMapper.insert(user);
        SysRole userRole = roleMapper.selectByCode("USER");
        if (userRole != null) {
            userRoleMapper.insert(user.getId(), userRole.getId());
        }
    }

    @Data
    public static class LoginVO {
        private String token;
        private Long userId;
        private String username;
        private String nickname;
        private String roleCode;
        private String roleNames;
    }
}
