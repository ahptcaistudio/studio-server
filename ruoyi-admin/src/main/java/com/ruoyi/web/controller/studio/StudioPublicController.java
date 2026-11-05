package com.ruoyi.web.controller.studio;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.impl.StudioPublicService;

/**
 * 人工智能工作室公开展示接口。
 */
@RestController
@RequestMapping("/front/studio")
public class StudioPublicController extends BaseController
{
    @Autowired
    private StudioPublicService studioPublicService;

    /** 读取公开展示页聚合数据。 */
    @Anonymous
    @GetMapping
    public AjaxResult getPage()
    {
        Map<String, Object> page = studioPublicService.getPage();
        return success(page);
    }
}
