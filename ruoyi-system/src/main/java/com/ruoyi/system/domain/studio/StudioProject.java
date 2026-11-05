package com.ruoyi.system.domain.studio;
import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.*;
import com.ruoyi.common.xss.Xss;
/** 企业项目，对应独立表 studio_project。 */
public class StudioProject extends StudioRecord {
    private String title;
    @Xss(message = "项目标题不能包含脚本字符")
    @Size(max = 200, message = "项目标题不能超过200个字符")
    @NotBlank(message = "项目标题不能为空")
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    private String englishName;
    @Xss(message = "项目英文名称不能包含脚本字符")
    @Size(max = 200, message = "项目英文名称不能超过200个字符")
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    private String label;
    @Xss(message = "项目标签不能包含脚本字符")
    @Size(max = 100, message = "项目标签不能超过100个字符")
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    private String description;
    @Xss(message = "项目介绍与合作理念不能包含脚本字符")
    @Size(max = 2000, message = "项目介绍与合作理念不能超过2000个字符")
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    private String detailOneLabel;
    @Xss(message = "详情一标签不能包含脚本字符")
    @Size(max = 50, message = "详情一标签不能超过50个字符")
    public String getDetailOneLabel() { return detailOneLabel; }
    public void setDetailOneLabel(String detailOneLabel) { this.detailOneLabel = detailOneLabel; }
    private String detailOneValue;
    @Xss(message = "详情一内容不能包含脚本字符")
    @Size(max = 200, message = "详情一内容不能超过200个字符")
    public String getDetailOneValue() { return detailOneValue; }
    public void setDetailOneValue(String detailOneValue) { this.detailOneValue = detailOneValue; }
    private String detailTwoLabel;
    @Xss(message = "详情二标签不能包含脚本字符")
    @Size(max = 50, message = "详情二标签不能超过50个字符")
    public String getDetailTwoLabel() { return detailTwoLabel; }
    public void setDetailTwoLabel(String detailTwoLabel) { this.detailTwoLabel = detailTwoLabel; }
    private String detailTwoValue;
    @Xss(message = "详情二内容不能包含脚本字符")
    @Size(max = 200, message = "详情二内容不能超过200个字符")
    public String getDetailTwoValue() { return detailTwoValue; }
    public void setDetailTwoValue(String detailTwoValue) { this.detailTwoValue = detailTwoValue; }
    private String imageUrl;
    @Xss(message = "项目图片地址不能包含脚本字符")
    @Size(max = 500, message = "项目图片地址不能超过500个字符")
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    private String imageAlt;
    @Xss(message = "项目图片说明不能包含脚本字符")
    @Size(max = 200, message = "项目图片说明不能超过200个字符")
    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }
    @Override public Collection<String> imageResources() { return Arrays.asList(imageUrl); }
}
