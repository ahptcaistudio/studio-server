package com.ruoyi.system.service.impl;

import java.util.*;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.studio.*;
import com.ruoyi.system.service.support.StudioRepository;

/** 独立表的通用维护流程，仅共享校验和图片生命周期，不共享业务实体。 */
@Service
public class StudioModuleService {
    private final Map<String, StudioRepository<?>> mappers;
    private final StudioImageService images;
    public StudioModuleService(Map<String, StudioRepository<?>> mappers, StudioImageService images) {
        this.mappers = mappers; this.images = images;
    }
    @SuppressWarnings("unchecked")
    private <T extends StudioRecord> StudioRepository<T> mapper(StudioModule module) {
        StudioRepository<?> mapper = mappers.get(module.getMapperName());
        if (mapper == null) throw new ServiceException("工作室模块尚未初始化");
        return (StudioRepository<T>) mapper;
    }
    public <T extends StudioRecord> List<T> list(StudioModule module, T filter) {
        return this.<T>mapper(module).selectList(filter);
    }
    public <T extends StudioRecord> T get(StudioModule module, Long id) {
        if (id == null || id < 1 || (module.isSingleton() && id != 1L))
            throw new ServiceException("记录编号不合法");
        T record = this.<T>mapper(module).selectById(id);
        if (record == null) throw new ServiceException("工作室记录不存在");
        return record;
    }
    private void normalize(StudioModule module, StudioRecord record) {
        if (record.getStatus() == null || record.getStatus().isBlank()) record.setStatus("0");
        if (!Set.of("0", "1").contains(record.getStatus())) throw new ServiceException("展示状态不合法");
        if (module == StudioModule.SITE) record.setStatus("0");
        if (record instanceof StudioOrderedRecord ordered && ordered.getSortNum() == null) ordered.setSortNum(0);
    }
    public <T extends StudioRecord> int insert(StudioModule module, T record) {
        if (module.isSingleton()) throw new ServiceException("固定配置不能新增");
        normalize(module, record);
        // 新记录编号由数据库生成，不能由请求指定。
        record.setId(null);
        if (record.getCreateBy() == null) record.setCreateBy("");
        synchronized (images) {
            images.validateImages(record.imageResources());
            return this.<T>mapper(module).insert(record);
        }
    }
    public <T extends StudioRecord> int update(StudioModule module, T record) {
        normalize(module, record);
        synchronized (images) {
            T previous = get(module, record.getId());
            images.validateImages(record.imageResources());
            int count = this.<T>mapper(module).update(record);
            if (count > 0) images.deleteUnused(previous.imageResources());
            return count;
        }
    }
    public int delete(StudioModule module, Long[] ids) {
        if (module.isSingleton()) throw new ServiceException("固定配置不能删除");
        if (ids == null || ids.length == 0 || ids.length > 100) throw new ServiceException("删除参数不合法");
        synchronized (images) {
            Set<String> resources = new HashSet<>();
            for (Long id : ids) resources.addAll(this.<StudioRecord>get(module, id).imageResources());
            int count = mapper(module).deleteByIds(ids);
            if (count > 0) images.deleteUnused(resources);
            return count;
        }
    }
}
