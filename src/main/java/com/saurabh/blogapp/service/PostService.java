package com.saurabh.blogapp.service;

//region IMPORTS
import com.saurabh.blogapp.dto.PostRequestDto;
import com.saurabh.blogapp.dto.PostResponseDto;
import com.saurabh.blogapp.entity.Category;
import com.saurabh.blogapp.entity.Post;
import com.saurabh.blogapp.entity.User;
import com.saurabh.blogapp.exception.ResourceNotFoundException;
import com.saurabh.blogapp.exception.UnauthorizedActionException;
import com.saurabh.blogapp.interfaces.IPostService;
import com.saurabh.blogapp.repository.CategoryRepository;
import com.saurabh.blogapp.repository.PostRepository;
import com.saurabh.blogapp.repository.UserRepository;
import com.saurabh.blogapp.utility.SlugGeneration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

//endregion

@Service
@RequiredArgsConstructor
public class PostService implements IPostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    //region createPost
    @Override
    public PostResponseDto createPost(PostRequestDto dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow( () -> new ResourceNotFoundException("user not found"));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String slug = SlugGeneration.toSlug(dto.getTitle());
        if(postRepository.existsBySlug(slug)){
            slug = slug + "-" + System.currentTimeMillis();
        }

        Post post = new Post();
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setStatus(dto.getStatus());
        post.setSlug(slug);
        post.setUser(user);
        post.setCategory(category);

        Post savedPost = postRepository.save(post);
        return postResponse(savedPost);
    }
    //endregion

    //region updatePost
    @Override
    public PostResponseDto updatePost(Long id, PostRequestDto dto, Long userId) {
        Post post = postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post Not Found"));
        if(!post.getUser().getId().equals(userId)){
            throw new UnauthorizedActionException("You can not modify this post");
        }
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setStatus(dto.getStatus());

        Post updatedPost = postRepository.save(post);
        return postResponse(updatedPost);
    }
    //endregion

    //region softDeletePost
    @Override
    public void softDeletePost(Long id, Long userId) {
        Post post = postRepository.findById(id).orElseThrow();
        if(!post.getUser().getId().equals(userId))
        {
            throw new UnauthorizedActionException("Not Allowed to delete this post");
        }
        post.setDeleted(true);
        postRepository.save(post);
    }
    //endregion

    //region getAllPosts
    @Override
    public List<PostResponseDto> getAllPosts() {
        return postRepository.findAllByDeletedFalse().stream().map(this::postResponse)
                .collect(Collectors.toList());
    }
    //endregion

    //region getPostBySlug
    @Override
    public PostResponseDto getPostBySlug(String slug) {
        Post post = postRepository.findBySlug(slug).orElseThrow( () -> new ResourceNotFoundException("Post not found"));

        return postResponse(post);
    }
    //endregion

    //region postResponse
    private PostResponseDto postResponse(Post post){
        PostResponseDto dto = new PostResponseDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setTitle(post.getTitle());
        dto.setSlug(post.getSlug());
        dto.setContent(post.getContent());
        dto.setCategoryName(post.getCategory().getName());
        dto.setAuthorName(post.getUser().getName());
        dto.setStatus(post.getStatus().name());
        dto.setCreatedAt(post.getCreatedAt());

        return dto;
    }
    //endregion

}
