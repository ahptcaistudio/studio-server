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
/** 教研成果，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/award")
public class StudioResearchController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:award:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioResearch>get(StudioModule.AWARD, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:award:edit')")
    @Log(title = "教研成果", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioResearch record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.AWARD, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:award:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudioResearch filter) {
        startPage();
        return getDataTable(service.list(StudioModule.AWARD, filter));
    }
    @PreAuthorize("@ss.hasPermi('studio:award:add')")
    @Log(title = "教研成果", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult insert(@Validated @RequestBody StudioResearch record) {
        record.setCreateBy(getUsername());
        return toAjax(service.insert(StudioModule.AWARD, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:award:remove')")
    @Log(title = "教研成果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult delete(@PathVariable Long[] ids) {
        return toAjax(service.delete(StudioModule.AWARD, ids));
    }
}
