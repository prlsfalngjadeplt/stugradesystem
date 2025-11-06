# 学生成绩管理系统 - 项目文档

## 1. 项目概述

### 1.1 项目简介
学生成绩管理系统是基于RuoYi框架开发的一套完整的成绩管理解决方案，采用前后端分离架构，支持学生、教师两种角色，实现成绩录入、查询、管理等功能。

### 1.2 技术栈

#### 前端技术
- **Vue.js 2.x** - 渐进式JavaScript框架
- **Element UI** - 基于Vue的桌面端组件库
- **Vuex** - Vue应用的状态管理
- **Vue Router** - Vue官方路由管理器
- **Axios** - 基于Promise的HTTP客户端
- **SCSS** - CSS预处理器

#### 后端技术
- **Spring Boot 2.x** - Java应用框架
- **Spring Security** - 安全认证框架
- **MyBatis** - 持久层框架
- **Druid** - 阿里巴巴数据库连接池
- **JWT** - JSON Web Token认证
- **Redis** - 内存数据库（缓存）

#### 数据库
- **MySQL 5.7+** - 关系型数据库

### 1.3 项目结构

```
GradeSystem-Vue/
├── gradesystem-admin/          # 后端启动模块
│   ├── src/main/java/         # Java源代码
│   │   └── com/gradesystem/   # 包路径
│   │       ├── web/          # 控制器
│   │       │   └── controller/
│   │       │       └── system/
│   │       │           ├── StudentScoresController.java
│   │       │           ├── StudentInfoController.java
│   │       │           └── StudentQueryPeriodController.java
│   │       └── config/        # 配置类
│   └── src/main/resources/    # 资源文件
│       └── application.yml   # 应用配置
├── gradesystem-system/       # 业务逻辑模块
│   ├── src/main/java/
│   │   └── com/gradesystem/   # 包路径
│   │       ├── system/
│   │       │   ├── domain/    # 实体类
│   │       │   │   ├── StudentScores.java
│   │       │   │   ├── StudentInfo.java
│   │       │   │   └── StudentQueryPeriod.java
│   │       │   ├── mapper/    # 数据访问层
│   │       │   │   ├── StudentScoresMapper.java
│   │       │   │   ├── StudentInfoMapper.java
│   │       │   │   └── StudentQueryPeriodMapper.java
│   │       │   └── service/   # 业务逻辑层
│   │       │       ├── impl/
│   │       │       │   ├── StudentScoresServiceImpl.java
│   │       │       │   ├── StudentInfoServiceImpl.java
│   │       │       │   └── StudentQueryPeriodServiceImpl.java
│   │       └── resources/
│   │           └── mapper/system/    # MyBatis映射文件
│   │               ├── StudentScoresMapper.xml
│   │               ├── StudentInfoMapper.xml
│   │               └── StudentQueryPeriodMapper.xml
├── gradesystem-ui/            # 前端项目
│   ├── src/
│   │   ├── api/              # API接口
│   │   │   └── system/
│   │   │       ├── scores.js
│   │   │       └── info.js
│   │   ├── views/            # 页面组件
│   │   │   └── system/
│   │   │       ├── scores/   # 成绩管理页面
│   │   │       ├── info/     # 学生信息管理页面
│   │   │       └── period/   # 查询期限管理页面
│   │   ├── assets/           # 静态资源
│   │   │   └── styles/
│   │   │       └── variables.scss
│   │   ├── layout/           # 布局组件
│   │   │   └── components/
│   │   │       ├── Navbar.vue
│   │   │       └── Sidebar/
│   │   ├── router/           # 路由配置
│   │   │   └── index.js
│   │   └── store/            # 状态管理
│   │       └── modules/
│   │           └── user.js
│   └── package.json          # 依赖配置
└── sql/                      # SQL脚本
    └── ry_20250522.sql       # 数据库初始化脚本
```

## 2. 功能模块

### 2.1 学生功能模块

