package com.ruoyi.system.domain.studio;

import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.ruoyi.common.xss.Xss;

/** 企业合作资讯。 */
public class StudioProject extends StudioOrderedRecord {
    private String title;
    private String partner;
    private String dateLabel;
    private String label;
    private String description;
    private String imageUrl;
    private String imageAlt;

    @Xss(message = "资讯标题不能包含脚本字符")
    @NotBlank(message = "资讯标题不能为空")
    @Size(max = 200, message = "资讯标题不能超过200个字符")
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Xss(message = "合作单位不能包含脚本字符")
    @Size(max = 200, message = "合作单位不能超过200个字符")
    public String getPartner() { return partner; }
    public void setPartner(String partner) { this.partner = partner; }

    @Xss(message = "发布日期不能包含脚本字符")
    @Size(max = 50, message = "发布日期不能超过50个字符")
    public String getDateLabel() { return dateLabel; }
    public void setDateLabel(String dateLabel) { this.dateLabel = dateLabel; }

    @Xss(message = "资讯分类不能包含脚本字符")
    @Size(max = 100, message = "资讯分类不能超过100个字符")
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    @Xss(message = "资讯正文不能包含脚本字符")
    @Size(max = 2000, message = "资讯正文不能超过2000个字符")
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Xss(message = "合作图片地址不能包含脚本字符")
    @Size(max = 500, message = "合作图片地址不能超过500个字符")
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @Xss(message = "图片说明不能包含脚本字符")
    @Size(max = 200, message = "图片说明不能超过200个字符")
    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }

    @Override public Collection<String> imageResources() { return Arrays.asList(imageUrl); }
}
