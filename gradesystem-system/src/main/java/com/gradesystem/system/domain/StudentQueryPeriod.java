package com.gradesystem.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.gradesystem.common.annotation.Excel;
import com.gradesystem.common.core.domain.BaseEntity;

/**
 * 成绩查询期限对象 student_query_period
 *
 * @author ruoyi
 * @date 2025-10-26
 */
public class StudentQueryPeriod extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** $column.columnComment */
    private Long teacherId;

    /** $column.columnComment */
    private String subject;

    /** 开始时间点 */
    @Excel(name = "开始时间点")
    private Integer startTime;

    /** 结束时间点 */
    @Excel(name = "结束时间点")
    private Integer endTime;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setTeacherId(Long teacherId)
    {
        this.teacherId = teacherId;
    }

    public Long getTeacherId()
    {
        return teacherId;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public String getSubject()
    {
        return subject;
    }

    public void setStartTime(Integer startTime)
    {
        this.startTime = startTime;
    }

    public Integer getStartTime()
    {
        return startTime;
    }

    public void setEndTime(Integer endTime)
    {
        this.endTime = endTime;
    }

    public Integer getEndTime()
    {
        return endTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("teacherId", getTeacherId())
            .append("subject", getSubject())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .toString();
    }
}
