package com.saurabh.blogapp.dto;

import com.saurabh.blogapp.enums.PostStatus;
import lombok.Data;

@Data
public class PostRequestDto {
    private String title;
    private String content;
    private Long categoryId;
    private PostStatus status;
}
