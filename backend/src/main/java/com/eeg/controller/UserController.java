package com.eeg.controller;

import com.eeg.common.Result;
import com.eeg.dto.LoginDTO;
import com.eeg.dto.RegisterDTO;
import com.eeg.dto.UserUpdateDTO;
import com.eeg.dto.PasswordChangeDTO;
import com.eeg.service.UserService;
import com.eeg.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody RegisterDTO registerDTO) {
        UserVO userVO = userService.register(registerDTO);
        return Result.success("注册成功", userVO);
    }

    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody LoginDTO loginDTO) {
        UserVO userVO = userService.login(loginDTO);
        return Result.success("登录成功", userVO);
    }

    @GetMapping("/info")
    public Result<UserVO> getUserInfo() {
        UserVO userVO = userService.getUserInfo();
        return Result.success(userVO);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        userService.logout();
        return Result.success("退出登录成功");
    }

    @PutMapping("/info")
    public Result<UserVO> updateUserInfo(@RequestBody UserUpdateDTO userUpdateDTO) {
        UserVO userVO = userService.updateUserInfo(userUpdateDTO.getEmail());
        return Result.success("更新成功", userVO);
    }

    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody PasswordChangeDTO passwordChangeDTO) {
        userService.changePassword(passwordChangeDTO.getPassword(), passwordChangeDTO.getConfirmPassword());
        return Result.success("密码修改成功");
    }
}
