package com.poc.gateway.service;

import com.poc.gateway.entity.GatewayInfo;
import com.poc.gateway.repository.GatewayMetadataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GatewayInfoService {

    private final GatewayMetadataRepository gatewayMetadataRepository;

    public GatewayInfoService(GatewayMetadataRepository gatewayMetadataRepository) {
        this.gatewayMetadataRepository = gatewayMetadataRepository;
    }

    public List<GatewayInfo> info() {
        return gatewayMetadataRepository.getInfo();
    }
}
