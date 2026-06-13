package com.aicompanion.user.controller;

import com.aicompanion.common.Result;
import com.aicompanion.user.dto.UserDTO;
import com.aicompanion.user.service.UserService;
import com.aicompanion.user.vo.UserVO;
import com.aicompanion.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 获取当前登录用户信息
     * 从 Authorization 请求头解析 JWT Token 获取用户 ID
     *
     * @param authorization Bearer {token}
     * @return 用户信息
     */
    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = extractUserIdFromHeader(authorization);
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     *
     * @param id      用户 ID
     * @param userDTO 更新数据
     * @return 成功响应
     */
    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id,
                                   @RequestBody UserDTO userDTO) {
        userService.updateUser(id, userDTO);
        return Result.success("更新成功", null);
    }

    /**
     * 从 Authorization Header 解析用户 ID
     */
    private Long extractUserIdFromHeader(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new com.aicompanion.common.BusinessException(
                    com.aicompanion.common.ResultCode.UNAUTHORIZED);
        }
        String token = authorization.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new com.aicompanion.common.BusinessException(
                    com.aicompanion.common.ResultCode.UNAUTHORIZED.getCode(), "Token 无效或已过期");
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
