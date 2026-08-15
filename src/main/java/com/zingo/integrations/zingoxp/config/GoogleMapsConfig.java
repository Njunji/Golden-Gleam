package com.zingo.integrations.zingoxp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleMapsConfig {

    @Value("${google.maps.api-key}")
    private String apiKey;

    public String getApiKey() { return apiKey; }

    public String buildDirectionsUrl(double fromLat, double fromLng,
                                     double toLat, double toLng) {
        return String.format(
                "https://www.google.com/maps/dir/?api=1&origin=%f,%f&destination=%f,%f&travelmode=driving",
                fromLat, fromLng, toLat, toLng
        );
    }

    public String buildStaticMapUrl(double shopLat, double shopLng, String shopName) {
        return String.format(
                "https://maps.googleapis.com/maps/api/staticmap" +
                        "?center=%f,%f&zoom=15&size=400x200&markers=color:red|label:S|%f,%f&key=%s",
                shopLat, shopLng, shopLat, shopLng, apiKey
        );
    }
}