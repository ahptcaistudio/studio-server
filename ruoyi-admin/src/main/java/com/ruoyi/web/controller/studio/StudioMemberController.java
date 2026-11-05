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
/** 团队成员，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/team")
public class StudioMemberController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:team:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioMember>get(StudioModule.TEAM, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:team:edit')")
    @Log(title = "团队成员", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioMember record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.TEAM, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:team:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudioMember filter) {
        startPage();
        return getDataTable(service.list(StudioModule.TEAM, filter));
    }
    @PreAuthorize("@ss.hasPermi('studio:team:add')")
    @Log(title = "团队成员", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult insert(@Validated @RequestBody StudioMember record) {
        record.setCreateBy(getUsername());
        return toAjax(service.insert(StudioModule.TEAM, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:team:remove')")
    @Log(title = "团队成员", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult delete(@PathVariable Long[] ids) {
        return toAjax(service.delete(StudioModule.TEAM, ids));
    }
}
