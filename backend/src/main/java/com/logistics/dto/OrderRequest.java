package com.logistics.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class OrderRequest {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    @NotBlank(message = "发货人不能为空")
    private String senderName;

    private String senderPhone;
    private String senderAddress;

    @NotBlank(message = "收货人不能为空")
    private String receiverName;

    private String receiverPhone;
    private String receiverAddress;

    private String goodsName;
    private BigDecimal goodsWeight;
    private BigDecimal goodsVolume;
    private Integer quantity = 1;
    private BigDecimal freight;
    private Long warehouseId;
    private Long vehicleId;
    private Long driverId;
    private String remark;
}
