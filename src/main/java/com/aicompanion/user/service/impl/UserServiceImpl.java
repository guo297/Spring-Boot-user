package com.aicompanion.user.service.impl;

import com.aicompanion.common.BusinessException;
import com.aicompanion.common.ResultCode;
import com.aicompanion.user.dto.LoginDTO;
import com.aicompanion.user.dto.RegisterDTO;
import com.aicompanion.user.dto.UserDTO;
import com.aicompanion.user.entity.User;
import com.aicompanion.user.mapper.UserMapper;
import com.aicompanion.user.service.UserService;
import com.aicompanion.user.vo.LoginVO;
import com.aicompanion.user.vo.UserVO;
import com.aicompanion.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 用户注册
     * 1. 校验用户名唯一
     * 2. BCrypt 加密密码
     * 3. 插入数据库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        // 1. 检查用户名是否已存在
        long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, registerDTO.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "用户名已存在");
        }

        // 2. 构建用户实体
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setNickname(registerDTO.getUsername()); // 默认昵称等于用户名
        user.setRole("STUDENT");                     // 默认角色
        user.setStatus(1);                           // 默认正常状态

        // 3. 插入数据库
        userMapper.insert(user);
        log.info("用户注册成功: username={}", registerDTO.getUsername());
    }

    /**
     * 用户登录
     * 1. 查询用户
     * 2. 校验密码
     * 3. 检查状态
     * 4. 生成 JWT Token
     * 5. 返回 LoginVO
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, loginDTO.getUsername())
        );
        if (user == null) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "用户名或密码错误");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "用户名或密码错误");
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用，请联系管理员");
        }

        // 4. 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 5. 构建返回结果
        UserVO userVO = convertToUserVO(user);
        log.info("用户登录成功: username={}", loginDTO.getUsername());
        return new LoginVO(token, userVO);
    }

    /**
     * 根据 ID 获取用户信息
     */
    @Override
    public UserVO getUserInfo(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        return convertToUserVO(user);
    }

    /**
     * 更新用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserDTO userDTO) {
        // 验证用户存在
        User existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }

        // 更新字段
        User user = new User();
        user.setId(id);
        BeanUtils.copyProperties(userDTO, user);
        userMapper.updateById(user);
        log.info("用户信息更新成功: id={}", id);
    }

    /**
     * User 实体转 UserVO（屏蔽 password 字段）
     */
    private UserVO convertToUserVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }
}
