package com.xg.translation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xg.common.entity.model.entity.TranslationTask;
import com.xg.common.core.page.PageResult;
import com.xg.translation.model.param.StartTaskParam;
import com.xg.translation.model.vo.TaskVO;

public interface TranslationTaskService extends IService<TranslationTask> {

    Long startTask(Long userId, StartTaskParam param);

    TaskVO getTaskVO(Long userId, Long taskId);

    PageResult<TaskVO> listTasks(Long userId, Long repoId, int current, int pageSize);
}
