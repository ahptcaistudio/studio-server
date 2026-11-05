# 安徽邮电职业技术学院人工智能工作室网站 · 后端

本仓库为工作室官网和管理后台提供接口。官网通过 `GET /front/studio` 读取公开展示内容。管理后台可维护网站基础设置、企业项目、团队成员、竞赛、教研成果及平台设施，并管理展示图片、排序与显示状态。

配套前端见 [studio-web](https://github.com/ahptcaistudio/studio-web)。

## 本地开发

准备 JDK 17 或 21、Maven、MySQL 和 Redis。GitHub Actions 使用 JDK 17，Docker 部署使用 Java 21。

1. 创建字符集为 `utf8mb4` 的空数据库，依次执行 [若依基础脚本](sql/ry_20260417.sql)、[Quartz 脚本](sql/quartz.sql) 和 [工作室脚本](sql/studio.sql)。已有环境请先查看[数据库初始化说明](#数据库初始化说明)。
2. 将仓库根目录的 [.env.example](.env.example) 复制为 `.env`，填写 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`TOKEN_SECRET` 等配置。配置使用 Java Properties 的 `KEY=VALUE` 格式，值直接填写，Windows 路径使用正斜杠。`RUOYI_PROFILE` 默认是 `./data`。如需读取已有图片，将它指向包含 `upload/` 的目录。后端从仓库根目录读取本地 `.env`，该文件已被 Git 忽略且位于 JAR 外。
3. 在仓库根目录构建并启动：

```bash
mvn --batch-mode clean package
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

后端默认监听 `11236` 端口。启动前端后，可在官网查看展示内容，或登录管理后台维护内容。

## 构建产物与部署

Maven 生成包含运行依赖的 Spring Boot 可执行包 `ruoyi-admin/target/ruoyi-admin.jar`。推送代码后，GitHub Actions 会自动构建。在该次运行的 **Artifacts** 区域下载 `backend-jar`，解压 `backend-jar.zip` 可得到 `ruoyi-admin.jar`。

使用仓库提供的 Compose 配置部署时：

1. 将 `ruoyi-admin.jar` 放入 `deploy/`。
2. 在 `deploy/.env` 中配置容器可访问的 MySQL、Redis 地址和令牌密钥。变量见 [Compose 配置](deploy/docker-compose.yml)。
3. 进入 `deploy/` 并执行 `docker compose up -d`。Compose 映射 `11236` 端口，并通过 Docker 数据卷保存上传文件和后端日志。

## 数据库初始化说明

首次安装在空库执行上述三份脚本。脚本使用当前选中的数据库，例如先执行 `CREATE DATABASE ai_studio CHARACTER SET utf8mb4;`，再选择 `ai_studio` 导入。若依基础脚本和 Quartz 脚本包含删表操作，仅用于新库。

若已有若依和 Quartz 表且尚未安装工作室模块，可单独执行 `sql/studio.sql`。该脚本会重建六张工作室表和固定编号的菜单，重新赋予管理员工作室权限。重复执行会清空已有工作室内容，其他角色需要重新授权。磁盘图片会保留。执行前先确认目标库并备份，DDL 失败时只能分步恢复。数据库账号需要建表、删表和读写菜单数据的权限。

三份脚本执行后共 37 张表。工作室模块初始化一条基础设置和一条企业项目记录，团队、竞赛、成果和平台设施可从后台录入。初始化后重启后端并重新登录后台以加载菜单。

## 工作室内容维护

- **基础设置**维护学校和工作室名称、首屏文案及图片。网站图标由前端源码中的 PNG 和 ICO 提供。
- **企业项目**独立维护项目中英文标题、标签、介绍、合作理念、两组可选详情及图片。将「整体展示状态」设为隐藏会隐藏该板块，平台设施仍可独立展示。
- 官网右侧标语为「以赛促学 · 以研促教 · 真问题驱动 · 真代码交付」。企业项目的初始介绍围绕企业级 AI 项目合作展开。

### 数据表与权限

| 表 | 内容 | 管理方式 |
|---|---|---|
| `studio_site` | 学校、工作室、首屏及历史图标引用 | 固定 `id=1`，直接编辑 |
| `studio_project` | 理念、企业项目合作、企业项目图片 | 固定 `id=1`，直接编辑，可整体隐藏 |
| `studio_member` | 教师、学生、角色、研究方向、个人照片 | 多条记录，支持排序和隐藏 |
| `studio_competition` | 赛事、时间、级别、结果、图片 | 多条记录，支持排序和隐藏 |
| `studio_research` | 成果标题、分类、介绍 | 多条记录，支持排序和隐藏 |
| `studio_platform` | 设施标题、分类、介绍、详情、图片 | 多条记录，支持排序和隐藏 |

固定配置不能新增或删除，数据库通过主键及 CHECK 约束限制为一条；业务表约束状态、排序和团队分组，多条内容使用 `(status, sort_num, id)` 索引。

教师、学生、竞赛和教研成果数量由显示中的记录自动计算。

企业项目使用 `project` 标识。后台页面为 `studio/project/index`，接口为 `/system/studio/project`，权限为 `studio:project:query` 和 `studio:project:edit`，实体及 Mapper 分别为 `StudioProject` 和 `StudioProjectMapper`。公开接口 `/front/studio` 使用 `site` 返回基础信息、`project` 返回企业项目展示内容，项目图片位为 `media.project`。前台“企业项目与平台”导航锚点为 `#project`，项目隐藏不影响平台设施。

基础设置和企业项目使用 `studio:site:*`、`studio:project:*`，支持查询和修改。团队、竞赛、成果、平台设施分别使用 `studio:team:*`、`studio:competition:*`、`studio:award:*`、`studio:platform:*`，支持列表、查询、新增、修改和删除。初始化时授权管理员，其他角色可在后台配置。

### 图片与草稿

替换或删除图片、取消未保存上传时，后端会检查六张业务表和用户头像中的图片引用，仅即时删除没有引用的图片。隐藏内容中的引用也会保留图片。普通内容图片支持 PNG、JPG 和 JPEG。

后台草稿按用户、标签页和模块隔离。保存失败时保留草稿，取消或离开页面时清理未保存的上传文件。

## 验证

前端执行 `npm run build:prod`，后端执行 `mvn -pl ruoyi-admin -am clean test`。

`ruoyi-admin/src/test/java/com/ruoyi/studio/StudioArchitectureCheck.java` 是可在 IDEA 直接运行的实际数据库集成检查，不依赖 JUnit。应在空业务表或专用测试库运行；测试记录通过事务回滚，图片检查仅操作本次生成的临时图片。覆盖接口鉴权、独立表、固定配置、参数校验、自动统计、排序、隐藏、跨表图片引用及即时清理。

`StudioDatabaseInitCheck.java` 验证三份脚本的初始化顺序。工作目录设为后端仓库根目录，或将根目录作为第一个参数传入。它创建名称带随机后缀的临时测试库，依次执行若依、Quartz 和工作室脚本，核对系统用户及菜单保留，并验证重复初始化会重置工作室数据且不会重复添加菜单。最后删除本次创建的测试库，不修改当前业务库；测试账号需具备创建和删除测试数据库的权限。

## 技术栈与许可

后端基于 RuoYi-Vue，使用 Spring Boot、MyBatis、MySQL、Redis 和 Quartz。许可见 [LICENSE](LICENSE)。
