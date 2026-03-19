package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.ParkingSpace;
import com.parking.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking/space")
@RequiredArgsConstructor
public class ParkingSpaceController {

    private final ParkingSpaceMapper spaceMapper;

    @GetMapping("/list")
    public Result<List<ParkingSpace>> list(@RequestParam Long zoneId) {
        return Result.ok(spaceMapper.selectByZoneId(zoneId));
    }

    @GetMapping("/{id}")
    public Result<ParkingSpace> getById(@PathVariable Long id) {
        return Result.ok(spaceMapper.selectById(id));
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/save")
    public Result<Void> save(@RequestBody ParkingSpace space) {
        if (space.getId() == null) {
            space.setStatus(0);
            spaceMapper.insert(space);
        } else {
            spaceMapper.updateById(space);
        }
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/batch")
    public Result<Void> batchCreate(@RequestParam Long zoneId, @RequestParam int count) {
        List<ParkingSpace> existing = spaceMapper.selectByZoneId(zoneId);
        int start = existing.size() + 1;
        for (int i = 0; i < count; i++) {
            ParkingSpace s = new ParkingSpace();
            s.setZoneId(zoneId);
            s.setSpaceCode(zoneId + "-" + String.format("%03d", start + i));
            s.setSpaceNumber(start + i);
            s.setStatus(0);
            spaceMapper.insert(s);
        }
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        spaceMapper.deleteById(id);
        return Result.ok();
    }
}
