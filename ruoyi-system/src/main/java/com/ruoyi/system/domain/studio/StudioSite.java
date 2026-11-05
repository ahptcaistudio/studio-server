package com.ruoyi.system.domain.studio;
import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.*;
import com.ruoyi.common.xss.Xss;
/** 基础设置，对应独立表 studio_site。 */
public class StudioSite extends StudioRecord {
    private String schoolName;
    @Xss(message = "学校名称不能包含脚本字符")
    @Size(max = 200, message = "学校名称不能超过200个字符")
    @NotBlank(message = "学校名称不能为空")
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    private String studioName;
    @Xss(message = "工作室名称不能包含脚本字符")
    @Size(max = 200, message = "工作室名称不能超过200个字符")
    @NotBlank(message = "工作室名称不能为空")
    public String getStudioName() { return studioName; }
    public void setStudioName(String studioName) { this.studioName = studioName; }
    private String englishName;
    @Xss(message = "英文名称不能包含脚本字符")
    @Size(max = 200, message = "英文名称不能超过200个字符")
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    private String kicker;
    @Xss(message = "首屏小标题不能包含脚本字符")
    @Size(max = 200, message = "首屏小标题不能超过200个字符")
    public String getKicker() { return kicker; }
    public void setKicker(String kicker) { this.kicker = kicker; }
    private String intro;
    @Xss(message = "首屏介绍不能包含脚本字符")
    @Size(max = 2000, message = "首屏介绍不能超过2000个字符")
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    private String prompt;
    @Xss(message = "Prompt不能包含脚本字符")
    @Size(max = 500, message = "Prompt不能超过500个字符")
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    private String contextText;
    @Xss(message = "Context不能包含脚本字符")
    @Size(max = 500, message = "Context不能超过500个字符")
    public String getContextText() { return contextText; }
    public void setContextText(String contextText) { this.contextText = contextText; }
    private String outputText;
    @Xss(message = "Output不能包含脚本字符")
    @Size(max = 500, message = "Output不能超过500个字符")
    public String getOutputText() { return outputText; }
    public void setOutputText(String outputText) { this.outputText = outputText; }
    private String heroImageUrl;
    @Xss(message = "首屏图片不能包含脚本字符")
    @Size(max = 500, message = "首屏图片不能超过500个字符")
    public String getHeroImageUrl() { return heroImageUrl; }
    public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
    private String heroImageAlt;
    @Xss(message = "首屏图片说明不能包含脚本字符")
    @Size(max = 200, message = "首屏图片说明不能超过200个字符")
    public String getHeroImageAlt() { return heroImageAlt; }
    public void setHeroImageAlt(String heroImageAlt) { this.heroImageAlt = heroImageAlt; }
    private String logoUrl;
    @Xss(message = "网站图标不能包含脚本字符")
    @Size(max = 500, message = "网站图标不能超过500个字符")
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    @Override public Collection<String> imageResources() { return Arrays.asList(heroImageUrl, logoUrl); }
}
