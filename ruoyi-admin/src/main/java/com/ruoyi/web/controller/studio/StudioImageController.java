package com.ruoyi.web.controller.studio;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.impl.StudioImageService;
/** 图片上传与取消表单清理接口。 */
@RestController
@RequestMapping("/system/studio/images")
public class StudioImageController extends BaseController {
    @Autowired private StudioImageService images;
    @PreAuthorize("@ss.hasAnyPermi('studio:site:edit,studio:project:add,studio:project:edit,studio:team:add,studio:team:edit,studio:competition:add,studio:competition:edit')")
    @PostMapping("/upload")
    public AjaxResult upload(MultipartFile file, @RequestParam(value = "module", required = false) String module) throws Exception {
        String url = images.upload(file, getUserId(), module);
        AjaxResult result = success();
        result.put("fileName", url);
        result.put("url", url);
        return result;
    }
    @PreAuthorize("@ss.hasPermi('studio:site:edit')")
    @PostMapping("/upload-icon")
    public AjaxResult uploadIcon(MultipartFile file) throws Exception {
        String url = images.uploadIcon(file, getUserId());
        AjaxResult result = success();
        result.put("fileName", url);
        result.put("url", url);
        return result;
    }
    @PreAuthorize("@ss.hasAnyPermi('studio:site:edit,studio:project:add,studio:project:edit,studio:team:add,studio:team:edit,studio:competition:add,studio:competition:edit')")
    @PostMapping("/discard")
    public AjaxResult discard(@RequestBody List<String> resources) {
        return success(images.discard(resources, getUserId()));
    }
}
