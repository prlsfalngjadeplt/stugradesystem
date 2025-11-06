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
import org.springframework.web.multipart.MultipartFile;
import com.gradesystem.common.annotation.Log;
import com.gradesystem.common.core.controller.BaseController;
import com.gradesystem.common.core.domain.AjaxResult;
import com.gradesystem.common.core.domain.entity.SysUser;
import com.gradesystem.common.enums.BusinessType;
import com.gradesystem.common.utils.SecurityUtils;
import com.gradesystem.system.domain.StudentScores;
import com.gradesystem.system.domain.StudentInfo;
import com.gradesystem.system.domain.StudentQueryPeriod;
import com.gradesystem.system.service.IStudentScoresService;
import com.gradesystem.system.service.IStudentInfoService;
import com.gradesystem.system.service.IStudentQueryPeriodService;
import com.gradesystem.system.service.ISysUserService;
import com.gradesystem.common.utils.poi.ExcelUtil;
import com.gradesystem.common.core.page.TableDataInfo;

/**
 * 成绩Controller
 *
 * @author ruoyi
 * @date 2025-10-26
 */
@RestController
@RequestMapping("/system/scores")
public class StudentScoresController extends BaseController
{
    @Autowired
    private IStudentScoresService studentScoresService;

    @Autowired
    private IStudentInfoService studentInfoService;

    @Autowired
    private IStudentQueryPeriodService studentQueryPeriodService;

    @Autowired
    private ISysUserService userService;

    /**
     * 查询成绩列表
     */
    @PreAuthorize("@ss.hasPermi('system:scores:list')")
    @GetMapping("/list")
    public TableDataInfo list(StudentScores studentScores)
    {
        // 判断是否为学生角色，如果是学生，只查询自己的成绩
        Long userId = SecurityUtils.getUserId();
        SysUser user = userService.selectUserById(userId);
        boolean isStudent = user.getRoles().stream().anyMatch(role -> role.getRoleId().equals(101L));

        if (isStudent) {
            // 学生只能查看自己的成绩
            StudentInfo queryStudent = new StudentInfo();
            queryStudent.setUserId(userId);
            List<StudentInfo> studentList = studentInfoService.selectStudentInfoList(queryStudent);
            if (!studentList.isEmpty()) {
                Long studentId = studentList.get(0).getId();
                studentScores.setStudentId(studentId);
            }
        } else {
            // 如果不是学生角色，需要处理学生姓名查询
            if (studentScores.getStudentName() != null && !studentScores.getStudentName().isEmpty()) {
                // 根据学生姓名查询学生ID列表
                StudentInfo queryStudent = new StudentInfo();
                queryStudent.setName(studentScores.getStudentName());
                List<StudentInfo> studentList = studentInfoService.selectStudentInfoList(queryStudent);
                if (!studentList.isEmpty()) {
                    // 将学生姓名字段清除，使用学生ID列表进行查询
                    studentScores.setStudentName(null);
                    // 注意：这里需要在Mapper中添加按学生ID列表查询的方法
                    // 暂时保留姓名字段，让后续逻辑处理
                } else {
                    // 如果没有找到对应的学生，返回空结果
                    studentScores.setStudentId(-1L);
                }
            }
        }

        startPage();
        List<StudentScores> list = studentScoresService.selectStudentScoresList(studentScores);

        // 填充学生姓名和学号
        for (StudentScores score : list) {
            if (score.getStudentId() != null) {
                StudentInfo studentInfo = studentInfoService.selectStudentInfoById(score.getStudentId());
                if (studentInfo != null) {
                    score.setStudentName(studentInfo.getName());
                    score.setStudentNumber(studentInfo.getStudentNumber());
                }
            }
        }

        // 如果有学生姓名查询条件，进行二次过滤
        if (studentScores.getStudentName() != null && !studentScores.getStudentName().isEmpty() && !isStudent) {
            final String studentName = studentScores.getStudentName();
            list = list.stream()
                .filter(score -> score.getStudentName() != null &&
                        score.getStudentName().contains(studentName))
                .collect(java.util.stream.Collectors.toList());
        }

        // 如果有学生学号查询条件，进行二次过滤
        if (studentScores.getStudentNumber() != null && !studentScores.getStudentNumber().isEmpty() && !isStudent) {
            final String studentNumber = studentScores.getStudentNumber();
            list = list.stream()
                .filter(score -> score.getStudentNumber() != null &&
                        score.getStudentNumber().contains(studentNumber))
                .collect(java.util.stream.Collectors.toList());
        }

        return getDataTable(list);
    }

