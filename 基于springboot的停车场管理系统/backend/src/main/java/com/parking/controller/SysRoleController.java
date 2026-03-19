package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.SysRole;
import com.parking.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
@RequireRole({"SUPER_ADMIN"})
public class SysRoleController {

    private final SysRoleMapper roleMapper;

    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.ok(roleMapper.selectAll());
    }

    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.ok(roleMapper.selectById(id));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody SysRole role) {
        if (role.getId() == null) {
            roleMapper.insert(role);
        } else {
            roleMapper.updateById(role);
        }
        return Result.ok();
    }
}
