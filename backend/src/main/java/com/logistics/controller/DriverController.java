package com.logistics.controller;

import com.logistics.common.PageResult;
import com.logistics.common.Result;
import com.logistics.dto.DriverRequest;
import com.logistics.entity.Driver;
import com.logistics.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/page")
    public Result<PageResult<Driver>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String status) {
        return Result.success(driverService.page(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/all")
    public Result<List<Driver>> all() {
        return Result.success(driverService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Driver> getById(@PathVariable Long id) {
        return Result.success(driverService.getById(id));
    }

    @PostMapping
    public Result<Driver> create(@RequestBody @Valid DriverRequest req) {
        return Result.success(driverService.create(req));
    }

    @PutMapping("/{id}")
    public Result<Driver> update(@PathVariable Long id, @RequestBody @Valid DriverRequest req) {
        return Result.success(driverService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        driverService.delete(id);
        return Result.success();
    }
}
