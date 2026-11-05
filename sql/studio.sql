-- 工作室网站数据库初始化：先执行 ry_20260417.sql 和 quartz.sql，再执行本文件。
-- 重新执行会删除并重建六张工作室表，重置工作室内容及菜单权限。
-- 请先选中目标数据库。
SET NAMES utf8mb4;

-- ----------------------------
-- 1、基础设置表
-- ----------------------------
drop table if exists studio_site;
create table studio_site (
  id bigint not null comment '编号',
  `school_name` varchar(200) not null comment '学校名称',
  `studio_name` varchar(200) not null comment '工作室名称',
  `english_name` varchar(200) default null comment '英文名称',
  `kicker` varchar(200) default null comment '首屏小标题',
  `intro` text default null comment '首屏介绍',
  `prompt` varchar(500) default null comment 'Prompt',
  `context_text` varchar(500) default null comment 'Context',
  `output_text` varchar(500) default null comment 'Output',
  `hero_image_url` varchar(500) default null comment '首屏图片',
  `hero_image_alt` varchar(200) default null comment '首屏图片说明',
  `logo_url` varchar(500) default null comment '网站图标',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_site_status check (status in ('0','1')),
  constraint ck_studio_site_singleton check (id = 1),
  constraint ck_studio_site_visible check (status = '0')
) engine=innodb default charset=utf8mb4 comment='基础设置';

-- ----------------------------
-- 初始化-基础设置表数据
-- ----------------------------
insert into studio_site (id, school_name, studio_name, english_name, kicker, intro, prompt, context_text, output_text, create_by)
values (1, '安徽邮电职业技术学院', '人工智能工作室', 'AI INNOVATION STUDIO', 'AI INNOVATION STUDIO',
'以「真问题驱动、真代码交付」为核心理念，将人工智能学习、研究与真实业务实践相连接，探索企业级 AI 项目的工程落地。',
'如何用人工智能解决真实业务问题？', '人工智能技术 · 智能体 · 多模态实践', '以赛促学 · 以研促教 · 真问题驱动 · 真代码交付', 'admin');

-- ----------------------------
-- 2、企业项目表
-- ----------------------------
drop table if exists studio_project;
create table studio_project (
  id bigint not null comment '编号',
  `title` varchar(200) not null comment '项目标题',
  `english_name` varchar(200) default null comment '项目英文名称',
  `label` varchar(100) default null comment '项目标签',
  `description` text default null comment '项目介绍与合作理念',
  `detail_one_label` varchar(50) default null comment '详情一标签',
  `detail_one_value` varchar(200) default null comment '详情一内容',
  `detail_two_label` varchar(50) default null comment '详情二标签',
  `detail_two_value` varchar(200) default null comment '详情二内容',
  `image_url` varchar(500) default null comment '项目图片地址',
  `image_alt` varchar(200) default null comment '项目图片说明',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_project_status check (status in ('0','1')),
  constraint ck_studio_project_singleton check (id = 1)
) engine=innodb default charset=utf8mb4 comment='企业项目';

-- ----------------------------
-- 初始化-企业项目表数据
-- ----------------------------
insert into studio_project (id, title, english_name, label, description, status, create_by)
values (1, '企业级 AI 项目', 'Enterprise AI Projects', '企业项目合作 · Enterprise Collaboration',
'以「真问题驱动、真代码交付」为核心理念，面向企业真实业务场景承接企业级 AI 项目，围绕需求分析、方案设计、工程实现与部署交付开展合作。', '0', 'admin');

-- ----------------------------
-- 3、团队成员表
-- ----------------------------
drop table if exists studio_member;
create table studio_member (
  id bigint not null auto_increment comment '编号',
  `name` varchar(200) not null comment '成员姓名',
  `role` varchar(200) default null comment '成员角色',
  `team_group` varchar(20) not null comment '团队分组',
  `focus` varchar(500) default null comment '研究方向',
  `image_url` varchar(500) default null comment '展示图片地址',
  `image_alt` varchar(200) default null comment '图片说明',
  sort_num int not null default 0 comment '排序',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_member_status check (status in ('0','1')),
  constraint ck_studio_member_sort check (sort_num between 0 and 9999),
  key idx_studio_member_published (status, sort_num, id),
  constraint ck_studio_member_group check (team_group in ('teacher','student')),
  key idx_studio_member_group (team_group, status, sort_num, id)
) engine=innodb default charset=utf8mb4 comment='团队成员';

