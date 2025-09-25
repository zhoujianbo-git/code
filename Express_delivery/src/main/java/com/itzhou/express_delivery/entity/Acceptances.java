package com.itzhou.express_delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 接单实体类
 * @TableName acceptances
 */
@Data
@TableName("acceptances")
public class Acceptances {
    /**
     * 接单ID（主键）
     */
    @TableId(value = "acceptance_id", type = IdType.AUTO)
    private Integer acceptanceId;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Integer orderId;

    /**
     * 代取员ID
     */
    @TableField("courier_id")
    private Integer courierId;

    /**
     * 接单时间
     */
    @TableField("accepted_at")
    private Date acceptedAt;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        Acceptances other = (Acceptances) that;
        return (this.getAcceptanceId() == null ? other.getAcceptanceId() == null : this.getAcceptanceId().equals(other.getAcceptanceId()))
            && (this.getOrderId() == null ? other.getOrderId() == null : this.getOrderId().equals(other.getOrderId()))
            && (this.getCourierId() == null ? other.getCourierId() == null : this.getCourierId().equals(other.getCourierId()))
            && (this.getAcceptedAt() == null ? other.getAcceptedAt() == null : this.getAcceptedAt().equals(other.getAcceptedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getAcceptanceId() == null) ? 0 : getAcceptanceId().hashCode());
        result = prime * result + ((getOrderId() == null) ? 0 : getOrderId().hashCode());
        result = prime * result + ((getCourierId() == null) ? 0 : getCourierId().hashCode());
        result = prime * result + ((getAcceptedAt() == null) ? 0 : getAcceptedAt().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", acceptanceId=").append(acceptanceId);
        sb.append(", orderId=").append(orderId);
        sb.append(", courierId=").append(courierId);
        sb.append(", acceptedAt=").append(acceptedAt);
        sb.append("]");
        return sb.toString();
    }
}