package com.gradesystem.system.mapper;

import java.util.List;
import com.gradesystem.system.domain.StudentQueryPeriod;

/**
 * 成绩查询期限Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
public interface StudentQueryPeriodMapper 
{
    /**
     * 查询成绩查询期限
     * 
     * @param id 成绩查询期限主键
     * @return 成绩查询期限
     */
    public StudentQueryPeriod selectStudentQueryPeriodById(Long id);

    /**
     * 查询成绩查询期限列表
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 成绩查询期限集合
     */
    public List<StudentQueryPeriod> selectStudentQueryPeriodList(StudentQueryPeriod studentQueryPeriod);

    /**
     * 新增成绩查询期限
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 结果
     */
    public int insertStudentQueryPeriod(StudentQueryPeriod studentQueryPeriod);

    /**
     * 修改成绩查询期限
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 结果
     */
    public int updateStudentQueryPeriod(StudentQueryPeriod studentQueryPeriod);

    /**
     * 删除成绩查询期限
     * 
     * @param id 成绩查询期限主键
     * @return 结果
     */
    public int deleteStudentQueryPeriodById(Long id);

    /**
     * 批量删除成绩查询期限
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteStudentQueryPeriodByIds(Long[] ids);
}
