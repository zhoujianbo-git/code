package com.itzhou.express_delivery.dto;

import com.itzhou.express_delivery.validation.Building;
import com.itzhou.express_delivery.validation.Campus;
import com.itzhou.express_delivery.validation.Room;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 添加地址请求DTO
 */
@Data
@Schema(description = "添加地址请求")
public class AddressCreateDTO {

    @Schema(description = "地址名称", example = "宿舍")
    @NotBlank(message = "地址名称不能为空")
    @Size(min = 2, max = 50, message = "地址名称长度应在2-50个字符之间")
    private String addressName;

    @Schema(description = "校区", example = "东校区")
    @NotBlank(message = "校区不能为空")
    @Campus(message = "校区不正确，支持的校区：东校区、西校区、南校区、北校区、主校区、新校区")
    private String campus;

    @Schema(description = "楼栋", example = "1楼")
    @NotBlank(message = "楼栋不能为空")
    @Building(message = "楼栋格式不正确")
    private String building;

    @Schema(description = "房间号", example = "101")
    @NotBlank(message = "房间号不能为空")
    @Room(message = "房间号格式不正确，只能包含字母、数字和连字符")
    private String room;

    @Schema(description = "是否为默认地址", example = "false")
    private Boolean isDefault;
}