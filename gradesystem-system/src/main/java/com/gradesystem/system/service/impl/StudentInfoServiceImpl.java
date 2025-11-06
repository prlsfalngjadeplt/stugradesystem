package com.gradesystem.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.gradesystem.common.core.domain.entity.SysUser;
import com.gradesystem.common.utils.SecurityUtils;
import com.gradesystem.system.mapper.StudentInfoMapper;
import com.gradesystem.system.domain.StudentInfo;
import com.gradesystem.system.service.IStudentInfoService;
import com.gradesystem.system.service.ISysUserService;
import com.gradesystem.system.service.ISysConfigService;

/**
 * 学生Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-26
 */
@Service
public class StudentInfoServiceImpl implements IStudentInfoService 
{
    @Autowired
    private StudentInfoMapper studentInfoMapper;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    /**
     * 查询学生
     * 
     * @param id 学生主键
     * @return 学生
     */
    @Override
    public StudentInfo selectStudentInfoById(Long id)
    {
        return studentInfoMapper.selectStudentInfoById(id);
    }

    /**
     * 查询学生列表
     * 
     * @param studentInfo 学生
     * @return 学生
     */
    @Override
    public List<StudentInfo> selectStudentInfoList(StudentInfo studentInfo)
    {
        return studentInfoMapper.selectStudentInfoList(studentInfo);
    }

    /**
     * 新增学生
     * 
     * @param studentInfo 学生
     * @return 结果
     */
    @Override
    @Transactional
    public int insertStudentInfo(StudentInfo studentInfo)
    {
        // 0. 校验学号是否重复
        if (studentInfo.getStudentNumber() != null && !studentInfo.getStudentNumber().isEmpty()) {
            StudentInfo queryStudent = new StudentInfo();
            queryStudent.setStudentNumber(studentInfo.getStudentNumber());
            List<StudentInfo> existingList = studentInfoMapper.selectStudentInfoList(queryStudent);
            if (!existingList.isEmpty()) {
                throw new RuntimeException("学号 " + studentInfo.getStudentNumber() + " 已存在，不能重复");
            }
        }
        
        // 1. 创建用户信息
        SysUser user = new SysUser();
        user.setUserName(studentInfo.getName()); // 学生姓名作为用户名
        user.setNickName(studentInfo.getName()); // 昵称也设为学生姓名
        user.setStatus("0"); // 启用状态
        
        // 设置默认密码
        String initPassword = configService.selectConfigByKey("sys.user.initPassword");
        user.setPassword(SecurityUtils.encryptPassword(initPassword));
        
        // 设置角色ID为101（学生角色）
        user.setRoleIds(new Long[]{101L});
        
        // 插入用户
        int userResult = userService.insertUser(user);
        if (userResult <= 0) {
            throw new RuntimeException("创建用户失败");
        }
        
        // 2. 保存用户ID到学生信息
        studentInfo.setUserId(user.getUserId());
        
        // 3. 插入学生信息
        return studentInfoMapper.insertStudentInfo(studentInfo);
    }

    /**
     * 修改学生
     * 
     * @param studentInfo 学生
     * @return 结果
     */
    @Override
    @Transactional
    public int updateStudentInfo(StudentInfo studentInfo)
    {
        // 0. 校验学号是否重复（排除自己）
        if (studentInfo.getStudentNumber() != null && !studentInfo.getStudentNumber().isEmpty()) {
            StudentInfo queryStudent = new StudentInfo();
            queryStudent.setStudentNumber(studentInfo.getStudentNumber());
            List<StudentInfo> existingList = studentInfoMapper.selectStudentInfoList(queryStudent);
            // 检查是否有其他学生使用相同的学号（排除当前学生）
            if (!existingList.isEmpty() && !existingList.get(0).getId().equals(studentInfo.getId())) {
                throw new RuntimeException("学号 " + studentInfo.getStudentNumber() + " 已存在，不能重复");
            }
        }
        
        // 1. 先修改用户表信息
        if (studentInfo.getUserId() != null) {
            SysUser user = userService.selectUserById(studentInfo.getUserId());
            if (user != null) {
                user.setUserName(studentInfo.getName()); // 更新用户名
                user.setNickName(studentInfo.getName()); // 更新昵称
                userService.updateUser(user);
            }
        }
        
        // 2. 修改学生信息
        return studentInfoMapper.updateStudentInfo(studentInfo);
    }

    /**
     * 批量删除学生
     * 
     * @param ids 需要删除的学生主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteStudentInfoByIds(Long[] ids)
    {
        int result = 0;
        for (Long id : ids) {
            result += deleteStudentInfoById(id);
        }
        return result;
    }

    /**
     * 删除学生信息
     * 
     * @param id 学生主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteStudentInfoById(Long id)
    {
        // 1. 先查询学生信息获取用户ID
        StudentInfo studentInfo = studentInfoMapper.selectStudentInfoById(id);
        if (studentInfo == null) {
            return 0;
        }
        
        // 2. 删除学生信息
        int studentResult = studentInfoMapper.deleteStudentInfoById(id);
        
        // 3. 删除关联的用户信息
        if (studentInfo.getUserId() != null) {
            userService.deleteUserById(studentInfo.getUserId());
        }
        
        return studentResult;
    }
}
