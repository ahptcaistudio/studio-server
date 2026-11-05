package com.ruoyi.system.domain.studio;
import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.*;
import com.ruoyi.common.xss.Xss;
/** 教研成果，对应独立表 studio_research。 */
public class StudioResearch extends StudioOrderedRecord {
    private String title;
    @Xss(message = "成果名称不能包含脚本字符")
    @Size(max = 200, message = "成果名称不能超过200个字符")
    @NotBlank(message = "成果名称不能为空")
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    private String category;
    @Xss(message = "成果类型不能包含脚本字符")
    @Size(max = 100, message = "成果类型不能超过100个字符")
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    private String description;
    @Xss(message = "成果介绍不能包含脚本字符")
    @Size(max = 2000, message = "成果介绍不能超过2000个字符")
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
