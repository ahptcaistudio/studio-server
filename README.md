# 安徽邮电职业技术学院人工智能工作室网站 · 后端

本仓库为工作室官网和管理后台提供接口。官网通过 `GET /front/studio` 读取公开展示内容。管理后台可维护网站基础设置、企业项目、团队成员、竞赛、教研成果及平台设施，并管理展示图片、排序与显示状态。

配套前端见 [studio-web](https://github.com/ahptcaistudio/studio-web)。业务表、菜单权限和内容维护规则见 [工作室展示内容维护](doc/studio-content.md)。

## 本地开发

准备 JDK 17 或 21、Maven、MySQL 和 Redis。GitHub Actions 使用 JDK 17，Docker 部署使用 Java 21。

1. 创建字符集为 `utf8mb4` 的空数据库，依次执行 [若依基础脚本](sql/ry_20260417.sql)、[Quartz 脚本](sql/quartz.sql) 和 [工作室脚本](sql/studio.sql)。这些脚本包含删表操作，已有环境应按[内容维护文档](doc/studio-content.md)处理。
2. 将仓库根目录的 [.env.example](.env.example) 复制为 `.env`，填写 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`TOKEN_SECRET` 等配置。将 `RUOYI_PROFILE` 设置为上传文件的存放根目录。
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

## 技术栈与许可

后端基于 RuoYi-Vue，使用 Spring Boot、MyBatis、MySQL、Redis 和 Quartz。许可见 [LICENSE](LICENSE)。