#### 2.1.1 成绩查询
- **功能描述**: 学生登录后可以查看自己的成绩信息
- **实现特点**:
  - 显示课程名称、分数、学期等信息
  - 查询功能受教师设定的查询开放时段限制
  - 超出时段无法查看成绩
- **技术实现**:
  - 前端: `gradesystem-ui/src/views/system/scores/index.vue`
  - 后端: `gradesystem-admin/src/main/java/com/gradesystem/web/controller/system/StudentScoresController.java`
  - 查询期限检查: `checkQueryPeriod()` 方法

#### 2.1.2 个人信息查询
- **功能描述**: 学生可以查看自己的基本信息
- **功能限制**: 
  - 只能查看，无权修改
  - 包括姓名、学号、班级等信息

### 2.2 教师功能模块

#### 2.2.1 成绩录入
- **功能描述**: 教师可通过多种方式录入成绩
- **录入方式**:
  - **表单录入**: 通过前端表单为单个学生录入成绩
  - **批量导入**: 上传Excel或CSV文件批量录入成绩
  
- **支持的文件格式**:
  - Excel (.xlsx): 每行包含学号、学生姓名、课程、分数、学期等
  - CSV (.csv): 格式与Excel相同，字段用逗号分隔

- **文件校验**:
  - 系统自动校验文件格式和数据正确性
  - 确保学号和分数格式正确
  - 错误情况下给出详细反馈

- **技术实现**:
  - Excel导入: `ExcelUtil`工具类
  - 数据验证: `StudentScoresServiceImpl.importScores()` 方法
  - 学生匹配: 优先使用学号，其次使用姓名

#### 2.2.2 成绩管理
- **功能描述**: 教师可以管理学生成绩
- **功能操作**:
  - 查询成绩列表
  - 编辑学生成绩
  - 删除成绩记录
  - 导出成绩数据

#### 2.2.3 查询期限设置
- **功能描述**: 教师可以为成绩设置开放查询的时间段
- **时间限制**:
  - 设置开始时间和结束时间（0-23小时）
  - 学生只能在该时间段内查询成绩
  - 超出时段无法查看

- **技术实现**:
  - 前端: `gradesystem-ui/src/views/system/period/index.vue`
  - 后端: `StudentQueryPeriodController`
  - 时间检查: 前端实时检查当前时间是否在允许查询的时段内

#### 2.2.4 学生信息管理
- **功能描述**: 教师管理学生信息
- **功能操作**:
  - 添加学生信息
  - 修改学生信息
  - 删除学生信息

- **实现特点**:
  - 学生信息复用 `sys_user` 表
  - 使用 `user_id` 进行关联
  - 角色分为老师和学生，保存在角色表

- **特殊处理**:
  - 添加学生时自动创建用户账号
  - 学生姓名作为用户名
  - 角色ID设为101（学生角色）
  - 删除学生时同时删除关联用户账号
  - 用户管理删除时会检查是否为学生角色

## 3. 数据库设计

### 3.1 核心表结构

#### 3.1.1 sys_user - 用户表
```sql
CREATE TABLE `sys_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  PRIMARY KEY (`user_id`)
) COMMENT='用户信息表';
```

#### 3.1.2 student_info - 学生信息表
```sql
CREATE TABLE `student_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID（关联sys_user）',
  `name` varchar(50) NOT NULL COMMENT '学生姓名',
  `student_number` varchar(50) NOT NULL COMMENT '学号',
  `class_name` varchar(50) DEFAULT NULL COMMENT '班级',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_number` (`student_number`)
) COMMENT='学生信息表';
```

#### 3.1.3 student_scores - 成绩表
```sql
CREATE TABLE `student_scores` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（关联student_info）',
  `subject` varchar(100) NOT NULL COMMENT '课程名称',
  `score` decimal(5,2) NOT NULL COMMENT '分数',
  `semester` varchar(20) NOT NULL COMMENT '学期',
  PRIMARY KEY (`id`)
) COMMENT='学生成绩表';
```

#### 3.1.4 student_query_period - 查询期限表
```sql
CREATE TABLE `student_query_period` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `start_time` int(11) DEFAULT NULL COMMENT '开始时间(0-23)',
  `end_time` int(11) DEFAULT NULL COMMENT '结束时间(0-23)',
  PRIMARY KEY (`id`)
) COMMENT='成绩查询期限表';
```

### 3.2 表关系图

```
sys_user (用户表)
    ↓
    ↓ (1:1关系)
    ↓
