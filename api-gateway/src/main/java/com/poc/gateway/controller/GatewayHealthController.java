package com.poc.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/gateway")
public class GatewayHealthController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("status", "ok", "service", "api-gateway");
    }
}
