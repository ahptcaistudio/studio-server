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
/** 平台设施，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/platform")
public class StudioPlatformController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:platform:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioPlatform>get(StudioModule.PLATFORM, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:platform:edit')")
    @Log(title = "平台设施", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioPlatform record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.PLATFORM, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:platform:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudioPlatform filter) {
        startPage();
        return getDataTable(service.list(StudioModule.PLATFORM, filter));
    }
    @PreAuthorize("@ss.hasPermi('studio:platform:add')")
    @Log(title = "平台设施", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult insert(@Validated @RequestBody StudioPlatform record) {
        record.setCreateBy(getUsername());
        return toAjax(service.insert(StudioModule.PLATFORM, record));
    }
    @PreAuthorize("@ss.hasPermi('studio:platform:remove')")
    @Log(title = "平台设施", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult delete(@PathVariable Long[] ids) {
        return toAjax(service.delete(StudioModule.PLATFORM, ids));
    }
}
