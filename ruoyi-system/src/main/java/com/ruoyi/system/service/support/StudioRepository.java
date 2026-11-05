package com.ruoyi.system.service.support;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.studio.StudioRecord;
/** 仅共享 CRUD 签名，每个模块独立实体、Mapper、SQL 与物理表。 */
public interface StudioRepository<T extends StudioRecord> {
    T selectById(Long id);
    List<T> selectList(T filter);
    int insert(T record);
    int update(T record);
    int deleteByIds(@Param("ids") Long[] ids);
}
