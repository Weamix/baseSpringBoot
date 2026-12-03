package com.basespringboot.service;

import com.basespringboot.dto.EmojiResponseDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Random;

@Service
public class EmojiService {

    private final RestClient restClient;
    private final Random random = new Random();

    private static final List<EmojiResponseDto> FALLBACK_EMOJIS = List.of(
            createFallback("grinning face", "smileys and people", "U+1F600"),
            createFallback("rocket", "travel and places", "U+1F680"),
            createFallback("fire", "symbols", "U+1F525"),
            createFallback("clapping hands", "smileys and people", "U+1F44F"),
            createFallback("party popper", "activities", "U+1F389"),
            createFallback("sparkles", "symbols", "U+2728"));

    public EmojiService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://emojihub.yurace.pro/api")
                .defaultHeader(HttpHeaders.USER_AGENT, "SpringBoot-InternalSocialNetwork/1.0")
                .build();
    }

    public EmojiResponseDto getRandomEmoji() {
        try {
            EmojiResponseDto response = restClient.get()
                    .uri("/random")
                    .retrieve()
                    .body(EmojiResponseDto.class);
            if (response != null && response.getUnicode() != null) {
                return response;
            }
        } catch (Exception ignored) {
        }
        return FALLBACK_EMOJIS.get(random.nextInt(FALLBACK_EMOJIS.size()));
    }

    public List<EmojiResponseDto> getEmojisByCategory(String category) {
        try {
            return restClient.get()
                    .uri("/all/category/{category}", category)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (Exception ignored) {
            return FALLBACK_EMOJIS;
        }
    }

    private static EmojiResponseDto createFallback(String name, String category, String unicode) {
        EmojiResponseDto dto = new EmojiResponseDto();
        dto.setName(name);
        dto.setCategory(category);
        dto.setGroup(category);
        dto.setUnicode(List.of(unicode));
        return dto;
    }
}