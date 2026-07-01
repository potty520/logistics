package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class WarehouseRequest {
    @NotBlank(message = "仓库编码不能为空")
    private String code;

    @NotBlank(message = "仓库名称不能为空")
    private String name;

    private String address;
    private String manager;
    private String phone;
    private Integer capacity;
    private Integer used;
    private String status;
}
