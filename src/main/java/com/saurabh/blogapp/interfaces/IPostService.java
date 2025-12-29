package com.saurabh.blogapp.interfaces;

import com.saurabh.blogapp.dto.PostRequestDto;
import com.saurabh.blogapp.dto.PostResponseDto;

import java.util.List;

public interface IPostService {
    PostResponseDto createPost(PostRequestDto dto, Long userId);

    PostResponseDto updatePost(Long id, PostRequestDto dto, Long userId);
    void softDeletePost(Long id, Long userId);
    List<PostResponseDto> getAllPosts();
    PostResponseDto getPostBySlug(String slug);
}
