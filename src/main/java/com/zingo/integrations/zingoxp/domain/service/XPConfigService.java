package com.zingo.integrations.zingoxp.domain.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoxp.domain.dtos.ZingoXPDtos;
import com.zingo.integrations.zingoxp.domain.repository.XPConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class XPConfigService {

    private final XPConfigRepository xpConfigRepository;

    public XPConfigService(XPConfigRepository xpConfigRepository) {
        this.xpConfigRepository = xpConfigRepository;
    }

    public ApiResponse<ZingoXPDtos.ConfigResponse> getConfig(String key) {
        return xpConfigRepository.findByKey(key)
                .map(c -> ApiResponse.ok("Config fetched",
                        new ZingoXPDtos.ConfigResponse(c.getKey(), c.getValue(), c.getDescription())))
                .orElse(ApiResponse.error("Config key not found: " + key));
    }

    public ApiResponse<ZingoXPDtos.ConfigResponse> updateConfig(String key, String value) {
        return xpConfigRepository.findByKey(key)
                .map(c -> {
                    c.updateValue(value);
                    xpConfigRepository.save(c);
                    return ApiResponse.ok("Config updated",
                            new ZingoXPDtos.ConfigResponse(c.getKey(), c.getValue(), c.getDescription()));
                })
                .orElse(ApiResponse.error("Config key not found: " + key));
    }
}
