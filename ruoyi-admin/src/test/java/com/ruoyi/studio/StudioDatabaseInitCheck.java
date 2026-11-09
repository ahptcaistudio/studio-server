package com.ruoyi.studio;

import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;
public class StudioDatabaseInitCheck {
    static String requiredConfig(Properties config,String name){String value=System.getenv(name);if(value==null)value=config.getProperty(name);if(value==null||value.isBlank())throw new IllegalStateException("Missing configuration: "+name);return value;}
    static int count(Connection c,String sql)throws Exception{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){r.next();return r.getInt(1);}}
    static void execute(Connection c,String sql)throws Exception{try(Statement s=c.createStatement()){s.execute(sql);}}
    static void executeUpgrade(Connection db, String script) throws Exception {
        String delimiter = ";";
        StringBuilder statement = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
            if (trimmed.startsWith("DELIMITER ")) {
                if (statement.length() != 0) throw new AssertionError("Incomplete SQL before delimiter change");
                delimiter = trimmed.substring("DELIMITER ".length()).trim();
                continue;
            }
            statement.append(line).append('\n');
            if (trimmed.endsWith(delimiter)) {
                String sql = statement.toString().stripTrailing();
                execute(db, sql.substring(0, sql.length() - delimiter.length()));
                statement.setLength(0);
            }
        }
        if (statement.length() != 0) throw new AssertionError("Incomplete upgrade SQL");
    }
    public static void main(String[] args)throws Exception{
        Path backend = Path.of(args.length > 0 ? args[0] : ".").toAbsolutePath();
        Properties config=new Properties();
        Path localConfig=backend.resolve(".env");
        if(Files.isRegularFile(localConfig)){
            try(var reader=Files.newBufferedReader(localConfig)){config.load(reader);}
        }
        String dbUrl=requiredConfig(config,"DB_URL");
        String dbUser=requiredConfig(config,"DB_USERNAME");
        String dbPassword=requiredConfig(config,"DB_PASSWORD");
        String sql=Files.readString(backend.resolve("sql/studio.sql"));
        if(sql.contains("CREATE PROCEDURE")||sql.contains("DELIMITER"))throw new AssertionError("Expected direct SQL initialization");
        String schema="ai_studio_init_qa_"+UUID.randomUUID().toString().replace("-","");
        if(!schema.matches("ai_studio_init_qa_[a-f0-9]{32}"))throw new AssertionError("Unsafe test schema");
        Class.forName("com.mysql.cj.jdbc.Driver");
        try(Connection admin=DriverManager.getConnection(dbUrl,dbUser,dbPassword)){
            boolean created=false;
            try{
                execute(admin,"create database `"+schema+"` character set utf8mb4");created=true;
                Matcher url=Pattern.compile("(jdbc:mysql://[^/]+/)[^?]+(.*)").matcher(dbUrl);if(!url.matches())throw new AssertionError("Unknown database URL");
                try(Connection db=DriverManager.getConnection(url.group(1)+schema+url.group(2)+(url.group(2).isEmpty()?"?":"&")+"allowMultiQueries=true",dbUser,dbPassword)){
                    // 官方基础脚本只在本次创建的临时空库中执行，不触碰业务库。
                    for(String file:new String[]{"ry_20260417.sql","quartz.sql"}){
                        String base=Files.readString(backend.resolve("sql/"+file));
                        try(Statement statement=db.createStatement()){
                            boolean result=statement.execute(base);
                            while(true){if(result)statement.getResultSet().close();else if(statement.getUpdateCount()==-1)break;result=statement.getMoreResults();}
                        }
                    }
                    if(count(db,"select count(*) from information_schema.tables where table_schema=database()")!=31)throw new AssertionError("Expected 31 base tables");
                    int initialUsers=count(db,"select count(*) from sys_user");
                    int initialMenus=count(db,"select count(*) from sys_menu");
                    execute(db,sql);
                    int tables=count(db,"select count(*) from information_schema.tables where table_schema=database()");
                    if(tables!=36)throw new AssertionError("Expected 36 tables, got "+tables);
                    if(count(db,"select count(*) from sys_user where user_id=1")!=1)throw new AssertionError("Admin missing");
                    if(count(db,"select count(*) from sys_user")!=initialUsers||count(db,"select count(*) from sys_menu")!=initialMenus+28)throw new AssertionError("Base users or menus changed");
                    if(count(db,"select count(*) from studio_site where id=1")!=1)throw new AssertionError("Default studio settings missing");
                    for(String table:new String[]{"studio_member","studio_competition","studio_research","studio_partnership"})if(count(db,"select count(*) from "+table)!=0)throw new AssertionError("Unexpected seeded records");
                    if(count(db,"select count(*) from sys_menu where menu_id=2000 or parent_id=2000")!=6)throw new AssertionError("Studio menus missing");
                    if(count(db,"select count(*) from information_schema.tables where table_schema=database() and (table_name in ('studio_content','studio_platform') or table_name like '%backup%')")!=0)throw new AssertionError("Legacy tables created");
                    execute(db,"insert into studio_partnership (title,partner) values ('rename sentinel','test partner')");
                    execute(db,"rename table studio_partnership to studio_project");
                    execute(db,"create table studio_platform (id bigint primary key)");
                    execute(db,"insert into studio_platform values (1)");
                    String upgrade=Files.readString(backend.resolve("sql/upgrade_studio_partnerships.sql"));
                    executeUpgrade(db,upgrade);
                    executeUpgrade(db,upgrade);
                    if(count(db,"select count(*) from studio_partnership where title='rename sentinel' and partner='test partner'")!=1
                        ||count(db,"select count(*) from information_schema.tables where table_schema=database() and table_name='studio_project'")!=0)
                        throw new AssertionError("Partnership table rename did not preserve its record or left the old name");
                    if(count(db,"select count(*) from information_schema.tables where table_schema=database() and table_name='studio_platform'")!=0)
                        throw new AssertionError("Retired platform table was not removed");
                    execute(db,"update studio_site set studio_name='guard sentinel' where id=1");
                    execute(db,"insert into studio_member (name,team_group) values ('reset sentinel','student')");
                    execute(db,sql);
                    if(count(db,"select count(*) from studio_site where studio_name='guard sentinel'")!=0||count(db,"select count(*) from studio_member")!=0||count(db,"select count(*) from information_schema.tables where table_schema=database()")!=36)throw new AssertionError("Repeat initialization did not reset studio data");
                    if(count(db,"select count(*) from sys_user")!=initialUsers||count(db,"select count(*) from sys_menu")!=initialMenus+28||count(db,"select count(*) from sys_role_menu where role_id=1 and menu_id in (select menu_id from sys_menu where menu_id=2000 or parent_id=2000 or perms like 'studio:%')")!=28)throw new AssertionError("Repeat initialization changed base data or duplicated menus");
                    System.out.println("PASS: 31 base + 5 studio tables, base users/menus preserved, defaults restored and repeated initialization resets studio data without duplicate menus");
                }
            }finally{if(created){execute(admin,"drop database `"+schema+"`");System.out.println("Temporary QA database removed; current business database was not modified");}}
        }
    }
}
