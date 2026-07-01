package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class DriverRequest {
    @NotBlank(message = "司机姓名不能为空")
    private String name;

    private String phone;
    private String idCard;
    private String licenseNo;
    private String licenseType;
    private String status;
}
