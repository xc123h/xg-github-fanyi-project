package com.xg.common.core.constant;

/**
 * 全局公共常量
 */
public class Constants {

    /**
     * FastJSON2 反序列化自动类型白名单
     * 仅允许 Spring 框架类和本项目自身包下的类进行自动类型推断，防止反序列化攻击
     */
    public static final String[] JSON_WHITELIST_STR = { "org.springframework", "com.xg" };

}
