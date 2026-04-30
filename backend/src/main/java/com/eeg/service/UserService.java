package com.eeg.service;

import com.eeg.dto.LoginDTO;
import com.eeg.dto.RegisterDTO;
import com.eeg.entity.User;
import com.eeg.vo.UserVO;
import com.baomidou.mybatisplus.extension.service.IService;


public interface UserService extends IService<User> {

    UserVO register(RegisterDTO registerDTO);

    UserVO login(LoginDTO loginDTO);

    UserVO getUserInfo();

    void logout();

    UserVO updateUserInfo(String email);

    void changePassword(String password, String confirmPassword);
}