    /**
     * 导出成绩列表
     */
    @PreAuthorize("@ss.hasPermi('system:scores:export')")
    @Log(title = "成绩", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, StudentScores studentScores)
    {
        List<StudentScores> list = studentScoresService.selectStudentScoresList(studentScores);

        // 填充学生姓名和学号
        for (StudentScores score : list) {
            if (score.getStudentId() != null) {
                StudentInfo studentInfo = studentInfoService.selectStudentInfoById(score.getStudentId());
                if (studentInfo != null) {
                    score.setStudentName(studentInfo.getName());
                    score.setStudentNumber(studentInfo.getStudentNumber());
                }
            }
        }

        ExcelUtil<StudentScores> util = new ExcelUtil<StudentScores>(StudentScores.class);
        util.exportExcel(response, list, "成绩数据");
    }

    /**
     * 导入成绩数据
     */
    @PreAuthorize("@ss.hasPermi('system:scores:import')")
    @Log(title = "成绩", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<StudentScores> util = new ExcelUtil<StudentScores>(StudentScores.class);
        List<StudentScores> scoresList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = studentScoresService.importScores(scoresList, updateSupport, operName);
        return success(message);
    }

    /**
     * 下载成绩导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<StudentScores> util = new ExcelUtil<StudentScores>(StudentScores.class);
        util.importTemplateExcel(response, "成绩数据");
    }

    /**
     * 获取成绩详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:scores:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(studentScoresService.selectStudentScoresById(id));
    }

    /**
     * 新增成绩
     */
    @PreAuthorize("@ss.hasPermi('system:scores:add')")
    @Log(title = "成绩", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody StudentScores studentScores)
    {
        return toAjax(studentScoresService.insertStudentScores(studentScores));
    }

    /**
     * 修改成绩
     */
    @PreAuthorize("@ss.hasPermi('system:scores:edit')")
    @Log(title = "成绩", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody StudentScores studentScores)
    {
        return toAjax(studentScoresService.updateStudentScores(studentScores));
    }

    /**
     * 删除成绩
     */
    @PreAuthorize("@ss.hasPermi('system:scores:remove')")
    @Log(title = "成绩", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(studentScoresService.deleteStudentScoresByIds(ids));
    }

    /**
     * 检查当前时间是否在查询开放期限内
     */
    @GetMapping("/checkQueryPeriod")
    public AjaxResult checkQueryPeriod()
    {
        try {
            // 获取当前时间（小时，0-23）
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            int currentHour = calendar.get(java.util.Calendar.HOUR_OF_DAY);

            // 查询查询期限设置
            List<StudentQueryPeriod> periodList = studentQueryPeriodService.selectStudentQueryPeriodList(new StudentQueryPeriod());

            if (periodList.isEmpty()) {
                // 如果没有设置查询期限，默认不允许查询
                return success(false);
            }

            // 检查当前时间是否在任何一个查询时段内
            for (StudentQueryPeriod period : periodList) {
                if (period.getStartTime() != null && period.getEndTime() != null) {
                    if (currentHour >= period.getStartTime() && currentHour <= period.getEndTime()) {
                        return success(true);
                    }
                }
            }

            return success(false);
        } catch (Exception e) {
            // 发生异常时，为了安全起见，不允许查询
            return success(false);
        }
    }

    /**
     * 获取查询期限时间范围
     */
    @GetMapping("/getQueryPeriodRange")
    public AjaxResult getQueryPeriodRange()
    {
        try {
            // 查询查询期限设置
            List<StudentQueryPeriod> periodList = studentQueryPeriodService.selectStudentQueryPeriodList(new StudentQueryPeriod());

            if (periodList.isEmpty()) {
                return AjaxResult.success("未设置查询期限");
            }

            // 构建时间范围字符串
            StringBuilder rangeBuilder = new StringBuilder();
            for (int i = 0; i < periodList.size(); i++) {
                StudentQueryPeriod period = periodList.get(i);
                if (period.getStartTime() != null && period.getEndTime() != null) {
                    if (i > 0) {
                        rangeBuilder.append("，");
                    }
                    rangeBuilder.append(String.format("%d:00 - %d:00", period.getStartTime(), period.getEndTime() + 1));
                }
            }

            return AjaxResult.success("查询成功",rangeBuilder.toString());
        } catch (Exception e) {
            return AjaxResult.success("获取查询期限失败");
        }
    }
}

