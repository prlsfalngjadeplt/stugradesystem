package com.gradesystem.system.service;

import java.util.List;
import com.gradesystem.system.domain.StudentScores;

/**
 * 成绩Service接口
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
public interface IStudentScoresService 
{
    /**
     * 查询成绩
     * 
     * @param id 成绩主键
     * @return 成绩
     */
    public StudentScores selectStudentScoresById(Long id);

    /**
     * 查询成绩列表
     * 
     * @param studentScores 成绩
     * @return 成绩集合
     */
    public List<StudentScores> selectStudentScoresList(StudentScores studentScores);

    /**
     * 新增成绩
     * 
     * @param studentScores 成绩
     * @return 结果
     */
    public int insertStudentScores(StudentScores studentScores);

    /**
     * 修改成绩
     * 
     * @param studentScores 成绩
     * @return 结果
     */
    public int updateStudentScores(StudentScores studentScores);

    /**
     * 批量删除成绩
     * 
     * @param ids 需要删除的成绩主键集合
     * @return 结果
     */
    public int deleteStudentScoresByIds(Long[] ids);

    /**
     * 删除成绩信息
     * 
     * @param id 成绩主键
     * @return 结果
     */
    public int deleteStudentScoresById(Long id);

    /**
     * 导入成绩数据
     * 
     * @param scoresList 成绩数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importScores(List<StudentScores> scoresList, Boolean isUpdateSupport, String operName);
}
