package com.xg.translation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xg.common.entity.model.entity.User;
import com.xg.translation.mapper.UserMapper;
import com.xg.translation.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {

}
