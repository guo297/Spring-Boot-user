package com.aicompanion.user.service;

import com.aicompanion.user.dto.LoginDTO;
import com.aicompanion.user.dto.RegisterDTO;
import com.aicompanion.user.dto.UserDTO;
import com.aicompanion.user.vo.LoginVO;
import com.aicompanion.user.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     */
    void register(RegisterDTO registerDTO);

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录视图（token + 用户信息）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 根据 ID 获取用户信息
     *
     * @param id 用户 ID
     * @return 用户视图
     */
    UserVO getUserInfo(Long id);

    /**
     * 更新用户信息
     *
     * @param id      用户 ID
     * @param userDTO 更新数据
     */
    void updateUser(Long id, UserDTO userDTO);
}
