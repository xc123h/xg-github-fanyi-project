package com.xg.translation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xg.common.entity.model.entity.Repository;
import com.xg.common.core.page.PageResult;
import com.xg.translation.model.param.ImportRepoParam;
import com.xg.translation.model.param.UpdateRepoConfigParam;
import com.xg.translation.model.vo.FileTreeNodeVO;
import com.xg.translation.model.vo.RepositoryVO;

import java.util.List;

public interface RepositoryService extends IService<Repository> {

    RepositoryVO importRepo(Long userId, ImportRepoParam param);

    PageResult<RepositoryVO> listRepos(Long userId, int current, int pageSize);

    RepositoryVO getRepoVO(Long userId, Long repoId);

    void updateConfig(Long userId, Long repoId, UpdateRepoConfigParam param);

    List<FileTreeNodeVO> getFileTree(Long userId, Long repoId);

    void deleteRepo(Long userId, Long repoId);
}
