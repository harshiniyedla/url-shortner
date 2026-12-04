package com.linkvault.service;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.Url;
import com.linkvault.enums.UrlStatus;
import com.linkvault.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UrlService {

    private static final int MAX_GENERATION_ATTEMPTS = 5;

    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final String baseUrl;

    public UrlService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        String shortCode = generateUniqueShortCode();
        Url url = new Url(request.getOriginalUrl().trim(), shortCode, request.getExpireAt());
        return toResponse(urlRepository.save(url));
    }

    private String generateUniqueShortCode() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = shortCodeGenerator.generate();
            if (!urlRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "Unable to generate a unique short code after " + MAX_GENERATION_ATTEMPTS + " attempts");
    }

    private UrlResponse toResponse(Url url) {
        UrlStatus status = Boolean.TRUE.equals(url.getActive())
                ? (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())
                        ? UrlStatus.EXPIRED
                        : UrlStatus.ACTIVE)
                : UrlStatus.DISABLED;

        return new UrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getActive(),
                status,
                url.getClickCount(),
                url.getCreatedAt(),
                url.getUpdatedAt(),
                url.getExpiresAt(),
                url.getLastAccessedAt()
        );
    }
}
