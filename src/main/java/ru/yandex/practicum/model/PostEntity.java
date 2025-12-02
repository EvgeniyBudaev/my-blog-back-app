package ru.yandex.practicum.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PostEntity {
    private Long id;
    private String title;
    private String text;
    private int likesCount;
    private int commentsCount;
    private List<TagEntity> tags;
}
