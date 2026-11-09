-- 已有工作室库只执行本脚本；新库仍用 studio.sql 初始化。
-- 执行前选择并备份目标库。旧平台设施表及其记录会被永久删除。
-- 兼容旧单条项目、已转列表但未改名、以及已使用 studio_partnership 的数据库。
-- MySQL 8，需支持 DELIMITER 的客户端及 CREATE ROUTINE、EXECUTE 和相应表权限。
set names utf8mb4;

drop procedure if exists studio_upgrade_partnerships;
DELIMITER $$
create procedure studio_upgrade_partnerships()
begin
    declare old_table int default 0;
    declare new_table int default 0;
    declare list_columns int default 0;
    declare generated_id int default 0;
    declare active_table varchar(64);
    declare exit handler for sqlexception
    begin
        rollback;
        resignal;
    end;

    select count(*) into old_table from information_schema.tables
      where table_schema = database() and table_name = 'studio_project' and table_type = 'BASE TABLE';
    select count(*) into new_table from information_schema.tables
      where table_schema = database() and table_name = 'studio_partnership' and table_type = 'BASE TABLE';
    if old_table + new_table <> 1 then
        signal sqlstate '45000' set message_text = 'Expected exactly one of studio_project and studio_partnership; no changes applied.';
    end if;
    if not exists (select 1 from sys_menu where menu_id = 2008 and parent_id = 2000
                   and path = 'project' and component = 'studio/project/index') then
        signal sqlstate '45000' set message_text = 'Studio partnership menu not found; verify the selected database.';
    end if;
    if exists (select 1 from sys_menu where menu_id in (2112, 2113, 2114)
                 and not (parent_id <=> 2008 and perms <=> case menu_id
                     when 2112 then 'studio:project:list'
                     when 2113 then 'studio:project:add'
                     when 2114 then 'studio:project:remove'
                 end)) then
        signal sqlstate '45000' set message_text = 'Studio menu ID conflict; no changes applied.';
    end if;

    set active_table = if(old_table = 1, 'studio_project', 'studio_partnership');
    select count(*) into list_columns from information_schema.columns
      where table_schema = database() and table_name = active_table
        and column_name in ('partner', 'date_label', 'sort_num');
    select count(*) into generated_id from information_schema.columns
      where table_schema = database() and table_name = active_table
        and column_name = 'id' and extra like '%auto_increment%';

    if old_table = 1 and list_columns = 0 and generated_id = 0
       and exists (select 1 from information_schema.table_constraints
                   where constraint_schema = database() and table_name = 'studio_project'
                     and constraint_name = 'ck_studio_project_singleton') then
        alter table studio_project
          drop check ck_studio_project_singleton,
          modify id bigint not null auto_increment,
          add column partner varchar(200) default null comment '合作单位',
          add column date_label varchar(50) default null comment '发布日期',
          add column sort_num int not null default 0 comment '排序',
          add constraint ck_studio_partnership_sort check (sort_num between 0 and 9999),
          add key idx_studio_partnership_published (status, sort_num, id),
          comment = '企业合作',
          rename to studio_partnership;
    elseif list_columns <> 3 or generated_id <> 1 then
        signal sqlstate '45000' set message_text = 'Unexpected partnership schema; no changes applied.';
    elseif old_table = 1 then
        rename table studio_project to studio_partnership;
    end if;

    if exists (select 1 from information_schema.tables
               where table_schema = database() and table_name = 'studio_partnership'
                 and table_comment <> '企业合作') then
        alter table studio_partnership comment = '企业合作';
    end if;

    start transaction;
    -- 更新上一版默认简介，保留后台录入的其他文案。
    update studio_site
      set intro = '以「真问题驱动、真代码交付」为核心理念，将人工智能学习、研究与真实业务实践相连接，推进企业合作与项目实践。'
      where id = 1
        and intro = '以「真问题驱动、真代码交付」为核心理念，将人工智能学习、研究与真实业务实践相连接，推进校企合作与项目实践。';
    -- 只隐藏旧版未编辑的宣传文案，保留记录和图片引用。
    update studio_partnership set status = '1'
      where id = 1 and update_time is null and title = '企业级 AI 项目'
        and label = '企业项目合作 · Enterprise Collaboration'
        and description = '以「真问题驱动、真代码交付」为核心理念，面向企业真实业务场景承接企业级 AI 项目，围绕需求分析、方案设计、工程实现与部署交付开展合作。';

    update sys_menu set menu_name = '企业合作', perms = 'studio:project:list', remark = '企业合作'
      where menu_id = 2008;
    update sys_menu set remark = '五个独立内容模块' where menu_id = 2000 and path = 'studio';

    insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, remark)
    values
    (2112, '列表', 2008, 0, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:project:list', '#', 'admin', sysdate(), '企业合作操作权限'),
    (2113, '新增', 2008, 3, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:project:add', '#', 'admin', sysdate(), '企业合作操作权限'),
    (2114, '删除', 2008, 4, '#', null, '', '', 1, 0, 'F', '0', '0', 'studio:project:remove', '#', 'admin', sysdate(), '企业合作操作权限')
    on duplicate key update menu_id = sys_menu.menu_id;

    update sys_menu set remark = '企业合作操作权限'
      where parent_id = 2008 and menu_id in (2110, 2111, 2112, 2113, 2114);

    insert ignore into sys_role_menu (role_id, menu_id)
      select distinct role_id, 2112 from sys_role_menu where menu_id in (2008, 2110);
    insert ignore into sys_role_menu (role_id, menu_id) values (1, 2112), (1, 2113), (1, 2114);

    delete from sys_role_menu where menu_id in (
        select menu_id from sys_menu where (menu_id = 2006 and component = 'studio/platform/index')
           or (parent_id = 2006 and perms like 'studio:platform:%')
    );
    delete from sys_menu where (menu_id = 2006 and component = 'studio/platform/index')
       or (parent_id = 2006 and perms like 'studio:platform:%');
    commit;

    drop table if exists studio_platform;
end$$
DELIMITER ;

call studio_upgrade_partnerships();
drop procedure studio_upgrade_partnerships;
