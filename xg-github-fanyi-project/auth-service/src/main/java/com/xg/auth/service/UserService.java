package com.xg.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xg.common.entity.model.entity.User;
import com.xg.auth.model.param.UpdateSettingsParam;
import com.xg.auth.model.vo.UserVO;

public interface UserService extends IService<User> {

    /**
     * 根据 GitHub 用户 ID 查询用户，不存在则创建
     */
    User getOrCreateByGithubUser(Long githubId, String username, String avatarUrl, String accessToken);

    /**
     * 获取用户信息（脱敏）
     */
    UserVO getUserVO(Long userId);

    /**
     * 更新用户配置
     */
    void updateSettings(Long userId, UpdateSettingsParam param);
}
