package com.taichu.yingjiguanli.modules.auth.service;

import com.taichu.yingjiguanli.modules.auth.dto.ChangePasswordDTO;
import com.taichu.yingjiguanli.modules.auth.dto.LoginDTO;
import com.taichu.yingjiguanli.modules.auth.dto.UpdateProfileDTO;
import com.taichu.yingjiguanli.modules.auth.vo.LoginVO;
import com.taichu.yingjiguanli.modules.auth.vo.MenuVO;
import com.taichu.yingjiguanli.modules.auth.vo.RouteVO;
import com.taichu.yingjiguanli.modules.auth.vo.UserInfoVO;

import java.util.List;

/**
 * 认证服务接口
 *
 * @author CX
 * @since 2026-01-13
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param dto 登录信息
     * @return Token 信息
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    UserInfoVO getCurrentUserInfo();

    /**
     * 更新当前用户个人资料
     *
     * @param dto 个人资料
     * @return 更新后的用户信息
     */
    UserInfoVO updateCurrentUserProfile(UpdateProfileDTO dto);

    /**
     * 修改当前用户密码
     *
     * @param dto 旧密码与新密码
     */
    void changeCurrentPassword(ChangePasswordDTO dto);

    /**
     * 获取当前用户菜单
     *
     * @return 菜单树
     */
    List<MenuVO> getCurrentUserMenus();

    /**
     * 获取当前用户路由 (Vben Admin 格式)
     *
     * @return 路由树
     */
    List<RouteVO> getCurrentUserRoutes();

    /**
     * 获取当前用户权限列表
     *
     * @return 权限标识列表
     */
    List<String> getCurrentUserPermissions();
}
