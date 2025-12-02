package ru.yandex.practicum.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.controller.dto.comment.request.CommentCreateRequestDto;
import ru.yandex.practicum.controller.dto.comment.response.CommentResponseDto;
import ru.yandex.practicum.service.CommentService;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/posts/{postId}/comments")
@RestController
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponseDto> createPostComment(@PathVariable("postId") Long postId,
                                                                @RequestBody @Valid CommentCreateRequestDto dto) {
        log.info("CommentController::createPostComment {}: {} begins", postId, dto);
        var response = new ResponseEntity<>(commentService.addPostComment(postId, dto), HttpStatus.CREATED);
        log.info("CommentController::createPost {}: {} ends. Result: {}", postId, dto, response.getBody());
        return response;
    }

    @GetMapping
    public ResponseEntity<List<CommentResponseDto>> getPostComments(@PathVariable("postId") Long postId) {
        log.info("CommentController::getPostComments {} begins", postId);
        var response = ResponseEntity.ok(commentService.findPostComments(postId));
        log.info("CommentController::getPostComments {} ends. Result: {}", postId, response.getBody());
        return response;
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponseDto> getPostComment(@PathVariable("postId") Long postId,
                                                     @PathVariable("commentId") Long commentId) {
        log.info("CommentController::getPostComment {}: {} begins", postId, commentId);
        var response = ResponseEntity.ok(commentService.findPostComment(postId, commentId));
        log.info("CommentController::getPostComment {}: {} ends. Result: {}", postId, commentId, response.getBody());
        return response;
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponseDto> updatePostComment(@PathVariable("postId") Long postId,
                                                        @PathVariable("commentId") Long commentId,
                                                        @RequestBody @Valid CommentResponseDto commentDto) {
        log.info("CommentController::updatePostComment {}: {}: {} begins", postId, commentId, commentDto);
        var response = ResponseEntity.ok(commentService.updatePostComment(postId, commentId, commentDto));
        log.info("CommentController::updatePostComment {}: {}: {} ends. Result: {}",
                postId, commentId, commentDto, response.getBody());
        return response;
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deletePostComment(@PathVariable("postId") Long postId,
                                                  @PathVariable("commentId") Long commentId) {
        log.info("CommentController::deletePostComment {}: {} begins", postId, commentId);
        commentService.deletePostComment(postId, commentId);
        log.info("CommentController::deletePostComment {}: {} ends", postId, commentId);
        return ResponseEntity.ok().build();
    }
}
