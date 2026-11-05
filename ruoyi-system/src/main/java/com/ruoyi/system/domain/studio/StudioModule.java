package com.ruoyi.system.domain.studio;
/** 封闭模块枚举，客户端不能指定表名或实体类型。 */
public enum StudioModule {
    SITE("site", "studioSiteMapper", true),
    PROJECT("project", "studioProjectMapper", true),
    TEAM("team", "studioMemberMapper", false),
    COMPETITION("competition", "studioCompetitionMapper", false),
    AWARD("award", "studioResearchMapper", false),
    PLATFORM("platform", "studioPlatformMapper", false);
    private final String key;
    private final String mapperName;
    private final boolean singleton;
    StudioModule(String key, String mapperName, boolean singleton) {
        this.key = key; this.mapperName = mapperName; this.singleton = singleton;
    }
    public String getKey() { return key; }
    public String getMapperName() { return mapperName; }
    public boolean isSingleton() { return singleton; }
}
