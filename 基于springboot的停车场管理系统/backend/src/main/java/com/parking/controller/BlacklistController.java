package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.Blacklist;
import com.parking.mapper.BlacklistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/blacklist")
@RequiredArgsConstructor
public class BlacklistController {

    private final BlacklistMapper blacklistMapper;

    @RequireRole({"SUPER_ADMIN", "ADMIN"})
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Blacklist> list = blacklistMapper.selectPage(plateNumber, status, offset, pageSize);
        long total = blacklistMapper.countPage(plateNumber, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Blacklist b) {
        if (b.getStatus() == null) b.setStatus(1);
        if (b.getId() == null) blacklistMapper.insert(b);
        else blacklistMapper.updateById(b);
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Blacklist b = blacklistMapper.selectById(id);
        if (b != null) {
            b.setStatus(0);
            blacklistMapper.updateById(b);
        }
        return Result.ok();
    }
}