-- ----------------------------
-- 4、竞赛记录表
-- ----------------------------
drop table if exists studio_competition;
create table studio_competition (
  id bigint not null auto_increment comment '编号',
  `name` varchar(200) not null comment '赛事名称',
  `date_label` varchar(50) default null comment '时间',
  `tier` varchar(100) default null comment '赛事级别',
  `result_text` varchar(500) default null comment '获奖结果',
  `image_url` varchar(500) default null comment '展示图片地址',
  `image_alt` varchar(200) default null comment '图片说明',
  sort_num int not null default 0 comment '排序',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_competition_status check (status in ('0','1')),
  constraint ck_studio_competition_sort check (sort_num between 0 and 9999),
  key idx_studio_competition_published (status, sort_num, id)
) engine=innodb default charset=utf8mb4 comment='竞赛记录';

-- ----------------------------
-- 5、教研成果表
-- ----------------------------
drop table if exists studio_research;
create table studio_research (
  id bigint not null auto_increment comment '编号',
  `title` varchar(200) not null comment '成果名称',
  `category` varchar(100) default null comment '成果类型',
  `description` text default null comment '成果介绍',
  sort_num int not null default 0 comment '排序',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_research_status check (status in ('0','1')),
  constraint ck_studio_research_sort check (sort_num between 0 and 9999),
  key idx_studio_research_published (status, sort_num, id)
) engine=innodb default charset=utf8mb4 comment='教研成果';

-- ----------------------------
-- 6、平台设施表
-- ----------------------------
drop table if exists studio_platform;
create table studio_platform (
  id bigint not null auto_increment comment '编号',
  `title` varchar(200) not null comment '平台名称',
  `category` varchar(100) default null comment '平台分类',
  `description` text default null comment '平台介绍',
  `detail_one_label` varchar(50) default null comment '详情一标签',
  `detail_one_value` varchar(200) default null comment '详情一内容',
  `detail_two_label` varchar(50) default null comment '详情二标签',
  `detail_two_value` varchar(200) default null comment '详情二内容',
  `image_url` varchar(500) default null comment '展示图片地址',
  `image_alt` varchar(200) default null comment '图片说明',
  sort_num int not null default 0 comment '排序',
  status char(1) not null default '0' comment '0显示 1隐藏',
  create_by varchar(64) not null default '',
  create_time datetime not null default current_timestamp,
  update_by varchar(64) default null,
  update_time datetime default null,
  primary key (id),
  constraint ck_studio_platform_status check (status in ('0','1')),
  constraint ck_studio_platform_sort check (sort_num between 0 and 9999),
  key idx_studio_platform_published (status, sort_num, id)
) engine=innodb default charset=utf8mb4 comment='平台设施';

