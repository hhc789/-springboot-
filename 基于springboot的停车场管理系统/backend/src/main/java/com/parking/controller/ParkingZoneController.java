package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.ParkingZone;
import com.parking.mapper.ParkingZoneMapper;
import com.parking.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking/zone")
@RequiredArgsConstructor
public class ParkingZoneController {

    private final ParkingZoneMapper zoneMapper;

    @GetMapping("/list")
    public Result<List<ParkingZone>> list() {
        return Result.ok(zoneMapper.selectAll());
    }

    @GetMapping("/{id}")
    public Result<ParkingZone> getById(@PathVariable Long id) {
        return Result.ok(zoneMapper.selectById(id));
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/save")
    public Result<Void> save(@RequestBody ParkingZone zone) {
        if (zone.getSortOrder() == null) zone.setSortOrder(0);
        if (zone.getId() == null) {
            if (zoneMapper.selectByCode(zone.getZoneCode()) != null) {
                throw new BusinessException("分区编码已存在");
            }
            zoneMapper.insert(zone);
        } else {
            zoneMapper.updateById(zone);
        }
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        zoneMapper.deleteById(id);
        return Result.ok();
    }
}
