package com.basespringboot.controller;

import com.basespringboot.dto.EmojiResponseDto;
import com.basespringboot.dto.PostDto;
import com.basespringboot.entity.Post;
import com.basespringboot.service.EmojiService;
import com.basespringboot.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emojis")
@RequiredArgsConstructor
@Tag(name = "Emojis", description = "Intégration avec l'API externe EmojiHub")
public class EmojiController {

    private final EmojiService emojiService;
    private final PostService postService;

    @Operation(summary = "Récupérer un emoji aléatoire", description = "Appelle l'API externe EmojiHub pour obtenir un emoji aléatoire.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Emoji récupéré avec succès"),
            @ApiResponse(responseCode = "502", description = "Erreur de communication avec l'API externe")
    })
    @GetMapping("/random")
    public EmojiResponseDto getRandom() {
        return emojiService.getRandomEmoji();
    }

    @Operation(summary = "Lister les emojis par catégorie", description = "Exemples de catégories : smileys-and-people, animals-and-nature, food-and-drink, travel-and-places.")
    @GetMapping("/category/{category}")
    public List<EmojiResponseDto> getByCategory(
            @Parameter(description = "Nom de la catégorie EmojiHub", example = "smileys-and-people") @PathVariable String category) {
        return emojiService.getEmojisByCategory(category);
    }

    @Operation(summary = "Créer un post avec un emoji aléatoire", description = "Récupère un emoji depuis l'API externe et l'ajoute à la fin du contenu du post avant de l'enregistrer.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Post créé avec emoji"),
            @ApiResponse(responseCode = "404", description = "Auteur introuvable"),
            @ApiResponse(responseCode = "502", description = "API externe indisponible")
    })
    @PostMapping("/post")
    @ResponseStatus(HttpStatus.CREATED)
    public Post createPostWithRandomEmoji(@RequestBody PostDto postDto) {
        EmojiResponseDto emoji = emojiService.getRandomEmoji();
        postDto.setContent(postDto.getContent() + " " + emoji.getCharacter());
        return postService.createPost(postDto);
    }
}