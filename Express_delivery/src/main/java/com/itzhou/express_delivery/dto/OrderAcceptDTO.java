package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 代取员接单请求DTO
 * @author 32584
 */
@Data
@Schema(description = "代取员接单请求DTO")
public class OrderAcceptDTO {

    @Schema(description = "代取员ID", example = "1")
    @NotNull(message = "代取员ID不能为空")
    @Positive(message = "代取员ID必须为正数")
    private Integer courierId;

    @Schema(description = "接单备注", example = "我会尽快处理您的订单")
    private String remark;
}