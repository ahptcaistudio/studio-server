package com.ruoyi.system.domain.studio;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
/** 多条内容的展示排序。固定配置不需要排序字段。 */
public abstract class StudioOrderedRecord extends StudioRecord {
    private Integer sortNum = 0;
    @Min(value = 0, message = "排序不能小于0")
    @Max(value = 9999, message = "排序不能超过9999")
    public Integer getSortNum() { return sortNum; }
    public void setSortNum(Integer sortNum) { this.sortNum = sortNum; }
}
