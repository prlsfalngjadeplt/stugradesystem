package com.gradesystem.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.gradesystem.system.domain.StudentScores;

/**
 * 成绩Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
public interface StudentScoresMapper 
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
     * 删除成绩
     * 
     * @param id 成绩主键
     * @return 结果
     */
    public int deleteStudentScoresById(Long id);

    /**
     * 批量删除成绩
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteStudentScoresByIds(Long[] ids);

    /**
     * 根据学生ID、课程和学期查询成绩
     * 
     * @param studentId 学生ID
     * @param subject 课程名称
     * @param semester 学期
     * @return 成绩
     */
    public StudentScores selectStudentScoresByStudentIdAndSubjectAndSemester(@Param("studentId") Long studentId, @Param("subject") String subject, @Param("semester") String semester);
}
