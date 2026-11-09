package com.ruoyi.system.service.impl;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.studio.*;
import com.ruoyi.system.mapper.studio.*;

/** 五张独立业务表聚合为公开展示接口；不再读取通用内容表或手工统计。 */
@Service
public class StudioPublicService {
    private static final Logger log = LoggerFactory.getLogger(StudioPublicService.class);
    private final StudioSiteMapper sites;
    private final StudioProjectMapper projects;
    private final StudioMemberMapper members;
    private final StudioCompetitionMapper competitions;
    private final StudioResearchMapper research;
    public StudioPublicService(StudioSiteMapper sites, StudioProjectMapper projects, StudioMemberMapper members,
            StudioCompetitionMapper competitions, StudioResearchMapper research) {
        this.sites = sites; this.projects = projects; this.members = members;
        this.competitions = competitions; this.research = research;
    }
    private static Map<String, Object> item(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put((String) pairs[i], pairs[i + 1]);
        return map;
    }
    private static String text(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
    private static <T extends StudioRecord> T published(T filter) { filter.setStatus("0"); return filter; }
    private static void media(Map<String, Object> media, String key, String url, String alt, String title) {
        if (url != null && !url.isBlank()) media.put(key, item("url", url, "alt", alt, "title", title));
    }
    private static Map<String, Object> stat(String id, String label, long count) {
        return item("id", id, "label", label, "value", String.valueOf(count), "unit", "");
    }
    public Map<String, Object> getPage() {
        try { return readPage(); }
        catch (RuntimeException exception) {
            log.warn("读取工作室公开数据失败", exception);
            return item("available", false);
        }
    }
    private Map<String, Object> readPage() {
        StudioSite site = sites.selectById(1L);
        if (site == null) throw new IllegalStateException("请先执行工作室初始化脚本");
        List<StudioProject> projectRows = projects.selectList(published(new StudioProject()));
        List<StudioMember> team = members.selectList(published(new StudioMember()));
        List<StudioCompetition> competitionRows = competitions.selectList(published(new StudioCompetition()));
        List<StudioResearch> researchRows = research.selectList(published(new StudioResearch()));
        Map<String, Object> media = new LinkedHashMap<>();
        media(media, "hero", site.getHeroImageUrl(), site.getHeroImageAlt(), "工作室全景 · Overview");
        List<Map<String, Object>> projectItems = new ArrayList<>();
        for (StudioProject row : projectRows) {
            String key = "project-" + row.getId();
            projectItems.add(item("id", row.getId(), "title", row.getTitle(), "partner", row.getPartner(),
                    "date", row.getDateLabel(), "type", row.getLabel(), "description", row.getDescription(), "mediaKey", key));
            media(media, key, row.getImageUrl(), row.getImageAlt(), row.getTitle());
        }
        List<Map<String, Object>> teamItems = new ArrayList<>();
        for (StudioMember row : team) teamItems.add(item("id", row.getId(), "name", row.getName(), "role", row.getRole(),
                "group", row.getTeamGroup(), "focus", row.getFocus(), "imageUrl", row.getImageUrl(), "imageAlt", row.getImageAlt()));
        List<Map<String, Object>> competitionItems = new ArrayList<>();
        for (StudioCompetition row : competitionRows) {
            competitionItems.add(item("id", row.getId(), "name", row.getName(), "date", row.getDateLabel(),
                    "tier", row.getTier(), "result", row.getResultText(), "imageUrl", row.getImageUrl(), "imageAlt", row.getImageAlt()));
            if (!media.containsKey("competition")) media(media, "competition", row.getImageUrl(), row.getImageAlt(), row.getName());
        }
        List<Map<String, Object>> researchItems = new ArrayList<>();
        for (StudioResearch row : researchRows) researchItems.add(item("id", row.getId(), "title", row.getTitle(),
                "type", row.getCategory(), "description", row.getDescription()));
        String title = text(site.getStudioName(), "人工智能工作室");
        List<String> lines = title.endsWith("工作室") && title.length() > 3
                ? Arrays.asList(title.substring(0, title.length() - 3), "工作室") : Collections.singletonList(title);
        return item("available", true,
                "site", item("schoolName", site.getSchoolName(), "department", site.getStudioName(), "englishName", site.getEnglishName(), "logoUrl", site.getLogoUrl()),
                "hero", item("kicker", site.getKicker(), "titleLines", lines, "intro", site.getIntro(), "prompt", site.getPrompt(),
                        "context", site.getContextText(), "output", site.getOutputText(), "railText", "以赛促学 · 以研促教 · 真问题驱动 · 真代码交付"),
                "stats", Arrays.asList(stat("teachers", "核心教师", team.stream().filter(row -> "teacher".equals(row.getTeamGroup())).count()),
                        stat("students", "学生成员", team.stream().filter(row -> "student".equals(row.getTeamGroup())).count()),
                        stat("competitions", "竞赛成果", competitionRows.size()), stat("research", "教研成果", researchRows.size())),
                "team", teamItems, "competitions", competitionItems, "awards", researchItems,
                "projects", projectItems, "media", media);
    }
}
