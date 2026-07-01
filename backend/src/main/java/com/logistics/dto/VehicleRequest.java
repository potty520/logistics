package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class VehicleRequest {
    @NotBlank(message = "车牌号不能为空")
    private String plateNo;

    @NotBlank(message = "车辆类型不能为空")
    private String type;

    private BigDecimal loadCapacity;
    private BigDecimal volume;
    private Long driverId;
    private String status;
}
