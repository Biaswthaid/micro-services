package com.ecommerce.logistics.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("shipments")
public class Shipment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long logisticsCompanyId;
    private String trackingNo;
    private Integer status;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
