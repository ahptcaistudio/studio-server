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
/** 企业合作，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/project")
public class StudioProjectController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:project:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioProject>get(StudioModule.PROJECT, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:project:edit')")
    @Log(title = "企业合作", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioProject record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.PROJECT, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:project:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudioProject filter) {
        startPage();
        return getDataTable(service.list(StudioModule.PROJECT, filter));
    }
    @PreAuthorize("@ss.hasPermi('studio:project:add')")
    @Log(title = "企业合作", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult insert(@Validated @RequestBody StudioProject record) {
        record.setCreateBy(getUsername());
        return toAjax(service.insert(StudioModule.PROJECT, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:project:remove')")
    @Log(title = "企业合作", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult delete(@PathVariable Long[] ids) {
        return toAjax(service.delete(StudioModule.PROJECT, ids));
    }
}
