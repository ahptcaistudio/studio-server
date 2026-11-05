package com.ruoyi.studio;

import java.nio.file.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.io.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import jakarta.validation.Validator;
import com.ruoyi.RuoYiApplication;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.system.domain.studio.*;
import com.ruoyi.system.service.impl.*;

/** 可在 IDEA 直接运行。数据库测试全部回滚；图片测试仅操作本次创建的临时图片。 */
public class StudioArchitectureCheck {
    private static int passed;
    private static MultipartFile picture(String filename, long size) {
        byte[] png = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/X1kAAAAASUVORK5CYII=");
        return new MultipartFile() {
            public String getName() { return "file"; }
            public String getOriginalFilename() { return filename; }
            public String getContentType() { return "image/png"; }
            public boolean isEmpty() { return false; }
            public long getSize() { return size; }
            public byte[] getBytes() { return png; }
            public InputStream getInputStream() { return new ByteArrayInputStream(png); }
            public void transferTo(File file) throws IOException { Files.write(file.toPath(), png); }
        };
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++; System.out.println("PASS: " + message);
    }
    private static void rejected(Runnable action, String message) {
        boolean failed = false;
        try { action.run(); } catch (RuntimeException expected) { failed = true; }
        check(failed, message);
    }
    private static Map<?, ?> block(Map<String,Object> page, String key) { return (Map<?, ?>) page.get(key); }
    private static String count(Map<String,Object> page, String id) {
        for (Object row : (List<?>)page.get("stats")) if (id.equals(((Map<?,?>)row).get("id"))) return (String)((Map<?,?>)row).get("value");
        throw new AssertionError("Missing statistic");
    }
    public static void main(String[] args) throws Exception {
        System.setProperty("spring.devtools.restart.enabled","false");
        try (ConfigurableApplicationContext context = SpringApplication.run(RuoYiApplication.class,
                "--server.port=0", "--spring.quartz.auto-startup=false")) {
            StudioModuleService service = context.getBean(StudioModuleService.class);
            StudioPublicService publicService = context.getBean(StudioPublicService.class);
            StudioImageService images = context.getBean(StudioImageService.class);
            JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
            Validator validator = context.getBean(Validator.class);
            int port = ((ServletWebServerApplicationContext)context).getWebServer().getPort();
            HttpClient http = HttpClient.newHttpClient();
            check(http.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/front/studio")).GET().build(),HttpResponse.BodyHandlers.ofString()).body().contains("\"available\":true"), "public API works without token");
            for (StudioModule module : StudioModule.values()) {
                String path = module.isSingleton()?"/1":"/list";
                String response = http.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/system/studio/"+module.getKey()+path)).GET().build(),HttpResponse.BodyHandlers.ofString()).body();
                check(response.contains("401"), module.getKey()+" admin API requires authentication");
            }
            check(jdbc.queryForObject("select count(*) from information_schema.tables where table_schema=database() and table_name in ('studio_site','studio_project','studio_member','studio_competition','studio_research','studio_platform')",Integer.class)==6,"six independent tables");
            check(jdbc.queryForObject("select count(*) from information_schema.tables where table_schema=database() and (table_name='studio_content' or table_name like '%backup%')",Integer.class)==0,"no legacy table or backup tables");
            check(jdbc.queryForObject("select count(*) from information_schema.columns where table_schema=database() and table_name like 'studio_%' and column_name in ('content_type','content_key','value_text','unit','studio_image_url')",Integer.class)==0,"no legacy mixed fields");
            StudioSite fixed = service.get(StudioModule.SITE,1L);
            rejected(()->service.insert(StudioModule.SITE,fixed),"site cannot be duplicated");
            rejected(()->service.delete(StudioModule.PROJECT,new Long[]{1L}),"project cannot be deleted");
            rejected(()->service.get(StudioModule.PROJECT,2L),"singleton rejects non-fixed ID");
            StudioMember invalid = new StudioMember(); invalid.setName("test");invalid.setTeamGroup("invalid");
            check(!validator.validate(invalid).isEmpty(),"invalid team group rejected by validation");
            invalid.setTeamGroup("teacher");invalid.setName(" ");
            check(!validator.validate(invalid).isEmpty(),"blank member name rejected");
            Path pictureRoot = Path.of(RuoYiConfig.getUploadPath()).resolve("studio/1");
            Files.createDirectories(pictureRoot);
            Path folder = Files.createTempDirectory(pictureRoot,"architecture-check-");
            try {
                new TransactionTemplate(context.getBean(PlatformTransactionManager.class)).execute(status -> {
                    status.setRollbackOnly();
                    StudioMember teacher = new StudioMember();teacher.setName("Test teacher");teacher.setTeamGroup("teacher");teacher.setStatus("0");
                    StudioMember student = new StudioMember();student.setName("Test student");student.setTeamGroup("student");student.setStatus("0");
                    StudioMember hidden = new StudioMember();hidden.setName("Hidden student");hidden.setTeamGroup("student");hidden.setStatus("1");
                    service.insert(StudioModule.TEAM,teacher); service.insert(StudioModule.TEAM,student);service.insert(StudioModule.TEAM,hidden);
                    check(service.list(StudioModule.TEAM,new StudioMember()).size()==3,"admin list includes teachers, students, hidden members");
                    teacher.setRole("Updated role");service.update(StudioModule.TEAM,teacher);
                    check("Updated role".equals(service.<StudioMember>get(StudioModule.TEAM,teacher.getId()).getRole()),"member update persisted");
                    StudioCompetition competition = new StudioCompetition();competition.setName("Test competition");competition.setSortNum(9);competition.setStatus("0");service.insert(StudioModule.COMPETITION,competition);
                    StudioCompetition first = new StudioCompetition();first.setName("First competition");first.setSortNum(1);first.setStatus("0");service.insert(StudioModule.COMPETITION,first);
                    StudioCompetition hiddenCompetition = new StudioCompetition();hiddenCompetition.setName("Hidden competition");hiddenCompetition.setStatus("1");service.insert(StudioModule.COMPETITION,hiddenCompetition);
                    StudioResearch research = new StudioResearch();research.setTitle("Test research");research.setCategory("测试");research.setStatus("0");service.insert(StudioModule.AWARD,research);
                    StudioPlatform platform = new StudioPlatform();platform.setTitle("Test platform");platform.setCategory("测试");platform.setStatus("0");service.insert(StudioModule.PLATFORM,platform);
                    Map<String,Object> page = publicService.getPage();
                    check("1".equals(count(page,"teachers")),"teacher statistic is automatic");
                    check("1".equals(count(page,"students")),"hidden students excluded from statistics");
                    check("2".equals(count(page,"competitions")),"competition statistic is automatic and filters hidden records");
                    check("1".equals(count(page,"research")),"research statistic is automatic");
                    check("First competition".equals(((Map<?,?>)((List<?>)page.get("competitions")).get(0)).get("name")),"public records follow sort order");
                    StudioProject project = service.get(StudioModule.PROJECT,1L);project.setTitle("Independent project");project.setDescription("Independent description");service.update(StudioModule.PROJECT,project);
                    check("Independent project".equals(block(publicService.getPage(),"project").get("title")),"project is independently editable");
                    check(!"Independent description".equals(block(publicService.getPage(),"hero").get("intro")),"project introduction does not change hero");
                    project.setStatus("1");service.update(StudioModule.PROJECT,project);page=publicService.getPage();
                    check(Boolean.FALSE.equals(block(page,"project").get("visible")),"whole project block can be hidden");
                    check(((List<?>)page.get("platforms")).size()==1,"project visibility does not affect platforms");
                    check(block(page,"hero").get("railText").toString().endsWith("真代码交付"),"four-part rail slogan retained");
                    // 在所有支持图片的表中验证引用；隐藏引用同样保护图片。
                    try {
                        Path picture=folder.resolve("shared.png");Files.write(picture,new byte[]{1});
                        String resource="/profile/upload/studio/1/"+folder.getFileName()+"/shared.png";
                        fixed.setLogoUrl(resource);service.update(StudioModule.SITE,fixed);
                        hidden.setImageUrl(resource);service.update(StudioModule.TEAM,hidden);
                        platform.setImageUrl(resource);platform.setStatus("1");service.update(StudioModule.PLATFORM,platform);
                        check(resource.equals(block(publicService.getPage(),"site").get("logoUrl")),"site logo feeds public API");
                        check(images.discard(List.of(resource),1L)==0 && Files.exists(picture),"shared and hidden references prevent deletion");
                        fixed.setLogoUrl("");service.update(StudioModule.SITE,fixed);check(Files.exists(picture),"removing logo keeps other references");
                        service.delete(StudioModule.TEAM,new Long[]{hidden.getId()});check(Files.exists(picture),"remaining platform reference protects picture");
                        platform.setImageUrl("");service.update(StudioModule.PLATFORM,platform);check(!Files.exists(picture),"last reference removal deletes picture immediately");
                        Path unused=folder.resolve("unused.png");Files.write(unused,new byte[]{1});
                        String unusedResource="/profile/upload/studio/1/"+folder.getFileName()+"/unused.png";
                        rejected(()->images.discard(List.of(unusedResource),2L),"cannot discard another user's upload");
                        rejected(()->images.discard(List.of("/profile/upload/studio/1/../../outside.png"),1L),"path traversal rejected");
                        check(images.discard(List.of(unusedResource),1L)==1 && !Files.exists(unused),"unsaved upload cleanup is immediate");
                    } catch(Exception exception) { throw new IllegalStateException(exception); }
                    service.delete(StudioModule.COMPETITION,new Long[]{competition.getId(),first.getId(),hiddenCompetition.getId()});
                    service.delete(StudioModule.AWARD,new Long[]{research.getId()});
                    service.delete(StudioModule.PLATFORM,new Long[]{platform.getId()});
                    rejected(()->service.get(StudioModule.AWARD,research.getId()),"deleted research is not readable");
                    rejected(()->jdbc.update("insert into studio_project (id,title,status) values (2,'invalid','0')"),"database enforces singleton ID");
                    rejected(()->jdbc.update("insert into studio_member (name,team_group,status) values ('invalid','other','0')"),"database enforces team group");
                    rejected(()->jdbc.update("insert into studio_research (title,status) values ('invalid','9')"),"database enforces status");
                    return null;
                });
            } finally {
                try (var files=Files.list(folder)) { for(Path file:files.toList()) Files.deleteIfExists(file); }
                Files.deleteIfExists(folder);
            }
            check(service.list(StudioModule.TEAM,new StudioMember()).isEmpty(),"test members rolled back");
            check(service.list(StudioModule.COMPETITION,new StudioCompetition()).isEmpty(),"test competitions rolled back");
            check(service.list(StudioModule.AWARD,new StudioResearch()).isEmpty(),"test research rolled back");
            check(service.list(StudioModule.PLATFORM,new StudioPlatform()).isEmpty(),"test platforms rolled back");
            check("0".equals(count(publicService.getPage(),"research")),"fresh statistics restored");
            String uploaded = images.upload(picture("architecture-check.png",68),1L);
            images.validateImages(List.of(uploaded));
            check(uploaded.startsWith("/profile/upload/studio/1/"),"real PNG upload uses owner-scoped path");
            check(images.discard(List.of(uploaded),1L)==1,"real uploaded PNG can be discarded immediately");
            rejected(()->images.validateImages(List.of(uploaded)),"deleted upload cannot be saved as a new reference");
            rejected(()->{try { images.upload(picture("oversized.png",6*1024*1024L),1L); } catch(Exception exception) { throw new IllegalStateException(exception); }},"oversized upload rejected");
            rejected(()->{try { images.upload(picture("unsupported.svg",68),1L); } catch(Exception exception) { throw new IllegalStateException(exception); }},"unsupported image extension rejected");
            System.out.println("RESULT: "+passed+" checks passed");
        }
    }
}
