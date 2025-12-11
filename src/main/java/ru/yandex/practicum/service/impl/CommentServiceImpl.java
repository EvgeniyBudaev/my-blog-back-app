package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.controller.dto.comment.request.CommentCreateRequestDto;
import ru.yandex.practicum.controller.dto.comment.response.CommentResponseDto;
import ru.yandex.practicum.exception.CommentNotFoundException;
import ru.yandex.practicum.exception.InconsistentPostDataException;
import ru.yandex.practicum.exception.PostNotFoundException;
import ru.yandex.practicum.model.CommentEntity;
import ru.yandex.practicum.repository.CommentRepository;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.service.CommentService;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    public CommentResponseDto addPostComment(@NonNull Long postId, @NonNull CommentCreateRequestDto dto) {
        log.debug("CommentServiceImpl::addPostComment post.id = {}, CommentCreateRequestDto = {} in", postId, dto);
        this.validateDataConsistency(postId, dto);
        this.checkIfPostExists(postId);

        var commentEntity = CommentEntity.builder().postId(dto.postId()).text(dto.text()).build();
        commentEntity = commentRepository.save(commentEntity);

        var commentDto = this.toCommentDto(commentEntity);
        log.debug("CommentServiceImpl::addPostComment post.id = {}, CommentCreateRequestDto = {} out. Result: {}",
                postId, dto, commentDto);
        return commentDto;
    }

    @Override
    public List<CommentResponseDto> findPostComments(@NonNull Long postId) {
        log.debug("CommentServiceImpl::findPostComments {} in", postId);
        var commentDtoList = commentRepository.findAllByPostId(postId).stream()
                .map(this::toCommentDto)
                .toList();
        log.debug("CommentServiceImpl::findPostComments {} out. Result: {}", postId, commentDtoList);
        return commentDtoList;
    }

    @Override
    public CommentResponseDto findPostComment(@NonNull Long postId, @NonNull Long commentId) {
        log.debug("CommentServiceImpl::findPostComments post.id = {}, comment.id = {} in", postId, commentId);
        var commentEntity = commentRepository.findByPostIdAndCommentId(postId, commentId)
                .orElseThrow(() -> {
                    log.error("CommentServiceImpl::findPostComment comment.id = {} for post.id = {} not found",
                            commentId, postId);
                    return new CommentNotFoundException(postId, commentId);
                });
        var commentDto = this.toCommentDto(commentEntity);
        log.debug("CommentServiceImpl::findPostComments post.id = {}, comment.id = {} out. Result: {}",
                postId, commentId, commentDto);
        return commentDto;
    }

    @Override
    @Transactional
    public CommentResponseDto updatePostComment(@NonNull Long postId, @NonNull Long commentId, @NonNull CommentResponseDto dto) {
        log.debug("CommentServiceImpl::updatePostComment post.id = {}, comment.id = {}, CommentDto = {} in",
                postId, commentId, dto);
        this.validateDataConsistency(postId, commentId, dto);
        var updatedEntityData = CommentEntity.builder()
                .id(commentId)
                .postId(dto.postId())
                .text(dto.text())
                .build();
        var updated = commentRepository.update(updatedEntityData)
                .orElseThrow(() -> {
                    log.error("CommentServiceImpl::updatePostComment post.id = {} with comment.id = {} was not found",
                            postId, commentId);
                    return new CommentNotFoundException(postId, commentId);
                });
        log.debug("CommentServiceImpl::updatePostComment post.id = {}, comment.id = {}, CommentDto = {} out. Result: {}",
                postId, commentId, dto, updated);
        return dto;
    }

    @Override
    @Transactional
    public void deletePostComment(@NonNull Long postId, @NonNull Long commentId) {
        log.debug("CommentServiceImpl::delete post.id = {}, comment.id = {} in", postId, commentId);
        int deletedRows = commentRepository.deleteByPostIdAndCommentId(postId, commentId);
        if (deletedRows == 0) {
            log.error("CommentServiceImpl::delete post.id = {} with comment.id = {} was not found", postId, commentId);
            throw new CommentNotFoundException(postId, commentId);
        }
        log.debug("CommentServiceImpl::delete post.id = {}, comment.id = {} out", postId, commentId);
    }

    private void validateDataConsistency(Long postId, Long commentId, CommentResponseDto commentDto) {
        this.validateDataConsistency(postId, new CommentCreateRequestDto(commentDto.postId(), null));
        if (!commentId.equals(commentDto.id())) {
            log.error("CommentServiceImpl::validateDataConsistency comment.id ({}) != dto.id ({})",
                    postId, commentDto.id());
            throw new InconsistentPostDataException("Request path comment.id != dto.commentId");
        }
    }

    private void validateDataConsistency(Long postId, CommentCreateRequestDto commentCreateDto) {
        if (!postId.equals(commentCreateDto.postId())) {
            log.error("CommentServiceImpl::validateDataConsistency post.id ({}) != dto.postId ({})",
                    postId, commentCreateDto.postId());
            throw new InconsistentPostDataException("Request path post.id != dto.postId");
        }
    }

    private void checkIfPostExists(Long postIdToBeChecked) {
        if (postRepository.findById(postIdToBeChecked).isEmpty()) {
            log.error("CommentServiceImpl::checkIfPostExists post.id = {} not found", postIdToBeChecked);
            throw new PostNotFoundException(postIdToBeChecked);
        }
    }

    private CommentResponseDto toCommentDto(CommentEntity commentEntity) {
        return new CommentResponseDto(commentEntity.getId(), commentEntity.getPostId(), commentEntity.getText());
    }
}
