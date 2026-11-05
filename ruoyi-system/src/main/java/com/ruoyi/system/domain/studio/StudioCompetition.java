package com.ruoyi.system.domain.studio;
import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.*;
import com.ruoyi.common.xss.Xss;
/** 竞赛记录，对应独立表 studio_competition。 */
public class StudioCompetition extends StudioOrderedRecord {
    private String name;
    @Xss(message = "赛事名称不能包含脚本字符")
    @Size(max = 200, message = "赛事名称不能超过200个字符")
    @NotBlank(message = "赛事名称不能为空")
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    private String dateLabel;
    @Xss(message = "时间不能包含脚本字符")
    @Size(max = 50, message = "时间不能超过50个字符")
    public String getDateLabel() { return dateLabel; }
    public void setDateLabel(String dateLabel) { this.dateLabel = dateLabel; }
    private String tier;
    @Xss(message = "赛事级别不能包含脚本字符")
    @Size(max = 100, message = "赛事级别不能超过100个字符")
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    private String resultText;
    @Xss(message = "获奖结果不能包含脚本字符")
    @Size(max = 500, message = "获奖结果不能超过500个字符")
    public String getResultText() { return resultText; }
    public void setResultText(String resultText) { this.resultText = resultText; }
    private String imageUrl;
    @Xss(message = "展示图片地址不能包含脚本字符")
    @Size(max = 500, message = "展示图片地址不能超过500个字符")
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    private String imageAlt;
    @Xss(message = "图片说明不能包含脚本字符")
    @Size(max = 200, message = "图片说明不能超过200个字符")
    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }
    @Override public Collection<String> imageResources() { return Arrays.asList(imageUrl); }
}
