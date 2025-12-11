package ru.yandex.practicum.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.controller.dto.post.request.PostCreateRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostListGetRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;
import ru.yandex.practicum.controller.dto.post.response.PostListResponseDto;
import ru.yandex.practicum.controller.dto.post.response.PostResponseDto;
import ru.yandex.practicum.service.ImageService;
import ru.yandex.practicum.service.PostService;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {
    private final ImageService imageService;
    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponseDto> createPost(@RequestBody @Valid PostCreateRequestDto dto) {
        log.info("PostController::createPost {} begins", dto);
        var response = new ResponseEntity<>(postService.create(dto), HttpStatus.CREATED);
        log.info("PostController::createPost {} ends. Result: {}", dto, response.getBody());
        return response;
    }

    @GetMapping
    public ResponseEntity<PostListResponseDto> getPosts(@Valid PostListGetRequestDto dto) {
        log.info("PostController::getPosts {} begins", dto);
        var response = ResponseEntity.ok(postService.findAll(dto));
        log.info("PostController::getPosts {} ends. Result: {}", dto, response.getBody());
        return response;
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponseDto> getPost(@PathVariable("postId") Long postId) {
        log.info("PostController::getPost {} begins", postId);
        var response = ResponseEntity.ok(postService.findOne(postId));
        log.info("PostController::getPost {} ends. Result: {}", postId, response.getBody());
        return response;
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostResponseDto> updatePost(@PathVariable Long postId,
                                                      @RequestBody @Valid PostUpdateRequestDto postUpdateDto) {
        log.info("PostController::updatePost {} -> {} begins", postId, postUpdateDto);
        var response = ResponseEntity.ok(postService.update(postId, postUpdateDto));
        log.info("PostController::updatePost {} -> {} ends. Result: {}", postId, postUpdateDto, response.getBody());
        return response;
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        log.info("PostController::deletePost {} begins", postId);
        postService.delete(postId);
        log.info("PostController::deletePost {} ends", postId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{postId}/likes")
    public ResponseEntity<Integer> addPostLike(@PathVariable Long postId) {
        log.info("PostController::addPostLike {} begins", postId);
        var response = ResponseEntity.ok(postService.addLike(postId));
        log.info("PostController::addPostLike {} ends. Result: {}", postId, response.getBody());
        return response;
    }

    @PutMapping("/{postId}/image")
    public ResponseEntity<Void> addPostImage(@PathVariable Long postId,
                                             @NotNull @RequestParam("file") MultipartFile file) {
        log.info("PostController::addPostImage {}, {} begins", postId, file);
        imageService.upload(postId, file);
        log.info("PostController::addPostImage {}, {} ends", postId, file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{postId}/image")
    public ResponseEntity<Resource> getPostImage(@PathVariable Long postId) {
        log.info("PostController::getPostImage {} begins", postId);
        var response = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(imageService.download(postId));
        log.info("PostController::getPostImage {} ends. Result: {}", postId, response.getBody());
        return response;
    }
}
