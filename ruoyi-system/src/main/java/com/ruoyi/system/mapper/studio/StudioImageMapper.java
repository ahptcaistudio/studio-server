package com.ruoyi.system.mapper.studio;
/** 全部独立业务表的图片引用检查，包括隐藏内容和用户头像。 */
public interface StudioImageMapper {
    int countImageReferences(String resource);
}
