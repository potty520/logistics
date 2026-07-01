package com.logistics.controller;

import com.logistics.common.Result;
import com.logistics.dto.DashboardVO;
import com.logistics.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<DashboardVO> overview() {
        return Result.success(dashboardService.overview());
    }
}
