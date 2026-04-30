package com.eeg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eeg.dto.LoginDTO;
import com.eeg.dto.RegisterDTO;
import com.eeg.entity.User;
import com.eeg.exception.BusinessException;
import com.eeg.mapper.UserMapper;
import com.eeg.service.UserService;
import com.eeg.util.BeanCopyUtil;
import com.eeg.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public static void clearCurrentUser() {
        currentUser.remove();
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }

    @Override
    public UserVO register(RegisterDTO registerDTO) {
        // 验证密码和确认密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        User existUser = this.getOne(wrapper);
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, registerDTO.getEmail());
        existUser = this.getOne(wrapper);
        if (existUser != null) {
            throw new BusinessException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPassword(registerDTO.getPassword());
        user.setToken(UUID.randomUUID().toString());
        this.save(user);
        log.info("用户 {} 注册成功", user.getUsername());

        return BeanCopyUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public UserVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername())
               .eq(User::getPassword, loginDTO.getPassword());
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        user.setToken(UUID.randomUUID().toString());
        user.setUpdatedTime(LocalDateTime.now());
        this.updateById(user);

        currentUser.set(user);
        log.info("用户 {} 登录成功", user.getUsername());
        return BeanCopyUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public UserVO getUserInfo() {
        User user = currentUser.get();
        if (user == null) {
            throw new BusinessException("用户未登录");
        }
        return BeanCopyUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public void logout() {
        log.info("用户 {} 退出登录", currentUser.get().getUsername());
        currentUser.remove();
    }

    @Override
    public UserVO updateUserInfo(String email) {
        User user = currentUser.get();
        if (user == null) {
            throw new BusinessException("用户未登录");
        }

        user.setEmail(email);
        this.updateById(user);
        log.info("用户 {} 信息更新成功", user.getUsername());

        return BeanCopyUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public void changePassword(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }

        User user = currentUser.get();
        if (user == null) {
            throw new BusinessException("用户未登录");
        }

        user.setPassword(password);
        this.updateById(user);
        log.info("用户 {} 密码更新成功", user.getUsername());
    }
}




