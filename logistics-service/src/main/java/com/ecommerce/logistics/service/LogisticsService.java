package com.ecommerce.logistics.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.logistics.constant.LogisticsCompany;
import com.ecommerce.logistics.constant.LogisticsStatus;
import com.ecommerce.logistics.domain.entity.Shipment;
import com.ecommerce.logistics.repository.LogisticsCompanyRepository;
import com.ecommerce.logistics.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final ShipmentRepository shipmentRepository;
    private final LogisticsCompanyRepository companyRepository;

    @Transactional
    public void createShipment(String orderNo, Long logisticsCompanyId, String trackingNo) {
        Shipment shipment = new Shipment();
        shipment.setOrderNo(orderNo);
        shipment.setLogisticsCompanyId(logisticsCompanyId);
        shipment.setTrackingNo(trackingNo);
        shipment.setStatus(LogisticsStatus.SHIPPED);
        shipment.setShipTime(LocalDateTime.now());
        
        shipmentRepository.insert(shipment);
    }

    @Transactional
    public void updateShipmentStatus(String orderNo, Integer status, String remark) {
        Shipment shipment = shipmentRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shipment>()
                .eq(Shipment::getOrderNo, orderNo)
        );

        if (shipment == null) {
            throw new BusinessException("运单不存在");
        }

        shipment.setStatus(status);
        if (status == LogisticsStatus.DELIVERED) {
            shipment.setReceiveTime(LocalDateTime.now());
        }
        
        shipmentRepository.updateById(shipment);
    }

    public Shipment getShipmentByOrderNo(String orderNo) {
        return shipmentRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shipment>()
                .eq(Shipment::getOrderNo, orderNo)
        );
    }

    public Shipment getShipmentByTrackingNo(String trackingNo) {
        return shipmentRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Shipment>()
                .eq(Shipment::getTrackingNo, trackingNo)
        );
    }
}
