package com.leif.service;

import com.leif.entity.Post;
import com.leif.entity.User;
import com.leif.exception.ResourceNotFoundException;
import com.leif.repository.PostRepository;
import com.leif.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Autowired
    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public List<Post> findAll() {
        return postRepository.findAll();
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
    }

    public Post findByIdWithComments(Long id) {
        Post post = postRepository.findByIdWithComments(id);
        if (post == null) {
            throw new ResourceNotFoundException("Post", id);
        }
        return post;
    }

    public List<Post> findByUserId(Long userId) {
        return postRepository.findByUserId(userId);
    }

    public List<Post> findByTitleContaining(String title) {
        return postRepository.findByTitleContaining(title);
    }

    public Post save(Post post, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        post.setUser(user);
        user.addPost(post);
        return postRepository.save(post);
    }

    public Post update(Long id, Post postDetails) {
        Post post = findById(id);
        post.setTitle(postDetails.getTitle());
        post.setContent(postDetails.getContent());
        return postRepository.save(post);
    }

    public void deleteById(Long id) {
        Post post = findById(id);
        postRepository.deleteById(id);
    }
}