package com.gradesystem.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.gradesystem.common.exception.ServiceException;
import com.gradesystem.common.utils.StringUtils;
import com.gradesystem.system.mapper.StudentScoresMapper;
import com.gradesystem.system.mapper.StudentInfoMapper;
import com.gradesystem.system.domain.StudentScores;
import com.gradesystem.system.domain.StudentInfo;
import com.gradesystem.system.service.IStudentScoresService;

/**
 * 成绩Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
@Service
public class StudentScoresServiceImpl implements IStudentScoresService 
{
    @Autowired
    private StudentScoresMapper studentScoresMapper;

    @Autowired
    private StudentInfoMapper studentInfoMapper;

    /**
     * 查询成绩
     * 
     * @param id 成绩主键
     * @return 成绩
     */
    @Override
    public StudentScores selectStudentScoresById(Long id)
    {
        return studentScoresMapper.selectStudentScoresById(id);
    }

    /**
     * 查询成绩列表
     * 
     * @param studentScores 成绩
     * @return 成绩
     */
    @Override
    public List<StudentScores> selectStudentScoresList(StudentScores studentScores)
    {
        return studentScoresMapper.selectStudentScoresList(studentScores);
    }

    /**
     * 新增成绩
     * 
     * @param studentScores 成绩
     * @return 结果
     */
    @Override
    public int insertStudentScores(StudentScores studentScores)
    {
        return studentScoresMapper.insertStudentScores(studentScores);
    }

    /**
     * 修改成绩
     * 
     * @param studentScores 成绩
     * @return 结果
     */
    @Override
    public int updateStudentScores(StudentScores studentScores)
    {
        return studentScoresMapper.updateStudentScores(studentScores);
    }

    /**
     * 批量删除成绩
     * 
     * @param ids 需要删除的成绩主键
     * @return 结果
     */
    @Override
    public int deleteStudentScoresByIds(Long[] ids)
    {
        return studentScoresMapper.deleteStudentScoresByIds(ids);
    }

    /**
     * 删除成绩信息
     * 
     * @param id 成绩主键
     * @return 结果
     */
    @Override
    public int deleteStudentScoresById(Long id)
    {
        return studentScoresMapper.deleteStudentScoresById(id);
    }

    /**
     * 导入成绩数据
     * 
     * @param scoresList 成绩数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importScores(List<StudentScores> scoresList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(scoresList) || scoresList.size() == 0)
        {
            throw new ServiceException("导入成绩数据不能为空！请检查Excel文件格式是否正确，确保文件包含数据行。");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (StudentScores scores : scoresList)
        {
            try
            {
                // 根据学号或姓名查询学生ID
                Long studentId = null;
                StudentInfo queryStudent = new StudentInfo();
                
                // 优先使用学号查询
                if (StringUtils.isNotEmpty(scores.getStudentNumber())) {
                    queryStudent.setStudentNumber(scores.getStudentNumber());
                } else if (StringUtils.isNotEmpty(scores.getStudentName())) {
                    // 如果没有学号，使用姓名查询
                    queryStudent.setName(scores.getStudentName());
                } else {
                    throw new Exception("学生姓名和学号不能同时为空，请至少填写其中一项");
                }
                
                List<StudentInfo> studentList = studentInfoMapper.selectStudentInfoList(queryStudent);
                if (!studentList.isEmpty()) {
                    studentId = studentList.get(0).getId();
                    scores.setStudentId(studentId);
                } else {
                    String errorMsg = StringUtils.isNotEmpty(scores.getStudentNumber()) ? 
                        "学号 " + scores.getStudentNumber() + " 对应的学生不存在，请检查学号是否正确" : 
                        "姓名 " + scores.getStudentName() + " 对应的学生不存在，请检查姓名是否正确";
                    throw new Exception(errorMsg);
                }
                
                // 验证是否存在这个成绩记录（根据学生ID、课程和学期判断）
                StudentScores existingScores = studentScoresMapper.selectStudentScoresByStudentIdAndSubjectAndSemester(
                    studentId, scores.getSubject(), scores.getSemester());
                if (StringUtils.isNull(existingScores))
                {
                    // 新增成绩
                    scores.setStudentId(studentId);
                    scores.setCreateBy(operName);
                    studentScoresMapper.insertStudentScores(scores);
                    successNum++;
                    String studentInfo = StringUtils.isNotEmpty(scores.getStudentNumber()) ? 
                        "学号 " + scores.getStudentNumber() : "姓名 " + scores.getStudentName();
                    successMsg.append("<br/>" + successNum + "、学生 " + studentInfo + 
                        " 课程 " + scores.getSubject() + " 学期 " + scores.getSemester() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    // 更新成绩
                    scores.setId(existingScores.getId());
                    scores.setStudentId(studentId);
                    scores.setUpdateBy(operName);
                    studentScoresMapper.updateStudentScores(scores);
                    successNum++;
                    String studentInfo = StringUtils.isNotEmpty(scores.getStudentNumber()) ? 
                        "学号 " + scores.getStudentNumber() : "姓名 " + scores.getStudentName();
                    successMsg.append("<br/>" + successNum + "、学生 " + studentInfo + 
                        " 课程 " + scores.getSubject() + " 学期 " + scores.getSemester() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    String studentInfo = StringUtils.isNotEmpty(scores.getStudentNumber()) ? 
                        "学号 " + scores.getStudentNumber() : "姓名 " + scores.getStudentName();
                    failureMsg.append("<br/>" + failureNum + "、学生 " + studentInfo + 
                        " 课程 " + scores.getSubject() + " 学期 " + scores.getSemester() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String studentInfo = "";
                if (StringUtils.isNotEmpty(scores.getStudentNumber())) {
                    studentInfo = "学号 " + scores.getStudentNumber();
                } else if (StringUtils.isNotEmpty(scores.getStudentName())) {
                    studentInfo = "姓名 " + scores.getStudentName();
                } else {
                    studentInfo = "未知学生";
                }
                
                String msg = "<br/>" + failureNum + "、学生 " + studentInfo + 
                    " 课程 " + scores.getSubject() + " 学期 " + scores.getSemester() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据导入失败，错误详情如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }
}
