package com.eeg.dto;

import lombok.Data;

/**
 * 用户注册请求 DTO
 */
@Data
public class RegisterDTO {
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 确认密码
     */
    private String confirmPassword;
}
