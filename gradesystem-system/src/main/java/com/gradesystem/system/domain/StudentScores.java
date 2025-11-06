package com.gradesystem.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.gradesystem.common.annotation.Excel;
import com.gradesystem.common.core.domain.BaseEntity;

/**
 * 成绩对象 student_scores
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
public class StudentScores extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 学生ID */
    private Long studentId;

    /** 学生姓名（仅用于导入） */
    @Excel(name = "学生姓名")
    private String studentName;

    /** 学生学号 */
    @Excel(name = "学生学号")
    private String studentNumber;

    /** 课程名称 */
    @Excel(name = "课程名称")
    private String subject;

    /** 分数 */
    @Excel(name = "分数")
    private BigDecimal score;

    /** 学期 */
    @Excel(name = "学期")
    private String semester;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setStudentId(Long studentId) 
    {
        this.studentId = studentId;
    }

    public Long getStudentId() 
    {
        return studentId;
    }

    public void setStudentName(String studentName) 
    {
        this.studentName = studentName;
    }

    public String getStudentName() 
    {
        return studentName;
    }

    public void setStudentNumber(String studentNumber) 
    {
        this.studentNumber = studentNumber;
    }

    public String getStudentNumber() 
    {
        return studentNumber;
    }

    public void setSubject(String subject) 
    {
        this.subject = subject;
    }

    public String getSubject() 
    {
        return subject;
    }

    public void setScore(BigDecimal score) 
    {
        this.score = score;
    }

    public BigDecimal getScore() 
    {
        return score;
    }

    public void setSemester(String semester) 
    {
        this.semester = semester;
    }

    public String getSemester() 
    {
        return semester;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("studentId", getStudentId())
            .append("studentName", getStudentName())
            .append("studentNumber", getStudentNumber())
            .append("subject", getSubject())
            .append("score", getScore())
            .append("semester", getSemester())
            .toString();
    }
}
