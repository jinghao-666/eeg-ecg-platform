package com.eeg.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eeg.entity.User;
import com.eeg.mapper.UserMapper;
import com.eeg.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取 token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // 根据 token 查找用户
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getToken, token);
            User user = userMapper.selectOne(wrapper);
            if (user != null) {
                // 将用户信息存储到 ThreadLocal 中
                UserServiceImpl.setCurrentUser(user);
                log.debug("Token 校验成功，用户：{}", user.getUsername());
            } else {
                log.debug("Token 校验失败，无效的 token：{}", token);
            }
        } else {
            log.debug("请求头中没有 token 或 token 格式不正确");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后清除 ThreadLocal 中的用户信息
        UserServiceImpl.clearCurrentUser();
    }
}
