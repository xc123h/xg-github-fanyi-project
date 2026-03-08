# GitHub Global — 数据库建表 SQL

> 数据库：`xg_github_global`  
> 字符集：`utf8mb4_unicode_ci`  
> MySQL 版本：8.0+  
> 主键策略：雪花算法（MyBatis-Plus `ASSIGN_ID`，非自增）  
> 逻辑删除字段：`is_deleted`（0=未删除，1=已删除）

---

## 一、创建数据库

```sql
CREATE DATABASE IF NOT EXISTS `xg_github_global`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `xg_github_global`;
```

---

## 二、用户表（auth-service）

```sql
CREATE TABLE IF NOT EXISTS `user`
(
    `id`                   bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `github_id`            bigint       NOT NULL COMMENT 'GitHub 用户 ID',
    `username`             varchar(100) NOT NULL COMMENT 'GitHub 用户名',
    `avatar_url`           varchar(500)          DEFAULT NULL COMMENT 'GitHub 头像 URL',
    `github_access_token`  varchar(500)          DEFAULT NULL COMMENT 'GitHub Access Token（加密存储）',
    `openrouter_api_key`   varchar(500)          DEFAULT NULL COMMENT 'OpenRouter API Key（加密存储）',
    `default_model`        varchar(100)          DEFAULT 'openai/gpt-4o-mini' COMMENT '默认 AI 模型 ID',
    `create_time`          datetime     NOT NULL COMMENT '创建时间',
    `update_time`          datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`           tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_github_id` (`github_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '用户表';
