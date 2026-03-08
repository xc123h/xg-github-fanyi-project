package com.xg.translation.client;

import com.xg.common.core.exception.BusinessException;
import com.xg.common.core.common.ErrorCode;
import com.xg.translation.model.vo.FileTreeNodeVO;
import com.xg.translation.properties.GithubApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubApiClient {

    private final RestTemplate restTemplate;
    private final GithubApiProperties properties;

    // ==================== 仓库信息 ====================

    @SuppressWarnings("unchecked")
    public Map<String, Object> getRepoInfo(String owner, String repo, String token) {
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo;
        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.GET, buildRequest(token), Map.class);
        if (resp.getBody() == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "仓库不存在或无访问权限");
        }
        return resp.getBody();
    }

    // ==================== 文件树 ====================

    @SuppressWarnings("unchecked")
    public List<FileTreeNodeVO> getFileTree(String owner, String repo, String token) {
        // 先获取默认分支的 HEAD SHA
        Map<String, Object> repoInfo = getRepoInfo(owner, repo, token);
        String defaultBranch = (String) repoInfo.getOrDefault("default_branch", "main");

        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo
                + "/git/trees/" + defaultBranch + "?recursive=1";

        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.GET, buildRequest(token), Map.class);

        List<FileTreeNodeVO> result = new ArrayList<>();
        if (resp.getBody() != null) {
            List<Map<String, Object>> tree = (List<Map<String, Object>>) resp.getBody().get("tree");
            if (tree != null) {
                for (Map<String, Object> node : tree) {
                    String path = (String) node.get("path");
                    String type = (String) node.get("type"); // blob=file, tree=dir
                    Object sizeObj = node.get("size");
                    long size = sizeObj != null ? Long.parseLong(sizeObj.toString()) : 0L;

                    // 只返回 .md 文件和目录
                    if ("tree".equals(type) || (path != null && path.endsWith(".md"))) {
                        String nodeType = "blob".equals(type) ? "file" : "dir";
                        result.add(new FileTreeNodeVO(path, nodeType, size));
                    }
                }
            }
        }
        return result;
    }

    // ==================== 文件内容 ====================

    @SuppressWarnings("unchecked")
    public String getFileContent(String owner, String repo, String filePath, String token) {
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo
                + "/contents/" + filePath;
        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.GET, buildRequest(token), Map.class);

        if (resp.getBody() == null || resp.getBody().get("content") == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "文件不存在: " + filePath);
        }
        // GitHub 返回 Base64 内容，移除换行后解码
        String encoded = ((String) resp.getBody().get("content")).replaceAll("\\n", "");
        return new String(Base64.getDecoder().decode(encoded));
    }

    // ==================== 提交文件 ====================

    @SuppressWarnings("unchecked")
    public void createOrUpdateFile(String owner, String repo, String filePath,
                                   String content, String commitMessage, String token) {
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo
                + "/contents/" + filePath;

        // 查询文件是否已存在（获取 sha）
        String existingSha = null;
        try {
            ResponseEntity<Map> existing = restTemplate.exchange(
                    url, HttpMethod.GET, buildRequest(token), Map.class);
            if (existing.getBody() != null) {
                existingSha = (String) existing.getBody().get("sha");
            }
        } catch (Exception ignored) {
            // 文件不存在，正常情况
        }

        Map<String, Object> body = new HashMap<>();
        body.put("message", commitMessage);
        body.put("content", Base64.getEncoder().encodeToString(content.getBytes()));

        Map<String, String> committer = new HashMap<>();
        committer.put("name", properties.getCommitterName());
        committer.put("email", properties.getCommitterEmail());
        body.put("committer", committer);

        if (existingSha != null) {
            body.put("sha", existingSha);
        }

        HttpHeaders headers = buildHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        restTemplate.exchange(url, HttpMethod.PUT,
                new HttpEntity<>(body, headers), Map.class);
    }

    // ==================== Commit 比较（增量翻译用）====================

    @SuppressWarnings("unchecked")
    public List<String> getChangedFiles(String owner, String repo,
                                        String baseSha, String headSha, String token) {
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo
                + "/compare/" + baseSha + "..." + headSha;

        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.GET, buildRequest(token), Map.class);

        List<String> changedMdFiles = new ArrayList<>();
        if (resp.getBody() != null) {
            List<Map<String, Object>> files = (List<Map<String, Object>>) resp.getBody().get("files");
            if (files != null) {
                for (Map<String, Object> file : files) {
                    String filename = (String) file.get("filename");
                    if (filename != null && filename.endsWith(".md")) {
                        changedMdFiles.add(filename);
                    }
                }
            }
        }
        return changedMdFiles;
    }

    @SuppressWarnings("unchecked")
    public String getLatestCommitSha(String owner, String repo, String branch, String token) {
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo
                + "/commits/" + branch;
        ResponseEntity<Map> resp = restTemplate.exchange(
                url, HttpMethod.GET, buildRequest(token), Map.class);
        if (resp.getBody() == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取最新 Commit 失败");
        }
        return (String) resp.getBody().get("sha");
    }

    // ==================== 工具方法 ====================

    private HttpEntity<Void> buildRequest(String token) {
        return new HttpEntity<>(buildHeaders(token));
    }

    private HttpHeaders buildHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Accept", "application/vnd.github+json");
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        return headers;
    }
}
