package com.parking.controller;

import com.parking.common.Result;
import com.parking.entity.UserVehicle;
import com.parking.mapper.UserVehicleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/user/vehicle")
@RequiredArgsConstructor
public class UserVehicleController {

    private final UserVehicleMapper vehicleMapper;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<List<UserVehicle>> list(HttpServletRequest request) {
        return Result.ok(vehicleMapper.selectByUserId(getUserId(request)));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody UserVehicle vehicle, HttpServletRequest request) {
        vehicle.setUserId(getUserId(request));
        if (vehicle.getIsDefault() == null) vehicle.setIsDefault(0);
        if (vehicle.getId() == null) {
            vehicleMapper.insert(vehicle);
        } else {
            vehicleMapper.updateById(vehicle);
        }
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        UserVehicle v = vehicleMapper.selectById(id);
        if (v != null && v.getUserId().equals(getUserId(request))) {
            vehicleMapper.deleteById(id);
        }
        return Result.ok();
    }
}
