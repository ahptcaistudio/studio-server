package com.ruoyi.system.domain.studio;
import java.util.Collection;
import java.util.Collections;
import jakarta.validation.constraints.Pattern;
import com.ruoyi.common.core.domain.BaseEntity;
/** 工作室记录共同的编号、状态与审计信息，不包含混用的业务字段。 */
public abstract class StudioRecord extends BaseEntity {
    private Long id;

    private String status;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    @Pattern(regexp = "[01]", message = "展示状态只能为显示或隐藏")

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Collection<String> imageResources() { return Collections.emptyList(); }
}
