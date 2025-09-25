package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单请求DTO
 */
@Data
@Schema(description = "创建订单请求")
public class OrderCreateDTO {

    @Schema(description = "快递类型ID", example = "1")
    @NotNull(message = "快递类型ID不能为空")
    @Positive(message = "快递类型ID必须为正数")
    private Integer typeId;

    @Schema(description = "取件地点", example = "菜鸟驿站")
    @NotBlank(message = "取件地点不能为空")
    @Size(max = 100, message = "取件地点不能超过100个字符")
    private String pickupLocation;

    @Schema(description = "取件码", example = "1234")
    @NotBlank(message = "取件码不能为空")
    @Size(max = 20, message = "取件码不能超过20个字符")
    private String pickupCode;

    @Schema(description = "配送地址ID", example = "1")
    @NotNull(message = "配送地址ID不能为空")
    @Positive(message = "配送地址ID必须为正数")
    private Integer deliveryAddressId;

    @Schema(description = "订单描述", example = "普通快递，请小心轻放")
    @Size(max = 500, message = "订单描述不能超过500个字符")
    private String description;

    @Schema(description = "代取费用", example = "5.00")
    @NotNull(message = "代取费用不能为空")
    @DecimalMin(value = "0.01", message = "代取费用必须大于0")
    @DecimalMax(value = "999.99", message = "代取费用不能超过999.99")
    @Digits(integer = 3, fraction = 2, message = "代取费用格式不正确")
    private BigDecimal reward;
}