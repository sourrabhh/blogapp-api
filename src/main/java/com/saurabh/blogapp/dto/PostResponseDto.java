package com.saurabh.blogapp.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostResponseDto {
    private Long id;
    private String title;
    private String slug;
    private String content;
    private String categoryName;
    private String authorName;
    private String status;
    private LocalDateTime createdAt;
}
