package com.basespringboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "Données d'un emoji récupéré depuis l'API externe EmojiHub")
public class EmojiResponseDto {

    @Schema(example = "grinning face")
    private String name;

    @Schema(example = "smileys and people")
    private String category;

    @Schema(example = "face positive")
    private String group;

    @Schema(example = "[\"&#128512;\"]")
    private List<String> htmlCode;

    @Schema(example = "[\"U+1F600\"]")
    private List<String> unicode;

    @Schema(example = "😀", description = "Caractère emoji converti prêt à l'emploi")
    public String getCharacter() {
        if (unicode == null || unicode.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String code : unicode) {
            int codePoint = Integer.parseInt(code.replace("U+", ""), 16);
            sb.appendCodePoint(codePoint);
        }
        return sb.toString();
    }
}