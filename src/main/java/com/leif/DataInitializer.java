package com.leif;

import com.leif.entity.Comment;
import com.leif.entity.Post;
import com.leif.entity.User;
import com.leif.repository.CommentRepository;
import com.leif.repository.PostRepository;
import com.leif.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository, 
                          PostRepository postRepository,
                          CommentRepository commentRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // 检查是否已经初始化过数据
        if (userRepository.count() > 0) {
            System.out.println("数据已存在，跳过初始化！");
            return;
        }
        
        System.out.println("开始初始化数据...");
        
        // 创建测试用户 (确保用户名长度符合3-50的要求)
        User user1 = new User("Jack", "zhangsanfeng@example.com");
//        String encodedPassword1 = passwordEncoder.encode("password123");
//        System.out.println("用户1加密后的密码: " + encodedPassword1);
//        user1.setPassword(encodedPassword1); // 设置加密密码
        user1.setPassword("password123");

        User user2 = new User("Mark", "lisihai@example.com");
//        String encodedPassword2 = passwordEncoder.encode("password123");
//        System.out.println("用户2加密后的密码: " + encodedPassword2);
//        user2.setPassword(encodedPassword2); // 设置加密密码
        user2.setPassword("password123");

        userRepository.save(user1);
        userRepository.save(user2);
        
        // 创建测试文章
        Post post1 = new Post("Spring Boot入门", "Spring Boot是一个开源的Java框架...");
        post1.setUser(user1);
        user1.addPost(post1);
        
        Post post2 = new Post("RESTful API设计", "RESTful API是一种设计风格...");
        post2.setUser(user1);
        user1.addPost(post2);
        
        Post post3 = new Post("Java Stream API", "Stream API是Java 8的重要特性...");
        post3.setUser(user2);
        user2.addPost(post3);
        
        postRepository.save(post1);
        postRepository.save(post2);
        postRepository.save(post3);
        
        // 创建测试评论
        Comment comment1 = new Comment("很好的文章，学到了很多！");
        comment1.setPost(post1);
        comment1.setUser(user2);
        post1.addComment(comment1);
        
        Comment comment2 = new Comment("感谢分享，期待更多内容");
        comment2.setPost(post1);
        comment2.setUser(user2);
        post1.addComment(comment2);
        
        Comment comment3 = new Comment("写的很详细，赞一个");
        comment3.setPost(post2);
        comment3.setUser(user2);
        post2.addComment(comment3);
        
        commentRepository.save(comment1);
        commentRepository.save(comment2);
        commentRepository.save(comment3);
        
        System.out.println("数据初始化完成！");
    }
}