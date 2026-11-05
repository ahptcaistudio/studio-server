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
/** 基础设置，独立权限、参数实体及数据库表。 */
@RestController
@RequestMapping("/system/studio/site")
public class StudioSiteController extends BaseController {
    @Autowired private StudioModuleService service;
    @PreAuthorize("@ss.hasPermi('studio:site:query')")
    @GetMapping("/{id}")
    public AjaxResult get(@PathVariable Long id) {
        return success(service.<StudioSite>get(StudioModule.SITE, id));
    }
    @PreAuthorize("@ss.hasPermi('studio:site:edit')")
    @Log(title = "基础设置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult update(@Validated @RequestBody StudioSite record) {
        record.setUpdateBy(getUsername());
        return toAjax(service.update(StudioModule.SITE, record));
    }
}
