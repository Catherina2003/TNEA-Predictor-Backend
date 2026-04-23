package com.tnea.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds all custom `app.*` keys from application.properties into a single typed bean.
 * Injected wherever JWT secrets, rate limits, or Gemini config are needed.
 */
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Gemini gemini = new Gemini();
    private final Ratelimit ratelimit = new Ratelimit();

    public Jwt getJwt() { return jwt; }
    public Gemini getGemini() { return gemini; }
    public Ratelimit getRatelimit() { return ratelimit; }

    public static class Jwt {
        private String secret;
        private long expirationMs;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Gemini {
        private String apiKey;
        private String model;
        private String baseUrl;

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    }

    public static class Ratelimit {
        private int anonymousDaily;
        private int userDaily;

        public int getAnonymousDaily() { return anonymousDaily; }
        public void setAnonymousDaily(int anonymousDaily) { this.anonymousDaily = anonymousDaily; }
        public int getUserDaily() { return userDaily; }
        public void setUserDaily(int userDaily) { this.userDaily = userDaily; }
    }
}