package com.eeg.vo;

import lombok.Data;

/**
 * 用户视图对象 VO（返回给前端）
 */
@Data
public class UserVO {
    /**
     * 用户 ID
     */
    private Integer id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * Token（登录后可见）
     */
    private String token;
}
