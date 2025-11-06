<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="学生姓名" prop="studentName">
        <el-input
          v-model="queryParams.studentName"
          placeholder="请输入学生姓名"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="学号" prop="studentNumber">
        <el-input
          v-model="queryParams.studentNumber"
          placeholder="请输入学号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="课程" prop="subject">
        <el-input
          v-model="queryParams.subject"
          placeholder="请输入课程"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="分数" prop="score">
        <el-input
          v-model="queryParams.score"
          placeholder="请输入分数"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="学期" prop="semester">
        <el-input
          v-model="queryParams.semester"
          placeholder="请输入学期"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery" :disabled="!isQueryPeriodOpen">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:scores:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:scores:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-upload2"
          size="mini"
          @click="handleImport"
          v-hasPermi="['system:scores:import']"
        >导入</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:scores:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="scoresList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="id" align="center" prop="id" />
      <el-table-column label="学生姓名" align="center" prop="studentName" />
      <el-table-column label="学生学号" align="center" prop="studentNumber" />
      <el-table-column label="课程" align="center" prop="subject" />
      <el-table-column label="分数" align="center" prop="score" />
      <el-table-column label="学期" align="center" prop="semester" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:scores:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:scores:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改成绩对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="学生姓名" prop="studentId">
          <el-select
            v-model="form.studentId"
            filterable
            remote
            :remote-method="remoteSearchStudent"
            :loading="studentLoading"
            placeholder="请输入学生姓名搜索"
            style="width: 100%"
          >
            <el-option
              v-for="item in studentOptions"
              :key="item.id"
              :label="item.name + '(' + item.studentNumber + ')'"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程名称" prop="subject">
          <el-input v-model="form.subject" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="分数" prop="score">
          <el-input v-model="form.score" placeholder="请输入分数" />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="请输入学期" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 成绩导入对话框 -->
    <el-dialog :title="upload.title" :visible.sync="upload.open" width="400px" append-to-body>
      <el-upload ref="upload" :limit="1" accept=".xlsx, .xls" :headers="upload.headers" :action="upload.url + '?updateSupport=' + upload.updateSupport" :disabled="upload.isUploading" :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip text-center" slot="tip">
          <div class="el-upload__tip" slot="tip">
            <el-checkbox v-model="upload.updateSupport" />是否更新已经存在的成绩数据
          </div>
          <span>仅允许导入xls、xlsx格式文件。</span>
          <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline" @click="importTemplate">下载模板</el-link>
        </div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 查询期限限制弹窗 -->
    <el-dialog
      :title="'查询期限限制'"
      :visible.sync="queryPeriodDialogVisible"
      :close-on-click-modal="false"
      :show-close="false"
      width="500px"
      append-to-body>
      <div style="text-align: center; padding: 20px;">
        <i class="el-icon-warning" style="font-size: 48px; color: #f56c6c;"></i>
        <p style="margin-top: 20px; font-size: 16px;">
          当前时间不在成绩查询开放期限内，无法查看成绩信息
        </p>
        <p v-if="queryPeriodRange && queryPeriodRange !== ''" style="margin-top: 15px; color: #409EFF; font-size: 14px; font-weight: bold;">
          开放时间：{{ queryPeriodRange }}
        </p>
        <p style="margin-top: 10px; color: #909399; font-size: 14px;">
          请在开放时间内进行查询
        </p>
        <p style="margin-top: 20px;">
          <el-link type="primary" @click="goHome">返回首页</el-link>
        </p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listScores, getScores, delScores, addScores, updateScores, importScoresData, importScoresTemplate, checkQueryPeriod, getQueryPeriodRange } from "@/api/system/scores"
import { listInfo } from "@/api/system/info"
import { getToken } from "@/utils/auth"

