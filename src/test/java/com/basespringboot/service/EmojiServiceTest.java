package com.basespringboot.service;

import com.basespringboot.dto.EmojiResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EmojiServiceTest {

    private RestClient restClient;
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;
    private RestClient.ResponseSpec responseSpec;
    private EmojiService emojiService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        restClient = mock(RestClient.class);
        requestHeadersUriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        emojiService = new EmojiService();
        ReflectionTestUtils.setField(emojiService, "restClient", restClient);

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object[].class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
    }

    private EmojiResponseDto buildEmoji(String name, String category, String unicode) {
        EmojiResponseDto dto = new EmojiResponseDto();
        dto.setName(name);
        dto.setCategory(category);
        dto.setGroup(category);
        dto.setUnicode(List.of(unicode));
        return dto;
    }

    @Test
    void getRandomEmoji_shouldReturnApiEmoji_whenResponseIsValid() {
        EmojiResponseDto apiEmoji = buildEmoji("smiling face", "smileys and people", "U+1F60A");
        when(responseSpec.body(EmojiResponseDto.class)).thenReturn(apiEmoji);

        EmojiResponseDto result = emojiService.getRandomEmoji();

        assertNotNull(result);
        assertEquals("smiling face", result.getName());
        assertEquals(List.of("U+1F60A"), result.getUnicode());
    }

    @Test
    void getRandomEmoji_shouldReturnFallback_whenExceptionOccurs() {
        when(responseSpec.body(EmojiResponseDto.class)).thenThrow(new RestClientException("Network down"));

        EmojiResponseDto result = emojiService.getRandomEmoji();

        assertNotNull(result);
        assertNotNull(result.getName());
        assertNotNull(result.getUnicode());
        assertFalse(result.getUnicode().isEmpty());
    }

    @Test
    void getRandomEmoji_shouldReturnFallback_whenUnicodeIsNull() {
        EmojiResponseDto incompleteEmoji = new EmojiResponseDto();
        incompleteEmoji.setName("broken");
        incompleteEmoji.setUnicode(null);
        when(responseSpec.body(EmojiResponseDto.class)).thenReturn(incompleteEmoji);

        EmojiResponseDto result = emojiService.getRandomEmoji();

        assertNotNull(result);
        assertNotEquals("broken", result.getName());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getEmojisByCategory_shouldReturnCategoryList_whenApiSucceeds() {
        List<EmojiResponseDto> expected = List.of(buildEmoji("rocket", "travel and places", "U+1F680"));
        when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(expected);

        List<EmojiResponseDto> result = emojiService.getEmojisByCategory("travel-and-places");

        assertEquals(1, result.size());
        assertEquals("rocket", result.get(0).getName());
        verify(requestHeadersUriSpec).uri(eq("/all/category/{category}"), eq("travel-and-places"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getEmojisByCategory_shouldReturnFallbackList_whenExceptionOccurs() {
        when(responseSpec.body(any(ParameterizedTypeReference.class))).thenThrow(new RestClientException("Timeout"));

        List<EmojiResponseDto> result = emojiService.getEmojisByCategory("symbols");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
}