```

**字段说明：**

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | 雪花算法主键，MyBatisPlus 自动生成 |
| github_id | bigint | GitHub 用户唯一 ID，全局唯一索引 |
| username | varchar(100) | GitHub 用户名（登录名） |
| avatar_url | varchar(500) | GitHub 头像地址 |
| github_access_token | varchar(500) | GitHub OAuth Access Token，加密存储 |
| openrouter_api_key | varchar(500) | OpenRouter API Key，加密存储，允许为空（使用平台默认） |
| default_model | varchar(100) | 默认 AI 模型，缺省 `openai/gpt-4o-mini` |

---

## 三、已导入仓库表（github-translation-service）

```sql
CREATE TABLE IF NOT EXISTS `repository`
(
    `id`                bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `user_id`           bigint       NOT NULL COMMENT '所属用户 ID',
    `github_repo_id`    bigint       NOT NULL COMMENT 'GitHub 仓库 ID',
    `repo_name`         varchar(200) NOT NULL COMMENT '仓库名称（短名）',
    `repo_full_name`    varchar(300) NOT NULL COMMENT '仓库全名（owner/repo）',
    `repo_url`          varchar(500) NOT NULL COMMENT '仓库 GitHub 主页 URL',
    `description`       varchar(500)          DEFAULT NULL COMMENT '仓库描述',
    `source_language`   varchar(20)           DEFAULT 'zh-CN' COMMENT '基准语言代码',
    `target_languages`  json                  DEFAULT NULL COMMENT '目标语言列表，JSON 数组，如 ["en","ja"]',
    `ignore_paths`      json                  DEFAULT NULL COMMENT '忽略路径列表，JSON 数组，如 ["node_modules/"]',
    `ai_model`          varchar(100)          DEFAULT 'openai/gpt-4o-mini' COMMENT '翻译使用的 AI 模型 ID',
    `last_commit_sha`   varchar(100)          DEFAULT NULL COMMENT '最后处理的 Commit SHA，用于增量翻译对比',
    `last_translate_time` datetime            DEFAULT NULL COMMENT '最后一次翻译完成时间',
    `status`            tinyint      NOT NULL DEFAULT 0 COMMENT '状态（0=正常，1=禁用）',
    `create_time`       datetime     NOT NULL COMMENT '创建时间',
    `update_time`       datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`        tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_repo` (`user_id`, `github_repo_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '已导入仓库表';
```

**字段说明：**

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | 雪花算法主键 |
| user_id | bigint | 所属用户，关联 `user.id` |
| github_repo_id | bigint | GitHub 平台仓库 ID，同一用户不可重复导入 |
| repo_name | varchar(200) | 仓库短名，如 `my-project` |
| repo_full_name | varchar(300) | 仓库全名，如 `octocat/my-project` |
| repo_url | varchar(500) | 仓库主页 URL |
| description | varchar(500) | 仓库描述，从 GitHub API 获取 |
| source_language | varchar(20) | 基准语言代码，默认 `zh-CN` |
| target_languages | json | 目标语言列表，如 `["en","ja","ko"]` |
| ignore_paths | json | 忽略的文件/目录列表，如 `["node_modules/","CHANGELOG.md"]` |
| ai_model | varchar(100) | 使用的 AI 模型，默认 `openai/gpt-4o-mini` |
| last_commit_sha | varchar(100) | 增量翻译的对比基准 SHA |
| last_translate_time | datetime | 最后一次翻译完成时间 |
| status | tinyint | 0=正常，1=禁用 |

---

## 四、翻译任务表（github-translation-service）

```sql
CREATE TABLE IF NOT EXISTS `translation_task`
(
    `id`                bigint   NOT NULL COMMENT '主键 ID（雪花算法）',
    `user_id`           bigint   NOT NULL COMMENT '触发任务的用户 ID',
    `repo_id`           bigint   NOT NULL COMMENT '关联仓库 ID',
    `task_type`         tinyint  NOT NULL DEFAULT 0 COMMENT '任务类型（0=全量翻译，1=增量翻译）',
    `status`            tinyint  NOT NULL DEFAULT 0 COMMENT '任务状态（0=待执行，1=执行中，2=成功，3=失败）',
    `total_files`       int      NOT NULL DEFAULT 0 COMMENT '需翻译的文件总数（文件数 × 语言数）',
    `translated_files`  int      NOT NULL DEFAULT 0 COMMENT '已完成翻译的文件数',
    `target_languages`  json              DEFAULT NULL COMMENT '目标语言列表快照，JSON 数组',
    `error_message`     text              DEFAULT NULL COMMENT '失败时的错误信息',
    `started_at`        datetime          DEFAULT NULL COMMENT '任务开始执行时间',
    `finished_at`       datetime          DEFAULT NULL COMMENT '任务完成时间',
    `create_time`       datetime NOT NULL COMMENT '创建时间',
    `update_time`       datetime NOT NULL COMMENT '更新时间',
    `is_deleted`        tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_repo_id` (`repo_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '翻译任务表';
```

**字段说明：**

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | 雪花算法主键 |
| user_id | bigint | 触发任务的用户 |
| repo_id | bigint | 关联的仓库，对应 `repository.id` |
| task_type | tinyint | 0=全量翻译，1=增量翻译 |
| status | tinyint | 0=待执行，1=执行中，2=成功，3=失败 |
| total_files | int | 总文件数 = 待翻译文件数 × 目标语言数 |
| translated_files | int | 已完成数，用于计算进度百分比 |
| target_languages | json | 任务创建时的语言快照（防止配置修改影响历史） |
| error_message | text | 整体失败原因 |
| started_at | datetime | Kafka 消费者开始处理的时间 |
| finished_at | datetime | 全部文件处理完成的时间 |

---

## 五、翻译文件明细表（github-translation-service）

```sql
CREATE TABLE IF NOT EXISTS `translation_file`
(
    `id`              bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `task_id`         bigint       NOT NULL COMMENT '所属翻译任务 ID',
    `repo_id`         bigint       NOT NULL COMMENT '所属仓库 ID',
    `file_path`       varchar(500) NOT NULL COMMENT '源文件路径（相对仓库根目录，如 docs/guide.md）',
    `target_language` varchar(20)  NOT NULL COMMENT '目标语言代码，如 en、ja',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '文件翻译状态（0=待翻译，1=翻译中，2=成功，3=失败）',
    `error_message`   text                  DEFAULT NULL COMMENT '单文件翻译失败原因',
    `create_time`     datetime     NOT NULL COMMENT '创建时间',
    `update_time`     datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`      tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_repo_id` (`repo_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '翻译文件明细表';
```

**字段说明：**

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | 雪花算法主键 |
| task_id | bigint | 所属任务，关联 `translation_task.id` |
| repo_id | bigint | 所属仓库，冗余字段，方便查询 |
| file_path | varchar(500) | 源文件相对路径，如 `docs/guide.md` |
| target_language | varchar(20) | 目标语言代码，如 `en`、`ja` |
| status | tinyint | 0=待翻译，1=翻译中，2=成功，3=失败 |
| error_message | text | 单文件失败原因，如 AI 超时、API 错误等 |

---

## 六、表关系说明

```
user (1) ──────── (N) repository
user (1) ──────── (N) translation_task
repository (1) ── (N) translation_task
translation_task (1) ─ (N) translation_file
```

---

## 七、完整建表顺序（一键执行）

```sql
-- Step 1: 建库
CREATE DATABASE IF NOT EXISTS `xg_github_global`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `xg_github_global`;

-- Step 2: 用户表
CREATE TABLE IF NOT EXISTS `user`
(
    `id`                  bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `github_id`           bigint       NOT NULL COMMENT 'GitHub 用户 ID',
    `username`            varchar(100) NOT NULL COMMENT 'GitHub 用户名',
    `avatar_url`          varchar(500)          DEFAULT NULL COMMENT 'GitHub 头像 URL',
    `github_access_token` varchar(500)          DEFAULT NULL COMMENT 'GitHub Access Token（加密存储）',
    `openrouter_api_key`  varchar(500)          DEFAULT NULL COMMENT 'OpenRouter API Key（加密存储）',
    `default_model`       varchar(100)          DEFAULT 'openai/gpt-4o-mini' COMMENT '默认 AI 模型 ID',
    `create_time`         datetime     NOT NULL COMMENT '创建时间',
    `update_time`         datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`          tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_github_id` (`github_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '用户表';

-- Step 3: 已导入仓库表
CREATE TABLE IF NOT EXISTS `repository`
(
    `id`                   bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `user_id`              bigint       NOT NULL COMMENT '所属用户 ID',
    `github_repo_id`       bigint       NOT NULL COMMENT 'GitHub 仓库 ID',
    `repo_name`            varchar(200) NOT NULL COMMENT '仓库名称（短名）',
    `repo_full_name`       varchar(300) NOT NULL COMMENT '仓库全名（owner/repo）',
    `repo_url`             varchar(500) NOT NULL COMMENT '仓库 GitHub 主页 URL',
    `description`          varchar(500)          DEFAULT NULL COMMENT '仓库描述',
    `source_language`      varchar(20)           DEFAULT 'zh-CN' COMMENT '基准语言代码',
    `target_languages`     json                  DEFAULT NULL COMMENT '目标语言列表，JSON 数组',
    `ignore_paths`         json                  DEFAULT NULL COMMENT '忽略路径列表，JSON 数组',
    `ai_model`             varchar(100)          DEFAULT 'openai/gpt-4o-mini' COMMENT '翻译 AI 模型 ID',
    `last_commit_sha`      varchar(100)          DEFAULT NULL COMMENT '最后处理的 Commit SHA',
    `last_translate_time`  datetime              DEFAULT NULL COMMENT '最后翻译完成时间',
    `status`               tinyint      NOT NULL DEFAULT 0 COMMENT '状态（0=正常，1=禁用）',
    `create_time`          datetime     NOT NULL COMMENT '创建时间',
    `update_time`          datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`           tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_repo` (`user_id`, `github_repo_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '已导入仓库表';

-- Step 4: 翻译任务表
CREATE TABLE IF NOT EXISTS `translation_task`
(
    `id`               bigint   NOT NULL COMMENT '主键 ID（雪花算法）',
    `user_id`          bigint   NOT NULL COMMENT '触发任务的用户 ID',
    `repo_id`          bigint   NOT NULL COMMENT '关联仓库 ID',
    `task_type`        tinyint  NOT NULL DEFAULT 0 COMMENT '任务类型（0=全量，1=增量）',
    `status`           tinyint  NOT NULL DEFAULT 0 COMMENT '任务状态（0=待执行，1=执行中，2=成功，3=失败）',
    `total_files`      int      NOT NULL DEFAULT 0 COMMENT '需翻译文件总数（文件数×语言数）',
    `translated_files` int      NOT NULL DEFAULT 0 COMMENT '已完成翻译文件数',
    `target_languages` json              DEFAULT NULL COMMENT '目标语言列表快照，JSON 数组',
    `error_message`    text              DEFAULT NULL COMMENT '失败错误信息',
    `started_at`       datetime          DEFAULT NULL COMMENT '任务开始时间',
    `finished_at`      datetime          DEFAULT NULL COMMENT '任务完成时间',
    `create_time`      datetime NOT NULL COMMENT '创建时间',
    `update_time`      datetime NOT NULL COMMENT '更新时间',
    `is_deleted`       tinyint  NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_repo_id` (`repo_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '翻译任务表';

-- Step 5: 翻译文件明细表
CREATE TABLE IF NOT EXISTS `translation_file`
(
    `id`              bigint       NOT NULL COMMENT '主键 ID（雪花算法）',
    `task_id`         bigint       NOT NULL COMMENT '所属翻译任务 ID',
    `repo_id`         bigint       NOT NULL COMMENT '所属仓库 ID',
    `file_path`       varchar(500) NOT NULL COMMENT '源文件路径（相对仓库根目录）',
    `target_language` varchar(20)  NOT NULL COMMENT '目标语言代码',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '文件翻译状态（0=待翻译，1=翻译中，2=成功，3=失败）',
    `error_message`   text                  DEFAULT NULL COMMENT '单文件翻译失败原因',
    `create_time`     datetime     NOT NULL COMMENT '创建时间',
    `update_time`     datetime     NOT NULL COMMENT '更新时间',
    `is_deleted`      tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除（0=未删除，1=已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_repo_id` (`repo_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '翻译文件明细表';
```

---

*文档版本 v1.0.0 — 2026-03-08*