export default {
  name: "Scores",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 成绩表格数据
      scoresList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        studentName: null,
        studentNumber: null,
        subject: null,
        score: null,
        semester: null
      },
      // 表单参数
      form: {},
      // 学生选项
      studentOptions: [],
      // 学生加载状态
      studentLoading: false,
      // 查询期限状态
      isQueryPeriodOpen: true,
      // 查询期限限制弹窗显示状态
      queryPeriodDialogVisible: false,
      // 查询期限定时器
      queryPeriodTimer: null,
      // 查询期限时间范围
      queryPeriodRange: '',
      // 成绩导入参数
      upload: {
        // 是否显示弹出层（成绩导入）
        open: false,
        // 弹出层标题（成绩导入）
        title: "",
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的成绩数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: "Bearer " + getToken() },
        // 上传的地址
        url: process.env.VUE_APP_BASE_API + "/system/scores/importData"
      },
      // 表单校验
      rules: {
        studentId: [
          { required: true, message: "学生ID不能为空", trigger: "blur" }
        ],
        subject: [
          { required: true, message: "课程名称不能为空", trigger: "blur" }
        ],
        score: [
          { required: true, message: "分数不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    this.getList()
  },
  mounted() {
    // 每次加载页面都检查查询期限状态
    this.checkQueryPeriodStatus()
  },
  methods: {
    /** 查询成绩列表 */
    getList() {
      this.loading = true
      listScores(this.queryParams).then(response => {
        this.scoresList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        studentId: null,
        subject: null,
        score: null,
        semester: null
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.loadAllStudents()
      this.open = true
      this.title = "添加成绩"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getScores(id).then(response => {
        this.form = response.data
        // 加载学生列表
        this.loadAllStudents()

        // 延迟一下确保学生列表加载完成
        this.$nextTick(() => {
          // 如果form中已有学生信息，需要将学生信息添加到选项中
          if (this.form.studentId && this.form.studentName) {
            const currentStudent = {
              id: this.form.studentId,
              name: this.form.studentName,
              studentNumber: this.form.studentNumber || ''
            }
            // 检查是否已经存在于选项中
            const exists = this.studentOptions.some(s => s.id === currentStudent.id)
            if (!exists) {
              this.studentOptions.unshift(currentStudent)
            }
          }
        this.open = true
        this.title = "修改成绩"
        })
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateScores(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addScores(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除成绩编号为"' + ids + '"的数据项？').then(function() {
        return delScores(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/scores/export', {
        ...this.queryParams
      }, `scores_${new Date().getTime()}.xlsx`)
    },
    /** 导入按钮操作 */
    handleImport() {
      this.upload.title = "成绩导入"
      this.upload.open = true
    },
    /** 下载模板操作 */
    importTemplate() {
      this.download('system/scores/importTemplate', {
      }, `scores_template_${new Date().getTime()}.xlsx`)
    },
    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true
    },
    // 文件上传成功处理
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false
      this.upload.isUploading = false
      this.$refs.upload.clearFiles()
      this.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true })
      this.getList()
    },
    // 提交上传文件
    submitFileForm() {
      const file = this.$refs.upload.uploadFiles
      if (!file || file.length === 0 || !file[0].name.toLowerCase().endsWith('.xls') && !file[0].name.toLowerCase().endsWith('.xlsx')) {
        this.$modal.msgError("请选择后缀为 \"xls\"或\"xlsx\"的文件。")
        return
      }
      this.$refs.upload.submit()
    },
    /** 加载所有学生列表 */
    loadAllStudents() {
      this.studentLoading = true
      listInfo({}).then(response => {
        this.studentOptions = response.rows || []
        this.studentLoading = false
      })
    },
    /** 远程搜索学生 */
    remoteSearchStudent(query) {
      if (query !== '') {
        this.studentLoading = true
        const params = { name: query }
        listInfo(params).then(response => {
          this.studentOptions = response.rows || []
          this.studentLoading = false
        })
      } else {
        this.studentOptions = []
      }
    },
    /** 检查查询期限状态 */
    checkQueryPeriodStatus() {
      console.log('检查查询期限状态...')
      // 检查当前用户角色，只有学生角色才需要检查查询期限
      const roles = this.$store.getters.roles
      const isStudent = roles && roles.includes('student') || roles && roles.some(role => role.roleId === 101 || role === 'student')
      
      console.log('是否为学生角色:', isStudent)
      
      if (isStudent) {
        // 同时获取查询期限状态和时间范围
        Promise.all([
          checkQueryPeriod(),
          getQueryPeriodRange()
        ]).then(([statusResponse, rangeResponse]) => {
          console.log('查询期限状态响应:', statusResponse)
          console.log('时间范围响应:', rangeResponse)
          
          // 设置查询期限状态
          this.isQueryPeriodOpen = statusResponse.data
          
          // 设置时间范围 - 直接从data字段获取
          this.queryPeriodRange = rangeResponse.data || ''
          console.log('设置的时间范围:', this.queryPeriodRange)
          
          if (!this.isQueryPeriodOpen) {
            // 显示不可关闭的弹窗，遮挡列表内容
            this.queryPeriodDialogVisible = true
            console.log('显示弹窗，时间范围:', this.queryPeriodRange)
            // 定时检查查询期限状态，一旦开放就自动关闭弹窗
            this.startQueryPeriodCheck()
          } else {
            // 如果在开放期限内，关闭弹窗
            this.queryPeriodDialogVisible = false
            this.stopQueryPeriodCheck()
          }
        }).catch((error) => {
          console.error('查询期限检查失败:', error)
          this.isQueryPeriodOpen = false
          this.queryPeriodDialogVisible = true
          this.startQueryPeriodCheck()
        })
      } else {
        // 管理员/教师不受查询期限限制
        this.isQueryPeriodOpen = true
        this.queryPeriodDialogVisible = false
        this.stopQueryPeriodCheck()
      }
    },
    /** 开始定时检查查询期限 */
    startQueryPeriodCheck() {
      // 如果定时器已存在，先清除
      if (this.queryPeriodTimer) {
        clearInterval(this.queryPeriodTimer)
      }
      // 每30秒检查一次查询期限状态
      this.queryPeriodTimer = setInterval(() => {
        checkQueryPeriod().then(response => {
          if (response.data) {
            // 查询期限已开放，关闭弹窗
            this.isQueryPeriodOpen = true
            this.queryPeriodDialogVisible = false
            this.stopQueryPeriodCheck()
          }
        }).catch(() => {
          // 检查失败，继续显示弹窗
        })
      }, 30000)
    },
    /** 停止定时检查查询期限 */
    stopQueryPeriodCheck() {
      if (this.queryPeriodTimer) {
        clearInterval(this.queryPeriodTimer)
        this.queryPeriodTimer = null
      }
    },
    /** 返回首页 */
    goHome() {
      // 关闭弹窗
      this.queryPeriodDialogVisible = false
      // 跳转到首页
      this.$router.push('/index')
    }
  },
  // 组件销毁时清理定时器
  beforeDestroy() {
    this.stopQueryPeriodCheck()
  }
}
</script>
