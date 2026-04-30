package com.eeg.dto;

import lombok.Data;

/**
 * 用户登录请求 DTO
 */
@Data
public class LoginDTO {
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
}
