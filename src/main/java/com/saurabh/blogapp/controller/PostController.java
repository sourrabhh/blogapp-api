package com.saurabh.blogapp.controller;

//region Imports
import com.saurabh.blogapp.dto.PostRequestDto;
import com.saurabh.blogapp.dto.PostResponseDto;
import com.saurabh.blogapp.security.CustomUserDetails;
import com.saurabh.blogapp.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
//endregion

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    //region create
    @PostMapping
    public PostResponseDto create(@RequestBody PostRequestDto dto, Authentication auth){
        CustomUserDetails userDetails =(CustomUserDetails)auth.getPrincipal();
        assert userDetails != null;
        Long userId = userDetails.getId();
        return postService.createPost(dto, userId);
    }
    //endregion

    //region update
    @PutMapping("/{id}")
    public PostResponseDto update(@PathVariable Long id, @RequestBody PostRequestDto dto, Authentication auth){
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        assert userDetails != null;
        Long userId = userDetails.getId();
        return postService.updatePost(id, dto ,userId);
    }
    //endregion

    //region softDelete
    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable Long id, Authentication auth){
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        assert userDetails != null;
        Long userId = userDetails.getId();
        postService.softDeletePost(id, userId);
    }
    //endregion

    //region getAll
    @GetMapping
    public List<PostResponseDto> getAll(){
        return postService.getAllPosts();
    }
    //endregion

    //region  getBySlug
    @GetMapping("/{slug}")
    public PostResponseDto getBySlug(@PathVariable String slug){
        return postService.getPostBySlug(slug);
    }
    //endregion
}
