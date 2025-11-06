package com.gradesystem.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.gradesystem.common.annotation.Log;
import com.gradesystem.common.core.controller.BaseController;
import com.gradesystem.common.core.domain.AjaxResult;
import com.gradesystem.common.enums.BusinessType;
import com.gradesystem.system.domain.StudentQueryPeriod;
import com.gradesystem.system.service.IStudentQueryPeriodService;
import com.gradesystem.common.utils.poi.ExcelUtil;
import com.gradesystem.common.core.page.TableDataInfo;

/**
 * 成绩查询期限Controller
 *
 * @author ruoyi
 * @date 2025-10-26
 */
@RestController
@RequestMapping("/system/period")
public class StudentQueryPeriodController extends BaseController
{
    @Autowired
    private IStudentQueryPeriodService studentQueryPeriodService;

    /**
     * 查询成绩查询期限列表
     */
    @PreAuthorize("@ss.hasPermi('system:period:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudentQueryPeriod studentQueryPeriod)
    {
        startPage();
        List<StudentQueryPeriod> list = studentQueryPeriodService.selectStudentQueryPeriodList(studentQueryPeriod);
        return getDataTable(list);
    }

    /**
     * 导出成绩查询期限列表
     */
    @PreAuthorize("@ss.hasPermi('system:period:export')")
    @Log(title = "成绩查询期限", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, StudentQueryPeriod studentQueryPeriod)
    {
        List<StudentQueryPeriod> list = studentQueryPeriodService.selectStudentQueryPeriodList(studentQueryPeriod);
        ExcelUtil<StudentQueryPeriod> util = new ExcelUtil<StudentQueryPeriod>(StudentQueryPeriod.class);
        util.exportExcel(response, list, "成绩查询期限数据");
    }

    /**
     * 获取成绩查询期限详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:period:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(studentQueryPeriodService.selectStudentQueryPeriodById(id));
    }

    /**
     * 新增成绩查询期限
     */
    @PreAuthorize("@ss.hasPermi('system:period:add')")
    @Log(title = "成绩查询期限", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody StudentQueryPeriod studentQueryPeriod)
    {
        return toAjax(studentQueryPeriodService.insertStudentQueryPeriod(studentQueryPeriod));
    }

    /**
     * 修改成绩查询期限
     */
    @PreAuthorize("@ss.hasPermi('system:period:edit')")
    @Log(title = "成绩查询期限", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody StudentQueryPeriod studentQueryPeriod)
    {
        return toAjax(studentQueryPeriodService.updateStudentQueryPeriod(studentQueryPeriod));
    }

    /**
     * 删除成绩查询期限
     */
    @PreAuthorize("@ss.hasPermi('system:period:remove')")
    @Log(title = "成绩查询期限", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(studentQueryPeriodService.deleteStudentQueryPeriodByIds(ids));
    }
}
