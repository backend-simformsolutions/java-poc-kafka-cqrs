package com.poc.gateway.repository;

import com.poc.gateway.entity.GatewayInfo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GatewayMetadataRepository {

    public List<GatewayInfo> getInfo() {
        return List.of(new GatewayInfo("api-gateway", "Routes command and query APIs"));
    }
}
