package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.controller.dto.post.request.PostCreateRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostListGetRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;
import ru.yandex.practicum.controller.dto.post.response.PostListResponseDto;
import ru.yandex.practicum.controller.dto.post.response.PostResponseDto;
import ru.yandex.practicum.exception.InconsistentPostDataException;
import ru.yandex.practicum.exception.PostNotFoundException;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.repository.CommentRepository;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.repository.TagRepository;
import ru.yandex.practicum.service.PostService;
import ru.yandex.practicum.service.mapper.PostMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class PostServiceImpl implements PostService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final TagRepository tagRepository;

    @Override
    @Transactional
    public PostResponseDto create(@NonNull PostCreateRequestDto dto) {
        log.debug("PostServiceImpl::create {} in", dto);
        var postBuilder = PostEntity.builder()
                .title(dto.title())
                .text(dto.text())
                .likesCount(0)
                .commentsCount(0)
                .build();
        PostEntity postEntity = postRepository.save(postBuilder);

        var postTagTitles = tagRepository.createPostTags(postEntity.getId(), dto.tags());
        postEntity.setTags(postTagTitles);

        var postDto = postMapper.createPostDto(postEntity);
        log.debug("PostServiceImpl::create {} out", postDto);
        return postDto;
    }

    @Override
    public PostListResponseDto findAll(@NonNull PostListGetRequestDto dto) {
        log.debug("PostServiceImpl::findAll {} in", dto);
        int offset = (dto.pageNumber() - 1) * dto.pageSize();
        var textAndTagsFilters = this.getTextAndTagsFilters(dto.search());
        var postEntityPage = postRepository.findAll(
                textAndTagsFilters.searchString,
                textAndTagsFilters.tags(),
                offset,
                dto.pageSize()
        );
        var postListDto = postMapper.createPostPageDto(postEntityPage);
        log.debug("PostServiceImpl::findAll {} out. Result: {}", dto, postListDto);
        return postListDto;
    }

    @Override
    public PostResponseDto findOne(@NonNull Long postId) {
        log.debug("PostServiceImpl::findOne {} in", postId);
        var postEntity = postRepository.findById(postId)
                .orElseThrow(() -> {
                    log.error("PostServiceImpl::findOne post.id = {} not found", postId);
                    return new PostNotFoundException(postId);
                });
        var postTags = tagRepository.findAllByPostId(postId);
        postEntity.setTags(postTags);

        var postDto = postMapper.createPostDto(postEntity);
        log.debug("PostServiceImpl::findOne {} out. Result: {}", postId, postEntity);
        return postDto;
    }

    @Override
    @Transactional
    public PostResponseDto update(@NonNull Long postId, @NonNull PostUpdateRequestDto dto) {
        log.debug("PostServiceImpl::update {} -> {} in", postId, dto);
        if (!postId.equals(dto.id())) {
            log.error("PostServiceImpl::update post.id = {} (path) != post.id = {} (PostResponseDto.id)",
                    postId, dto.id());
            throw new InconsistentPostDataException("Request path post.id != request body post.id");
        }
        var postEntity = PostEntity.builder()
                .id(dto.id())
                .title(dto.title())
                .text(dto.text())
                .build();

        postEntity = postRepository.update(postEntity)
                .orElseThrow(() -> {
                    log.error("PostServiceImpl::update post.id = {} not found", postId);
                    return new PostNotFoundException(postId);
                });
        tagRepository.unlinkAllTagsFromPost(postId);
        var tagEntities = tagRepository.createPostTags(postId, dto.tags());
        postEntity.setTags(tagEntities);

        int commentsCount = commentRepository.countPostCommentsTotal(postId);
        postEntity.setCommentsCount(commentsCount);

        var postDto = postMapper.createPostDto(postEntity);
        log.debug("PostServiceImpl::update {} out", postDto);
        return postDto;
    }

    @Override
    @Transactional
    public void delete(@NonNull Long postId) {
        log.debug("PostServiceImpl::delete {} in", postId);
        int deletedRows = postRepository.deleteById(postId);
        if (deletedRows == 0) {
            log.error("PostServiceImpl::delete post.id = {} not found", postId);
            throw new PostNotFoundException(postId);
        }
        log.debug("PostServiceImpl::delete {} out", postId);
    }

    @Override
    @Transactional
    public Integer addLike(@NonNull Long postId) {
        log.debug("PostServiceImpl::addLike {} in", postId);
        var likesCount = postRepository.incrementLikesCountById(postId)
                .orElseThrow(() -> {
                            log.error("PostServiceImpl::addLike post.id = {} not found", postId);
                            return new PostNotFoundException(postId);
                        }
                );
        log.debug("PostServiceImpl::addLike {} out. Total: {}", postId, likesCount);
        return likesCount;
    }

    private PostTextAndTagsFilters getTextAndTagsFilters(@Nullable String toBeParsed) {
        if (toBeParsed == null || toBeParsed.trim().isEmpty()) {
            return new PostTextAndTagsFilters("", List.of());
        }
        var tags = new HashSet<String>();
        var searchString = new StringBuilder();
        for (String substring : toBeParsed.trim().split("\\s+")) {
            if (substring.startsWith("#") && substring.length() > 1) {
                tags.add(substring.substring(1));
            } else {
                searchString.append(substring).append(" ");
            }
        }
        if (searchString.length() > 1) {
            searchString.deleteCharAt(searchString.length() - 1);
        }
        return new PostTextAndTagsFilters(searchString.toString(), new ArrayList<>(tags));
    }

    private record PostTextAndTagsFilters(String searchString, List<String> tags) {
    }
}
