# 安徽邮电职业技术学院人工智能工作室网站 · 后端

本仓库为工作室官网和管理后台提供接口。官网通过 `GET /front/studio` 读取公开展示内容。管理后台可维护网站基础设置、企业项目、团队成员、竞赛、教研成果及平台设施，并管理展示图片、排序与显示状态。

配套前端见 [studio-web](https://github.com/ahptcaistudio/studio-web)。

## 本地开发

准备 JDK 17 或 21、Maven、MySQL 和 Redis。GitHub Actions 使用 JDK 17，Docker 部署使用 Java 21。

1. 创建字符集为 `utf8mb4` 的空数据库，依次执行 [后台基础脚本](sql/ry_20260417.sql)、[Quartz 脚本](sql/quartz.sql) 和 [工作室脚本](sql/studio.sql)。已有环境请先查看[数据库初始化说明](#数据库初始化说明)。
2. 将仓库根目录的 [.env.example](.env.example) 复制为 `.env`，填写 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`TOKEN_SECRET` 等配置。配置使用 Java Properties 的 `KEY=VALUE` 格式，值直接填写，Windows 路径使用正斜杠。`RUOYI_PROFILE` 默认是 `./data`。如需读取已有图片，将它指向包含 `upload/` 的目录。后端从仓库根目录读取本地 `.env`，该文件已被 Git 忽略且位于 JAR 外。
3. 在仓库根目录构建并启动：

```bash
mvn --batch-mode clean package
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

后端默认监听 `11236` 端口。启动前端后，可在官网查看展示内容，或登录管理后台维护内容。

## 构建产物与部署

Maven 生成包含运行依赖的 Spring Boot 可执行包 `ruoyi-admin/target/ruoyi-admin.jar`。推送代码后，GitHub Actions 会自动构建。在该次运行的 **Artifacts** 区域下载 `backend-jar`，解压 `backend-jar.zip` 可得到 `ruoyi-admin.jar`。

`deploy/` 提供前后端合一的 Docker Compose 部署配置：

1. 将后端 `ruoyi-admin.jar` 放入 `deploy/`，将前端构建产物 `dist/`（或 `frontend-dist.zip` 解压后的文件）放入 `deploy/web/`，确保 `index.html` 位于 `deploy/web/` 下。
2. 将 [deploy/.env.example](deploy/.env.example) 复制为 `deploy/.env`，配置容器可访问的 MySQL、Redis 地址和令牌密钥（`BACKEND_URL` 默认通过 Compose 内部网络指向 `http://backend:11236`）。变量见 [Compose 配置](deploy/docker-compose.yml)。
3. 进入 `deploy/` 并执行 `docker compose up -d` 即可一键启动前后端服务。Nginx 默认监听 `80` 端口并将 `/prod-api/` 转发给后端（`11236` 端口），后端日志保存在 `deploy/backend-logs/`。

## 数据库初始化说明

首次安装在空库执行上述三份脚本。脚本使用当前选中的数据库，例如先执行 `CREATE DATABASE ai_studio CHARACTER SET utf8mb4;`，再选择 `ai_studio` 导入。后台基础脚本和 Quartz 脚本包含删表操作，仅用于新库。

后台默认部门和岗位使用学校、人工智能工作室及团队分组名称，不预填负责人和联系方式。管理员登录名仍为 `admin`，昵称为「工作室管理员」；演示账号改为 `studio_demo`，默认停用。原有初始密码不变。已移除若依官网菜单，不预置公告内容，管理员可在后台按需发布。

若已有若依和 Quartz 表且尚未安装工作室模块，可单独执行 `sql/studio.sql`。该脚本会重建五张工作室表和固定编号的菜单，重新赋予管理员工作室权限。重复执行会清空已有工作室内容，其他角色需要重新授权。磁盘图片会保留。执行前先确认目标库并备份，DDL 失败时只能分步恢复。数据库账号需要建表、删表和读写菜单数据的权限。

三份脚本执行后共 36 张表。工作室模块初始化一条基础设置；企业合作资讯、团队、竞赛和教研成果从后台录入。初始化后重启后端并重新登录后台以加载菜单。

### 已有数据库升级

已有工作室库只需执行 `sql/upgrade_studio_partnerships.sql`。脚本兼容旧单条项目、已转列表但尚未改名、以及已经改名的版本；保留合作记录，统一为 `studio_partnership`，并永久删除已退役的 `studio_platform` 及其菜单权限。执行前先备份并选中目标库，使用支持 `DELIMITER` 的 MySQL 客户端完整运行，账号需有创建及执行存储过程和相应的表权限。

新库直接初始化，不执行升级脚本。已有库不要用 `studio.sql` 重建数据。

## 工作室内容维护

- **基础设置**维护学校和工作室名称、首屏文案及图片。网站图标由前端源码中的 PNG 和 ICO 提供。
- **企业合作**维护资讯标题、发布日期、合作单位、分类、正文及配图，支持排序和隐藏。前台列出摘要，点击标题查看正文。
- 官网右侧标语为「以赛促学 · 以研促教 · 真问题驱动 · 真代码交付」。

### 数据表与权限

| 表 | 内容 | 管理方式 |
|---|---|---|
| `studio_site` | 学校、工作室、首屏及历史图标引用 | 固定 `id=1`，直接编辑 |
| `studio_partnership` | 企业合作资讯、发布日期、正文及配图 | 多条记录，支持排序和隐藏 |
| `studio_member` | 教师、学生、角色、研究方向、个人照片 | 多条记录，支持排序和隐藏 |
| `studio_competition` | 赛事、时间、级别、结果、图片 | 多条记录，支持排序和隐藏 |
| `studio_research` | 成果标题、分类、介绍 | 多条记录，支持排序和隐藏 |

固定配置不能新增或删除，数据库通过主键及 CHECK 约束限制为一条；业务表约束状态、排序和团队分组，多条内容使用 `(status, sort_num, id)` 索引。

教师、学生、竞赛和教研成果数量由显示中的记录自动计算。

企业合作沿用内部 `project` 标识，后台接口为 `/system/studio/project`，公开接口 `/front/studio` 通过 `projects` 返回资讯列表。表名改为 `studio_partnership`，接口、路由和权限标识不变。

基础设置使用 `studio:site:*`，支持查询和修改。企业合作、团队、竞赛、教研成果分别使用 `studio:project:*`、`studio:team:*`、`studio:competition:*`、`studio:award:*`，支持列表、查询、新增、修改和删除。

### 图片与草稿

替换或删除图片、取消未保存上传时，后端会检查各业务图片字段和用户头像中的引用，仅即时删除没有引用的图片。隐藏内容中的引用也会保留图片。普通内容图片支持 PNG、JPG 和 JPEG。

后台草稿按用户、标签页和模块隔离。保存失败时保留草稿，取消或离开页面时清理未保存的上传文件。

## 验证

前端执行 `npm run build:prod`，后端执行 `mvn -pl ruoyi-admin -am clean test`。

`ruoyi-admin/src/test/java/com/ruoyi/studio/StudioArchitectureCheck.java` 是可在 IDEA 直接运行的实际数据库集成检查，不依赖 JUnit。应在空业务表或专用测试库运行；测试记录通过事务回滚，图片检查仅操作本次生成的临时图片。覆盖接口鉴权、独立表、固定配置、参数校验、自动统计、排序、隐藏、跨表图片引用及即时清理。

`StudioDatabaseInitCheck.java` 验证三份脚本的初始化顺序。工作目录设为后端仓库根目录，或将根目录作为第一个参数传入。它创建名称带随机后缀的临时测试库，依次执行后台基础、Quartz 和工作室脚本，核对系统用户及菜单保留，并验证重复初始化会重置工作室数据且不会重复添加菜单。最后删除本次创建的测试库，不修改当前业务库；测试账号需具备创建和删除测试数据库的权限。

## 技术栈与许可

后端基于 RuoYi-Vue，使用 Spring Boot、MyBatis、MySQL、Redis 和 Quartz。许可见 [LICENSE](LICENSE)。