-- ----------------------------
-- 7、初始化-工作室菜单数据
-- ----------------------------
-- 先清理工作室菜单关联，再重建菜单及管理员权限。
delete from sys_role_menu where menu_id in (2000,2001,2008,2003,2004,2005,2006,2100,2101,2110,2111,2120,2121,2122,2123,2124,2130,2131,2132,2133,2134,2140,2141,2142,2143,2144,2150,2151,2152,2153,2154);
delete from sys_menu where menu_id in (2000,2001,2008,2003,2004,2005,2006,2100,2101,2110,2111,2120,2121,2122,2123,2124,2130,2131,2132,2133,2134,2140,2141,2142,2143,2144,2150,2151,2152,2153,2154);
insert into sys_menu values (2000, '工作室内容', 0, 0, 'studio', null, '', '', 1, 0, 'M', '0', '0', '', 'star', 'admin', sysdate(), '', null, '六个独立内容模块');
insert into sys_menu values (2001, '基础设置', 2000, 1, 'site', 'studio/site/index', '', 'StudioSite', 1, 0, 'C', '0', '0', 'studio:site:query', 'edit', 'admin', sysdate(), '', null, '基础设置');
insert into sys_menu values (2100, '查询', 2001, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:site:query', '#', 'admin', sysdate(), '', null, '基础设置操作权限');
insert into sys_menu values (2101, '修改', 2001, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:site:edit', '#', 'admin', sysdate(), '', null, '基础设置操作权限');
insert into sys_menu values (2008, '企业项目', 2000, 2, 'project', 'studio/project/index', '', 'StudioProject', 1, 0, 'C', '0', '0', 'studio:project:query', 'build', 'admin', sysdate(), '', null, '企业项目');
insert into sys_menu values (2110, '查询', 2008, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:project:query', '#', 'admin', sysdate(), '', null, '企业项目操作权限');
insert into sys_menu values (2111, '修改', 2008, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:project:edit', '#', 'admin', sysdate(), '', null, '企业项目操作权限');
insert into sys_menu values (2003, '团队成员', 2000, 3, 'team', 'studio/team/index', '', 'StudioMember', 1, 0, 'C', '0', '0', 'studio:team:list', 'peoples', 'admin', sysdate(), '', null, '团队成员');
insert into sys_menu values (2120, '列表', 2003, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:team:list', '#', 'admin', sysdate(), '', null, '团队成员操作权限');
insert into sys_menu values (2121, '查询', 2003, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:team:query', '#', 'admin', sysdate(), '', null, '团队成员操作权限');
insert into sys_menu values (2122, '新增', 2003, 3, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:team:add', '#', 'admin', sysdate(), '', null, '团队成员操作权限');
insert into sys_menu values (2123, '修改', 2003, 4, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:team:edit', '#', 'admin', sysdate(), '', null, '团队成员操作权限');
insert into sys_menu values (2124, '删除', 2003, 5, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:team:remove', '#', 'admin', sysdate(), '', null, '团队成员操作权限');
insert into sys_menu values (2004, '竞赛记录', 2000, 4, 'competition', 'studio/competition/index', '', 'StudioCompetition', 1, 0, 'C', '0', '0', 'studio:competition:list', 'star', 'admin', sysdate(), '', null, '竞赛记录');
insert into sys_menu values (2130, '列表', 2004, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:competition:list', '#', 'admin', sysdate(), '', null, '竞赛记录操作权限');
insert into sys_menu values (2131, '查询', 2004, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:competition:query', '#', 'admin', sysdate(), '', null, '竞赛记录操作权限');
insert into sys_menu values (2132, '新增', 2004, 3, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:competition:add', '#', 'admin', sysdate(), '', null, '竞赛记录操作权限');
insert into sys_menu values (2133, '修改', 2004, 4, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:competition:edit', '#', 'admin', sysdate(), '', null, '竞赛记录操作权限');
insert into sys_menu values (2134, '删除', 2004, 5, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:competition:remove', '#', 'admin', sysdate(), '', null, '竞赛记录操作权限');
insert into sys_menu values (2005, '教研成果', 2000, 5, 'award', 'studio/award/index', '', 'StudioResearch', 1, 0, 'C', '0', '0', 'studio:award:list', 'documentation', 'admin', sysdate(), '', null, '教研成果');
insert into sys_menu values (2140, '列表', 2005, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:award:list', '#', 'admin', sysdate(), '', null, '教研成果操作权限');
insert into sys_menu values (2141, '查询', 2005, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:award:query', '#', 'admin', sysdate(), '', null, '教研成果操作权限');
insert into sys_menu values (2142, '新增', 2005, 3, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:award:add', '#', 'admin', sysdate(), '', null, '教研成果操作权限');
insert into sys_menu values (2143, '修改', 2005, 4, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:award:edit', '#', 'admin', sysdate(), '', null, '教研成果操作权限');
insert into sys_menu values (2144, '删除', 2005, 5, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:award:remove', '#', 'admin', sysdate(), '', null, '教研成果操作权限');
insert into sys_menu values (2006, '平台设施', 2000, 6, 'platform', 'studio/platform/index', '', 'StudioPlatform', 1, 0, 'C', '0', '0', 'studio:platform:list', 'server', 'admin', sysdate(), '', null, '平台设施');
insert into sys_menu values (2150, '列表', 2006, 1, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:platform:list', '#', 'admin', sysdate(), '', null, '平台设施操作权限');
insert into sys_menu values (2151, '查询', 2006, 2, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:platform:query', '#', 'admin', sysdate(), '', null, '平台设施操作权限');
insert into sys_menu values (2152, '新增', 2006, 3, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:platform:add', '#', 'admin', sysdate(), '', null, '平台设施操作权限');
insert into sys_menu values (2153, '修改', 2006, 4, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:platform:edit', '#', 'admin', sysdate(), '', null, '平台设施操作权限');
insert into sys_menu values (2154, '删除', 2006, 5, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:platform:remove', '#', 'admin', sysdate(), '', null, '平台设施操作权限');
-- ----------------------------
-- 8、初始化-管理员菜单权限数据
-- ----------------------------
insert into sys_role_menu (role_id, menu_id) values (1,2000),(1,2001),(1,2008),(1,2003),(1,2004),(1,2005),(1,2006),(1,2100),(1,2101),(1,2110),(1,2111),(1,2120),(1,2121),(1,2122),(1,2123),(1,2124),(1,2130),(1,2131),(1,2132),(1,2133),(1,2134),(1,2140),(1,2141),(1,2142),(1,2143),(1,2144),(1,2150),(1,2151),(1,2152),(1,2153),(1,2154);
