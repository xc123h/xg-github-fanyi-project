package com.xg.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xg.auth.mapper.UserMapper;
import com.xg.auth.model.param.UpdateSettingsParam;
import com.xg.auth.model.vo.UserVO;
import com.xg.auth.service.UserService;
import com.xg.common.core.exception.BusinessException;
import com.xg.common.core.common.ErrorCode;
import com.xg.common.entity.model.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getOrCreateByGithubUser(Long githubId, String username, String avatarUrl, String accessToken) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getGithubId, githubId));

        if (user == null) {
            user = new User();
            user.setGithubId(githubId);
            user.setUsername(username);
            user.setAvatarUrl(avatarUrl);
            user.setGithubAccessToken(accessToken);
            user.setDefaultModel("openai/gpt-4o-mini");
            this.save(user);
        } else {
            // 只更新需要变动的字段，避免 updateById 把 create_time 等字段也覆盖
            this.update(new LambdaUpdateWrapper<User>()
                    .eq(User::getId, user.getId())
                    .set(User::getGithubAccessToken, accessToken)
                    .set(User::getAvatarUrl, avatarUrl)
                    .set(User::getUsername, username));
            // 同步到内存对象，供后续 Sa-Token 登录使用
            user.setGithubAccessToken(accessToken);
            user.setAvatarUrl(avatarUrl);
            user.setUsername(username);
        }
        return user;
    }

    @Override
    public UserVO getUserVO(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }
        return UserVO.of(user);
    }

    @Override
    public void updateSettings(Long userId, UpdateSettingsParam param) {
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId);

        if (StringUtils.hasText(param.getOpenrouterApiKey())) {
            wrapper.set(User::getOpenrouterApiKey, param.getOpenrouterApiKey());
        }
        if (StringUtils.hasText(param.getDefaultModel())) {
            wrapper.set(User::getDefaultModel, param.getDefaultModel());
        }

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新失败");
        }
    }
}
