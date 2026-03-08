package com.xg.auth.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xg.auth.config.GithubOAuthProperties;
import com.xg.auth.model.param.UpdateSettingsParam;
import com.xg.auth.model.vo.UserVO;
import com.xg.auth.service.UserService;
import com.xg.common.core.common.BaseResponse;
import com.xg.common.core.common.ErrorCode;
import com.xg.common.core.common.ResultUtils;
import com.xg.common.core.exception.BusinessException;
import com.xg.common.entity.model.entity.User;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final GithubOAuthProperties githubOAuthProperties;

    /**
     * 1.1 发起 GitHub OAuth 登录
     * 返回 GitHub 授权页 URL，前端重定向即可
     * 白名单接口
     */
    @GetMapping("/github/login")
    public BaseResponse<Map<String, String>> githubLogin() {
        // GitHub App 使用细粒度权限，不需要 scope 参数（scope 是 OAuth App 的概念）
        // state 使用随机 UUID，防止 CSRF 攻击
        String url = "https://github.com/login/oauth/authorize" +
                "?client_id=" + githubOAuthProperties.getClientId() +
                "&redirect_uri=" + githubOAuthProperties.getRedirectUri() +
                "&state=" + UUID.randomUUID().toString().replace("-", "");

        Map<String, String> data = new HashMap<>();
        data.put("redirectUrl", url);
        return ResultUtils.success(data);
    }

    /**
     * 1.2 GitHub OAuth 回调
     * 用 code 换 access_token → 获取用户信息 → 登录/注册 → 302 重定向到前端
     * 白名单接口
     */
    @GetMapping("/github/callback")
    public void githubCallback(@RequestParam String code,
                               @RequestParam(required = false) String state,
                               HttpServletResponse response) throws Exception {
        log.info("[Auth] GitHub 回调 code={} state={}", code, state);

        // Step1: 用 code 换 access_token
        String accessToken = exchangeCodeForToken(code);

        // Step2: 用 access_token 获取 GitHub 用户信息
        JSONObject githubUser = getGithubUserInfo(accessToken);

        Long githubId = githubUser.getLong("id");
        String username = githubUser.getStr("login");
        String avatarUrl = githubUser.getStr("avatar_url");

        // Step3: 查询或创建本地用户
        User user = userService.getOrCreateByGithubUser(githubId, username, avatarUrl, accessToken);

        // Step4: Sa-Token 登录，写入 Redis
        StpUtil.login(user.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        // Step5: 302 重定向到前端，附带 token
        String frontendUrl = githubOAuthProperties.getFrontendCallback()
                + "?token=" + tokenInfo.getTokenValue();
        response.sendRedirect(frontendUrl);

        log.info("[Auth] GitHub 登录成功 userId={} username={}", user.getId(), username);
    }

    /**
     * 1.3 获取当前用户信息
     * 需要 satoken 请求头
     */
    @GetMapping("/me")
    public BaseResponse<UserVO> me(@RequestHeader("X-User-Id") Long userId) {
        UserVO vo = userService.getUserVO(userId);
        return ResultUtils.success(vo);
    }

    /**
     * 1.4 更新用户配置
     * 需要 satoken 请求头
     */
    @PutMapping("/settings")
    public BaseResponse<Boolean> updateSettings(@RequestHeader("X-User-Id") Long userId,
                                                @RequestBody UpdateSettingsParam param) {
        userService.updateSettings(userId, param);
        return ResultUtils.success(true);
    }

    /**
     * 1.5 退出登录
     * 需要 satoken 请求头
     */
    @PostMapping("/logout")
    public BaseResponse<String> logout() {
        StpUtil.logout();
        return ResultUtils.success("退出成功");
    }

    // ==================== 私有方法：调用 GitHub API（Hutool HTTP）====================

    /**
     * 用 code 换取 GitHub Access Token
     * Hutool HttpRequest 底层使用 Java HttpURLConnection，自动读取 JVM 代理设置：
     * -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7890
     */
    private String exchangeCodeForToken(String code) {
        String url = "https://github.com/login/oauth/access_token" +
                "?client_id=" + githubOAuthProperties.getClientId() +
                "&client_secret=" + githubOAuthProperties.getClientSecret() +
                "&code=" + code +
                "&redirect_uri=" + githubOAuthProperties.getRedirectUri();

        try (HttpResponse resp = HttpRequest.post(url)
                .header("Accept", "application/json")
                .timeout(15_000)
                .execute()) {

            if (!resp.isOk()) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                        "GitHub 换取 Token 请求失败，状态码：" + resp.getStatus());
            }

            JSONObject body = JSONUtil.parseObj(resp.body());
            String accessToken = body.getStr("access_token");
            if (accessToken == null || accessToken.isBlank()) {
                String error = body.getStr("error_description", body.getStr("error", "未知错误"));
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "GitHub 授权失败：" + error);
            }
            return accessToken;
        }
    }

    /**
     * 用 Access Token 获取 GitHub 用户信息
     */
    private JSONObject getGithubUserInfo(String accessToken) {
        try (HttpResponse resp = HttpRequest.get("https://api.github.com/user")
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .timeout(15_000)
                .execute()) {

            if (!resp.isOk()) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                        "获取 GitHub 用户信息失败，状态码：" + resp.getStatus());
            }

            return JSONUtil.parseObj(resp.body());
        }
    }
}
