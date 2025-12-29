package com.saurabh.blogapp.repository;

import com.saurabh.blogapp.entity.Category;
import com.saurabh.blogapp.entity.Post;
import com.saurabh.blogapp.entity.User;
import com.saurabh.blogapp.enums.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>
{
    Optional<Post> findBySlugAndDeletedFalse(String slug);

    List<Post> findAllByDeletedFalse();

    boolean existsBySlug(String slug);

    // 1) Slug-based search
    Optional<Post> findBySlug(String slug);

    // 2) Category filtering
    Page<Post> findByCategoryAndDeletedFalse(Category category, Pageable pageable);

    // 3) User filtering
    Page<Post> findByUserAndDeletedFalse(User user, Pageable pageable);

    // 4) Only PUBLISHED posts
    Page<Post> findByStatusAndDeletedFalse(PostStatus status,Pageable pageable);

    // 5) Full-text search (title & content)
    @Query("SELECT p FROM Post p WHERE p.deleted = false AND " +
            "(LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Post> searchPosts(String keyword, Pageable pageable);

    // 6) Retrieve all non-deleted posts
    Page<Post> findByDeletedFalse(Pageable pageable);
}
