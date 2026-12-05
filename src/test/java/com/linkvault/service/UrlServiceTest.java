package com.linkvault.service;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.Url;
import com.linkvault.enums.UrlStatus;
import com.linkvault.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    private UrlService urlService;

    @BeforeEach
    void setUp() {
        urlService = new UrlService(urlRepository, shortCodeGenerator, "https://short.example/");
    }

    @Test
    void createShortUrlRetriesCollisionAndReturnsNormalizedUrl() {
        LocalDateTime expiration = LocalDateTime.now().plusDays(1);
        when(shortCodeGenerator.generate()).thenReturn("Taken123", "Fresh123");
        when(urlRepository.existsByShortCode("Taken123")).thenReturn(true);
        when(urlRepository.existsByShortCode("Fresh123")).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(invocation -> {
            Url savedUrl = invocation.getArgument(0);
            savedUrl.onCreate();
            return savedUrl;
        });

        UrlResponse response = urlService.createShortUrl(
                new CreateUrlRequest(" https://example.com/article ", expiration)
        );

        assertEquals("https://example.com/article", response.getOriginalUrl());
        assertEquals("Fresh123", response.getShortCode());
        assertEquals("https://short.example/Fresh123", response.getShortUrl());
        assertEquals(UrlStatus.ACTIVE, response.getStatus());
        assertEquals(0L, response.getClickCount());
        assertEquals(expiration, response.getExpiresAt());
        verify(shortCodeGenerator, times(2)).generate();
    }

    @Test
    void createShortUrlMarksPastExpirationAsExpired() {
        when(shortCodeGenerator.generate()).thenReturn("Expired1");
        when(urlRepository.existsByShortCode("Expired1")).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(invocation -> {
            Url savedUrl = invocation.getArgument(0);
            savedUrl.onCreate();
            return savedUrl;
        });

        UrlResponse response = urlService.createShortUrl(
                new CreateUrlRequest("https://example.com/article", LocalDateTime.now().minusMinutes(1))
        );

        assertEquals(UrlStatus.EXPIRED, response.getStatus());
    }

    @Test
    void createShortUrlFailsAfterMaximumCodeGenerationAttempts() {
        when(shortCodeGenerator.generate()).thenReturn("Taken123");
        when(urlRepository.existsByShortCode(anyString())).thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> urlService.createShortUrl(
                        new CreateUrlRequest("https://example.com/article", null)
                )
        );

        assertEquals(
                "Unable to generate a unique short code after 5 attempts",
                exception.getMessage()
        );
        verify(shortCodeGenerator, times(5)).generate();
        verify(urlRepository, never()).save(any(Url.class));
    }
}
