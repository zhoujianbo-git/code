package com.itzhou.express_delivery.dto;

import com.itzhou.express_delivery.enums.OrderStatus;
import com.itzhou.express_delivery.validation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单状态更新DTO
 */
@Data
@Schema(description = "订单状态更新请求")
public class OrderUpdateStatusDTO {

    @Schema(description = "订单状态", example = "ACCEPTED", allowableValues = {"PENDING", "ACCEPTED", "IN_DELIVERY", "COMPLETED", "CANCELLED"})
    @NotNull(message = "订单状态不能为空")
    @EnumValue(enumClass = OrderStatus.class, message = "订单状态不正确")
    private String status;
}