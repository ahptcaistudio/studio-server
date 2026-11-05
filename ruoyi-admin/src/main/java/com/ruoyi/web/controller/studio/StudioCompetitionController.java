package com.ruoyi.web.controller.studio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.studio.*;
import com.ruoyi.system.service.impl.StudioModuleService;
/** 竞赛记录，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/competition")
public class StudioCompetitionController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:competition:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioCompetition>get(StudioModule.COMPETITION, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:competition:edit')")
    @Log(title = "竞赛记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioCompetition record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.COMPETITION, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:competition:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudioCompetition filter) {
        startPage();
        return getDataTable(service.list(StudioModule.COMPETITION, filter));
    }
    @PreAuthorize("@ss.hasPermi('studio:competition:add')")
    @Log(title = "竞赛记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult insert(@Validated @RequestBody StudioCompetition record) {
        record.setCreateBy(getUsername());
        return toAjax(service.insert(StudioModule.COMPETITION, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:competition:remove')")
    @Log(title = "竞赛记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult delete(@PathVariable Long[] ids) {
        return toAjax(service.delete(StudioModule.COMPETITION, ids));
    }
}
