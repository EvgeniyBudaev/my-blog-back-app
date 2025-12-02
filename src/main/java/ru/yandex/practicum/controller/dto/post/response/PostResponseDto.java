package ru.yandex.practicum.controller.dto.post.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PostResponseDto {
    private Long id;
    private String title;
    private String text;
    private int likesCount;
    private int commentsCount;
    private List<String> tags;
}