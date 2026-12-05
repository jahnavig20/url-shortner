package com.linkvault.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UpdateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.Url;
import com.linkvault.enums.UrlStatus;
import com.linkvault.exception.DuplicateShortCodeException;
import com.linkvault.exception.InvalidShortCodeException;
import com.linkvault.exception.ResourceNotFoundException;
import com.linkvault.exception.UrlDisabledException;
import com.linkvault.exception.UrlExpiredException;
import com.linkvault.repository.UrlRepository;

@Service
public class UrlService {
    
  private static final int MAX_GENERATION_ATTEMPTS = 5;
    private static final Pattern SHORT_CODE_PATTERN = Pattern.compile("^[a-zA-Z0-9]{4,20}$");
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "originalUrl", "shortCode", "active", "clickCount",
            "createdAt", "updatedAt", "expiresAt", "lastAccessedAt"
    );

    private final UrlRepository  urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final Clock clock;
    private final String baseUrl;

    public UrlService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            Clock clock,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.clock = clock;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    // @Transactional
    // public UrlResponse createShortUrl(CreateUrlRequest request) {
    //     String shortCode = generateUniqueShortCode();
    //     Url entity = new Url(request.getOriginalUrl().trim(), shortCode, request.getExpireAt());
    //     Url saved = urlRepository.save(entity);
    //     return toResponse(saved);
    // }

    // @Transactional(readOnly = true)
    // public UrlResponse getUrlById(Long id) {
    //     Url url = findByIdOrThrow(id);
    //     return toResponse(url);
    // }

    // @Transactional(readOnly = true)
    // public UrlResponse getUrlByShortCode(String shortCode) {
    //     validateShortCode(shortCode);
    //     Url url = urlRepository.findByShortCode(shortCode)
    //             .orElseThrow(() -> new ResourceNotFoundException("URL not found for short code: " + shortCode));
    //     return toResponse(url);
    // }

    // @Transactional(readOnly = true)
    // public Page<UrlResponse> listUrls(String search, int page, int size, String sortBy, String sortDir) {
    //     String resolvedSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
    //     Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
    //     Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, resolvedSortBy));

    //     Page<Url> results = (search != null && !search.isBlank())
    //             ? urlRepository.findByOriginalUrlContainingIgnoreCase(search.trim(), pageable)
    //             : urlRepository.findAll(pageable);

    //     return results.map(this::toResponse);
    // }

    // @Transactional
    // public UrlResponse updateUrl(Long id, UpdateUrlRequest request) {
    //     Url url = findByIdOrThrow(id);
    //     if (request.getOriginalUrl() != null && !request.getOriginalUrl().isBlank()) {
    //         url.setOriginalUrl(request.getOriginalUrl().trim());
    //     }
    //     if (request.getActive() != null) {
    //         url.setActive(request.getActive());
    //     }
    //     if (request.getExpiresAt() != null) {
    //         url.setExpiresAt(request.getExpiresAt());
    //     }
    //     Url saved = urlRepository.save(url);
    //     return toResponse(saved);
    // }

    // @Transactional
    // public void deleteUrl(Long id) {
    //     Url url = findByIdOrThrow(id);
    //     urlRepository.delete(url);
    // }

    // @Transactional
    // public String resolveRedirectUrl(String shortCode) {
    //     validateShortCode(shortCode);
    //     Url url = urlRepository.findByShortCode(shortCode)
    //             .orElseThrow(() -> new ResourceNotFoundException("URL not found for short code: " + shortCode));

    //     if (!Boolean.TRUE.equals(url.getActive())) {
    //         throw new UrlDisabledException("Short URL is disabled: " + shortCode);
    //     }
    //     LocalDateTime now = LocalDateTime.now(clock);
    //     if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(now)) {
    //         throw new UrlExpiredException("Short URL has expired: " + shortCode);
    //     }

    //     url.recordClick(now);
    //     urlRepository.save(url);
    //     return url.getOriginalUrl();
    // }

    // private Url findByIdOrThrow(Long id) {
    //     return urlRepository.findById(id)
    //             .orElseThrow(() -> new ResourceNotFoundException("URL not found with id: " + id));
    // }

    // private void validateShortCode(String shortCode) {
    //     if (shortCode == null || !SHORT_CODE_PATTERN.matcher(shortCode).matches()) {
    //         throw new InvalidShortCodeException("Invalid short code format: " + shortCode);
    //     }
    // }

    // private String generateUniqueShortCode() {
    //     for (int attempt = 1; attempt <= MAX_GENERATION_ATTEMPTS; attempt++) {
    //         String candidate = shortCodeGenerator.generate();
    //         if (!urlRepository.existsByShortCode(candidate)) {
    //             return candidate;
    //         }
    //     }
    //     throw new DuplicateShortCodeException(
    //             "Unable to generate a unique short code after " + MAX_GENERATION_ATTEMPTS + " attempts");
    // }



    //     private UrlResponse toResponse(Url url) {
    //     return new UrlResponse(
    //             url.getId(),
    //             url.getOriginalUrl(),
    //             url.getShortCode(),
    //             baseUrl + "/" + url.getShortCode(),
    //             url.getActive(),
    //             resolveStatus(url),
    //             url.getClickCount(),
    //             url.getCreatedAt(),
    //             url.getUpdatedAt(),
    //             url.getExpiresAt(),
    //             url.getLastAccessedAt()
    //     );
    // }

    //  private UrlStatus resolveStatus(Url url) {
    //     if (!Boolean.TRUE.equals(url.getActive())) {
    //         return UrlStatus.DISABLED;
    //     }
    //     if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
    //         return UrlStatus.EXPIRED;
    //     }
    //     return UrlStatus.ACTIVE;
    // }

   
}
