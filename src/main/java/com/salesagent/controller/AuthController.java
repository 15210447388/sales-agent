/*
 * Copyright (c) 2026 sales-agent 智能销售分析agent
 * All rights reserved.
 * Author: 陈斌
 * Create Date: 2026-03-12
 * Description:
 */
package com.salesagent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.salesagent.entity.SalesRep;
import com.salesagent.repository.SalesRepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    // 销售员信息reposity
    @Autowired
    private SalesRepRepository repRepository;

    record LoginRequest(Long repId) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        QueryWrapper<SalesRep> wrapper = new QueryWrapper<>();
        wrapper.eq("id", request.repId);
        SalesRep repOpt = repRepository.selectOne(wrapper);
        if (Objects.isNull(repOpt)) {
            return ResponseEntity.badRequest().body("用户不存在");
        }

        // Sa-Token 登录，userId 作为登录标识
        StpUtil.login(repOpt.getId());

        // 把用户信息写入 Sa-Token Session，后续请求从 Session 读取
        StpUtil.getSession()
                .set("username", repOpt.getName())
                .set("role",     repOpt.getRole())
                .set("regionId", repOpt.getRegionId())
                .set("repId",    repOpt.getId());

        return ResponseEntity.ok(Map.of(
                "token",    StpUtil.getTokenValue(),
                "username", repOpt.getName(),
                "role",     repOpt.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        StpUtil.logout();
        return ResponseEntity.ok(Map.of("message", "已退出登录"));
    }
}