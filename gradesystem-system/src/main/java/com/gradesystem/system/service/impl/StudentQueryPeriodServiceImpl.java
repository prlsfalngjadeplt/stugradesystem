package com.gradesystem.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.gradesystem.system.mapper.StudentQueryPeriodMapper;
import com.gradesystem.system.domain.StudentQueryPeriod;
import com.gradesystem.system.service.IStudentQueryPeriodService;

/**
 * 成绩查询期限Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
@Service
public class StudentQueryPeriodServiceImpl implements IStudentQueryPeriodService 
{
    @Autowired
    private StudentQueryPeriodMapper studentQueryPeriodMapper;

    /**
     * 查询成绩查询期限
     * 
     * @param id 成绩查询期限主键
     * @return 成绩查询期限
     */
    @Override
    public StudentQueryPeriod selectStudentQueryPeriodById(Long id)
    {
        return studentQueryPeriodMapper.selectStudentQueryPeriodById(id);
    }

    /**
     * 查询成绩查询期限列表
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 成绩查询期限
     */
    @Override
    public List<StudentQueryPeriod> selectStudentQueryPeriodList(StudentQueryPeriod studentQueryPeriod)
    {
        return studentQueryPeriodMapper.selectStudentQueryPeriodList(studentQueryPeriod);
    }

    /**
     * 新增成绩查询期限
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 结果
     */
    @Override
    public int insertStudentQueryPeriod(StudentQueryPeriod studentQueryPeriod)
    {
        return studentQueryPeriodMapper.insertStudentQueryPeriod(studentQueryPeriod);
    }

    /**
     * 修改成绩查询期限
     * 
     * @param studentQueryPeriod 成绩查询期限
     * @return 结果
     */
    @Override
    public int updateStudentQueryPeriod(StudentQueryPeriod studentQueryPeriod)
    {
        return studentQueryPeriodMapper.updateStudentQueryPeriod(studentQueryPeriod);
    }

    /**
     * 批量删除成绩查询期限
     * 
     * @param ids 需要删除的成绩查询期限主键
     * @return 结果
     */
    @Override
    public int deleteStudentQueryPeriodByIds(Long[] ids)
    {
        return studentQueryPeriodMapper.deleteStudentQueryPeriodByIds(ids);
    }

    /**
     * 删除成绩查询期限信息
     * 
     * @param id 成绩查询期限主键
     * @return 结果
     */
    @Override
    public int deleteStudentQueryPeriodById(Long id)
    {
        return studentQueryPeriodMapper.deleteStudentQueryPeriodById(id);
    }
}
