package com.xg.translation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xg.common.entity.model.entity.TranslationFile;
import com.xg.translation.mapper.TranslationFileMapper;
import com.xg.translation.service.TranslationFileService;
import org.springframework.stereotype.Service;

@Service
public class TranslationFileServiceImpl extends ServiceImpl<TranslationFileMapper, TranslationFile>
        implements TranslationFileService {

}
