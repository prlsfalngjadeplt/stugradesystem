package com.gradesystem.system.service;

import java.util.List;
import com.gradesystem.system.domain.StudentInfo;

/**
 * 学生Service接口
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
public interface IStudentInfoService 
{
    /**
     * 查询学生
     * 
     * @param id 学生主键
     * @return 学生
     */
    public StudentInfo selectStudentInfoById(Long id);

    /**
     * 查询学生列表
     * 
     * @param studentInfo 学生
     * @return 学生集合
     */
    public List<StudentInfo> selectStudentInfoList(StudentInfo studentInfo);

    /**
     * 新增学生
     * 
     * @param studentInfo 学生
     * @return 结果
     */
    public int insertStudentInfo(StudentInfo studentInfo);

    /**
     * 修改学生
     * 
     * @param studentInfo 学生
     * @return 结果
     */
    public int updateStudentInfo(StudentInfo studentInfo);

    /**
     * 批量删除学生
     * 
     * @param ids 需要删除的学生主键集合
     * @return 结果
     */
    public int deleteStudentInfoByIds(Long[] ids);

    /**
     * 删除学生信息
     * 
     * @param id 学生主键
     * @return 结果
     */
    public int deleteStudentInfoById(Long id);
}
