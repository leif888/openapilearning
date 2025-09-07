package com.leif.security;

import com.leif.entity.User;
import com.leif.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;

    /**
     * 加载用户信息用于认证
     * 
     * @param username 用户名
     * @return UserDetails 包含用户认证信息的对象
     * @throws UsernameNotFoundException 如果找不到对应的用户
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("尝试加载用户: " + username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    System.out.println("用户未找到: " + username);
                    return new UsernameNotFoundException("User not found with username: " + username);
                });
        
        System.out.println("找到用户: " + user.getUsername());
        System.out.println("数据库中的密码: " + user.getPassword());
        
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword()) // 直接使用数据库中已加密的密码
                .authorities(authorities) // 添加用户角色
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
        
        return userDetails;
    }
    
}