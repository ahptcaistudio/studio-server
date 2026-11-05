package com.ruoyi.system.domain.studio;
import java.util.Arrays;
import java.util.Collection;
import jakarta.validation.constraints.*;
import com.ruoyi.common.xss.Xss;
/** 团队成员，对应独立表 studio_member。 */
public class StudioMember extends StudioOrderedRecord {
    private String name;
    @Xss(message = "成员姓名不能包含脚本字符")
    @Size(max = 200, message = "成员姓名不能超过200个字符")
    @NotBlank(message = "成员姓名不能为空")
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    private String role;
    @Xss(message = "成员角色不能包含脚本字符")
    @Size(max = 200, message = "成员角色不能超过200个字符")
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    private String teamGroup;
    @Xss(message = "团队分组不能包含脚本字符")
    @Size(max = 20, message = "团队分组不能超过20个字符")
    @NotBlank(message = "团队分组不能为空")
    @Pattern(regexp = "teacher|student", message = "团队分组只能是教师或学生")
    public String getTeamGroup() { return teamGroup; }
    public void setTeamGroup(String teamGroup) { this.teamGroup = teamGroup; }
    private String focus;
    @Xss(message = "研究方向不能包含脚本字符")
    @Size(max = 500, message = "研究方向不能超过500个字符")
    public String getFocus() { return focus; }
    public void setFocus(String focus) { this.focus = focus; }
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
