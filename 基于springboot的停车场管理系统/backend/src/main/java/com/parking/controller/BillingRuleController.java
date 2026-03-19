package com.parking.controller;

import com.parking.common.RequireRole;
import com.parking.common.Result;
import com.parking.entity.BillingRule;
import com.parking.mapper.BillingRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/billing/rule")
@RequiredArgsConstructor
public class BillingRuleController {

    private final BillingRuleMapper ruleMapper;

    @GetMapping("/list")
    public Result<List<BillingRule>> list() {
        return Result.ok(ruleMapper.selectAll());
    }

    @GetMapping("/default")
    public Result<BillingRule> getDefault() {
        return Result.ok(ruleMapper.selectDefault());
    }

    @GetMapping("/{id}")
    public Result<BillingRule> getById(@PathVariable Long id) {
        return Result.ok(ruleMapper.selectById(id));
    }

    @RequireRole({"SUPER_ADMIN"})
    @PostMapping("/save")
    public Result<Void> save(@RequestBody BillingRule rule) {
        if (rule.getId() == null) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
        return Result.ok();
    }

    @RequireRole({"SUPER_ADMIN"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ruleMapper.deleteById(id);
        return Result.ok();
    }
}
