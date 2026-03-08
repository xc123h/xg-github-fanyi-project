package com.xg.translation.controller;

import com.xg.common.core.common.BaseResponse;
import com.xg.common.core.common.ResultUtils;
import com.xg.common.core.page.PageResult;
import com.xg.translation.model.param.ImportRepoParam;
import com.xg.translation.model.param.UpdateRepoConfigParam;
import com.xg.translation.model.vo.FileTreeNodeVO;
import com.xg.translation.model.vo.RepositoryVO;
import com.xg.translation.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/repo")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;

    /**
     * 2.1 导入仓库
     */
    @PostMapping("/import")
    public BaseResponse<RepositoryVO> importRepo(@RequestHeader("X-User-Id") Long userId,
                                                  @RequestBody ImportRepoParam param) {
        RepositoryVO vo = repositoryService.importRepo(userId, param);
        return ResultUtils.success(vo);
    }

    /**
     * 2.2 仓库列表
     */
    @GetMapping("/list")
    public BaseResponse<PageResult<RepositoryVO>> listRepos(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<RepositoryVO> result = repositoryService.listRepos(userId, current, pageSize);
        return ResultUtils.success(result);
    }

    /**
     * 2.3 仓库详情
     */
    @GetMapping("/{id}")
    public BaseResponse<RepositoryVO> getRepo(@RequestHeader("X-User-Id") Long userId,
                                               @PathVariable Long id) {
        RepositoryVO vo = repositoryService.getRepoVO(userId, id);
        return ResultUtils.success(vo);
    }

    /**
     * 2.4 更新仓库翻译配置
     */
    @PutMapping("/{id}/config")
    public BaseResponse<Boolean> updateConfig(@RequestHeader("X-User-Id") Long userId,
                                               @PathVariable Long id,
                                               @RequestBody UpdateRepoConfigParam param) {
        repositoryService.updateConfig(userId, id, param);
        return ResultUtils.success(true);
    }

    /**
     * 2.5 获取仓库文件树
     */
    @GetMapping("/{id}/file-tree")
    public BaseResponse<List<FileTreeNodeVO>> getFileTree(@RequestHeader("X-User-Id") Long userId,
                                                           @PathVariable Long id) {
        List<FileTreeNodeVO> tree = repositoryService.getFileTree(userId, id);
        return ResultUtils.success(tree);
    }

    /**
     * 2.6 删除仓库
     */
    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> deleteRepo(@RequestHeader("X-User-Id") Long userId,
                                             @PathVariable Long id) {
        repositoryService.deleteRepo(userId, id);
        return ResultUtils.success(true);
    }
}
