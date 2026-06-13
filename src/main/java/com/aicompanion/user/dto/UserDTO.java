package com.aicompanion.user.dto;

import lombok.Data;

/**
 * 更新用户信息 DTO
 */
@Data
public class UserDTO {

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 URL */
    private String avatar;
}