student_info (学生信息表)
    ↓
    ↓ (1:N关系)
    ↓
student_scores (成绩表)
```

## 4. 核心功能实现

### 4.1 学生添加功能

#### 业务流程
```
1. 前端输入学生信息
2. 后端创建用户账号
   - 学生姓名作为用户名
   - 默认密码（从配置读取）
   - 角色ID设为101（学生）
3. 保存用户角色关联
4. 保存用户ID到学生表
5. 插入学生信息
```

#### 技术实现
- 文件: `gradesystem-system/src/main/java/com/gradesystem/system/service/impl/StudentInfoServiceImpl.java`
- 方法: `insertStudentInfo()`
- 事务管理: `@Transactional`

### 4.2 成绩导入功能

#### 业务流程
```
1. 上传Excel文件
2. 解析Excel内容
3. 逐行处理数据:
   - 优先使用学号查询学生
   - 如果没有学号，使用姓名查询
   - 验证学生是否存在
   - 检查成绩是否已存在（学号+课程+学期）
   - 新增或更新成绩
4. 返回处理结果
```

#### 技术实现
- 文件: `gradesystem-system/src/main/java/com/gradesystem/system/service/impl/StudentScoresServiceImpl.java`
- 方法: `importScores()`
- Excel工具: `ExcelUtil`

### 4.3 查询期限控制

#### 业务流程
```
1. 学生点击查询成绩
2. 前端调用 checkQueryPeriod API
3. 后端检查当前时间是否在允许查询时段
4. 如果在时段内，允许查询
5. 如果不在时段内，禁用搜索按钮
```

#### 技术实现
- 前端: `gradesystem-ui/src/views/system/scores/index.vue`
- 检查方法: `checkQueryPeriodStatus()`
- 后端API: `/system/scores/checkQueryPeriod`

## 5. 安全特性

### 5.1 认证机制
- **JWT Token**: 用户登录后生成Token
- **Token验证**: 每次请求验证Token有效性
- **Token刷新**: Token过期后自动刷新

### 5.2 权限控制
- **角色管理**: 学生、教师两种角色
- **菜单权限**: 根据角色显示不同菜单
- **按钮权限**: 根据角色显示/隐藏操作按钮
- **数据权限**: 学生只能查看自己的成绩

### 5.3 数据安全
- **密码加密**: 使用BCrypt加密算法
- **参数校验**: 前端和后端双重验证
- **SQL注入防护**: 使用MyBatis预编译语句
- **XSS防护**: 前端数据转义

## 6. 部署指南

### 6.1 环境要求
- **JDK**: 1.8+
- **Node.js**: 12.0+
- **MySQL**: 5.7+
- **Redis**: 3.0+ (可选)

### 6.2 后端部署

#### 6.2.1 数据库初始化
```bash
# 导入SQL脚本
mysql -u root -p < sql/ry_20250522.sql
```

#### 6.2.2 修改配置文件
```yaml
# gradesystem-admin/src/main/resources/application.yml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ry?useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password
```

#### 6.2.3 编译打包
```bash
mvn clean package
```

#### 6.2.4 启动服务
```bash
java -jar gradesystem-admin/target/gradesystem-admin.jar
```

### 6.3 前端部署

#### 6.3.1 安装依赖
```bash
cd gradesystem-ui
npm install
```

#### 6.3.2 修改配置
```javascript
// .env.development
VUE_APP_BASE_API = 'http://localhost:8080'
```

#### 6.3.3 构建项目
```bash
npm run build:prod
```

#### 6.3.4 部署
```bash
# 将dist目录部署到Nginx
cp -r dist/* /usr/share/nginx/html/
```

## 7. API文档

### 7.1 成绩管理API

#### 7.1.1 查询成绩列表
- **URL**: `GET /system/scores/list`
- **参数**: 
  - studentName: 学生姓名
  - studentNumber: 学号
  - subject: 课程名称
  - score: 分数
  - semester: 学期
- **权限**: system:scores:list

#### 7.1.2 新增成绩
- **URL**: `POST /system/scores`
- **参数**: StudentScores对象
- **权限**: system:scores:add

#### 7.1.3 修改成绩
- **URL**: `PUT /system/scores`
- **参数**: StudentScores对象
- **权限**: system:scores:edit

#### 7.1.4 删除成绩
- **URL**: `DELETE /system/scores/{ids}`
- **权限**: system:scores:remove

#### 7.1.5 导入成绩
- **URL**: `POST /system/scores/importData`
- **参数**: MultipartFile文件
- **权限**: system:scores:import

#### 7.1.6 检查查询期限
- **URL**: `GET /system/scores/checkQueryPeriod`
- **返回**: { code: 200, data: true/false }

### 7.2 学生信息管理API

#### 7.2.1 查询学生列表
- **URL**: `GET /system/info/list`
- **权限**: system:info:list

#### 7.2.2 新增学生
- **URL**: `POST /system/info`
- **权限**: system:info:add

#### 7.2.3 修改学生
- **URL**: `PUT /system/info`
- **权限**: system:info:edit

#### 7.2.4 删除学生
- **URL**: `DELETE /system/info/{ids}`
- **权限**: system:info:remove

### 7.3 查询期限管理API

#### 7.3.1 查询期限列表
- **URL**: `GET /system/period/list`
- **权限**: system:period:list

#### 7.3.2 新增期限
- **URL**: `POST /system/period`
- **权限**: system:period:add

#### 7.3.3 修改期限
- **URL**: `PUT /system/period`
- **权限**: system:period:edit

## 8. 开发指南

### 8.1 环境搭建

#### 8.1.1 前端开发环境
```bash
# 安装Node.js和npm
# 进入前端项目目录
cd gradesystem-ui

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

#### 8.1.2 后端开发环境
```bash
# 使用IDEA或Eclipse导入Maven项目
# 配置JDK 1.8+
# 配置MySQL数据库
# 运行 gradesystem-admin 模块的 Application 类
```

### 8.2 代码规范

#### 8.2.1 Java代码规范
- 遵循阿里巴巴Java开发手册
- 使用4个空格缩进
- 类名使用大驼峰命名
- 方法名和变量名使用小驼峰命名
- 常量使用全大写下划线分隔

#### 8.2.2 前端代码规范
- 遵循Vue.js官方风格指南
- 使用2个空格缩进
- 组件名使用大驼峰命名
- 方法名和变量名使用小驼峰命名

### 8.3 数据库操作

#### 8.3.1 新增表
1. 在 `student_info`, `student_scores`, `student_query_period` 表中添加字段
2. 创建对应的实体类
3. 创建对应的Mapper接口
4. 创建对应的Service接口和实现类
5. 创建对应的Controller

#### 8.3.2 新增接口
1. 在Controller中添加接口方法
2. 使用`@PreAuthorize`注解设置权限
3. 调用Service层方法
4. 返回统一格式的AjaxResult

### 8.4 前端开发

#### 8.4.1 新增页面
1. 在 `src/views/` 目录下创建页面文件
2. 使用Element UI组件
3. 定义API接口调用
4. 添加路由配置

#### 8.4.2 新增API接口
1. 在 `src/api/` 目录下创建接口文件
2. 使用 `request` 工具发送HTTP请求
3. 返回Promise对象

## 9. 常见问题

### 9.1 如何添加学生？
答: 通过学生信息管理页面，点击"新增"按钮，填写学生信息后提交即可。

### 9.2 如何批量导入成绩？
答: 点击成绩管理页面的"导入"按钮，下载模板，填写成绩数据后上传Excel文件。

### 9.3 学生无法查询成绩怎么办？
答: 检查查询期限设置，确保当前时间在允许查询的时段内。

### 9.4 如何设置查询期限？
答: 通过查询期限管理页面，设置开始时间和结束时间（0-23小时）。

### 9.5 导入Excel失败怎么办？
答: 检查Excel文件格式是否正确，确保包含学号或姓名、课程名称、分数、学期等字段。

### 9.6 为什么学生看不到成绩？
答: 可能的原因：
1. 当前时间不在允许查询的时段内
2. 该学生没有成绩记录
3. 学生账号权限配置有问题

### 9.7 如何删除学生信息？
答: 在学生信息管理页面，选中要删除的学生，点击删除按钮即可。系统会自动删除关联的用户账号。

## 10. 更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 实现基础的成绩管理功能
- 实现学生信息管理功能
- 实现查询期限管理功能
- 实现Excel导入导出功能

### v1.0.1 (2024-01-15)
- 优化学生添加功能，自动创建用户账号
- 完善成绩导入功能，支持学号和姓名匹配
- 优化查询期限管理，使用整数类型（0-23小时）
- 优化前端界面，隐藏不必要的按钮和功能
- 修复学生删除功能，自动删除关联用户

## 11. 技术支持

如有问题，请联系技术支持团队。

---

## 12. 附录

### 12.1 项目依赖

#### 后端依赖 (pom.xml)
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
    </dependency>
    <!-- 更多依赖... -->
</dependencies>
```

#### 前端依赖 (package.json)
```json
{
  "dependencies": {
    "vue": "^2.6.14",
    "element-ui": "^2.15.6",
    "vuex": "^3.6.2",
    "vue-router": "^3.5.3",
    "axios": "^0.21.1"
  }
}
```

### 12.2 代码示例

#### 12.2.1 学生添加代码示例
```java
@Override
@Transactional
public int insertStudentInfo(StudentInfo studentInfo) {
    // 1. 创建用户账号
    SysUser user = new SysUser();
    user.setUserName(studentInfo.getName());
    user.setNickName(studentInfo.getName());
    user.setStatus("0");
    String initPassword = configService.selectConfigByKey("sys.user.initPassword");
    user.setPassword(SecurityUtils.encryptPassword(initPassword));
    user.setRoleIds(new Long[]{101L}); // 学生角色
    
    // 2. 插入用户
    int userResult = userService.insertUser(user);
    if (userResult <= 0) {
        throw new RuntimeException("创建用户失败");
    }
    
    // 3. 保存用户ID到学生信息
    studentInfo.setUserId(user.getUserId());
    
    // 4. 插入学生信息
    return studentInfoMapper.insertStudentInfo(studentInfo);
}
```

#### 12.2.2 成绩导入代码示例
```java
@Override
public String importScores(List<StudentScores> scoresList, Boolean isUpdateSupport, String operName) {
    for (StudentScores scores : scoresList) {
        // 1. 根据学号或姓名查询学生ID
        Long studentId = null;
        StudentInfo queryStudent = new StudentInfo();
        
        if (StringUtils.isNotEmpty(scores.getStudentNumber())) {
            queryStudent.setStudentNumber(scores.getStudentNumber());
        } else if (StringUtils.isNotEmpty(scores.getStudentName())) {
            queryStudent.setName(scores.getStudentName());
        } else {
            throw new Exception("学生姓名和学号不能同时为空");
        }
        
        // 2. 查询学生
        List<StudentInfo> studentList = studentInfoMapper.selectStudentInfoList(queryStudent);
        if (!studentList.isEmpty()) {
            studentId = studentList.get(0).getId();
            scores.setStudentId(studentId);
        } else {
            throw new Exception("学生不存在");
        }
        
        // 3. 处理成绩...
    }
}
```

### 12.3 参考文档
- [Vue.js官方文档](https://cn.vuejs.org/)
- [Element UI官方文档](https://element.eleme.cn/)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
- [MyBatis官方文档](https://mybatis.org/mybatis-3/zh/index.html)

---

*本文档由系统自动生成，最后更新时间: 2024-01-15*

