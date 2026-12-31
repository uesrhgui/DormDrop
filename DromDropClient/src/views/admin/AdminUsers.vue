<template>
  <div class="admin-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline label-width="72px">
        <el-form-item label="用户昵称">
          <el-input v-model="query.username" placeholder="请输入用户昵称" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="query.userAccount" placeholder="请输入账号" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="用户角色">
          <el-select v-model="query.userRole" placeholder="全部" clearable style="width: 130px">
            <el-option label="管理员" :value="0" />
            <el-option label="普通用户" :value="1" />
            <el-option label="商家" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="query.phone" placeholder="请输入电话" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增客户</el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="warning" @click="handleExport">导出</el-button>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="userList"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
            <img v-if="row.avatarUrl" :src="$img(row.avatarUrl)" class="avatar-img" alt="头像" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户昵称" min-width="110" show-overflow-tooltip />
        <el-table-column prop="userAccount" label="账号" min-width="110" show-overflow-tooltip />
        <el-table-column label="性别" width="70" align="center">
          <template #default="{ row }">{{ getGenderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="120" align="center" />
        <el-table-column prop="score" label="评分" width="70" align="center" />
        <el-table-column prop="academicNumber" label="学号" width="120" align="center" />
        <el-table-column label="用户角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.userRole)">{{ getRoleText(row.userRole) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.userStatus === 0 ? 'success' : 'info'">
              {{ row.userStatus === 0 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签列表" min-width="100" show-overflow-tooltip />
        <el-table-column label="创建时间" width="165" align="center">
          <template #default="{ row }">{{ formatDateTime(row.createTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="修改时间" width="165" align="center">
          <template #default="{ row }">{{ formatDateTime(row.updateTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">修改</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleQuery"
        @current-change="getList"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '修改客户' : '新增客户'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户昵称" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户昵称" />
        </el-form-item>
        <el-form-item label="账号" prop="userAccount">
          <el-input v-model="form.userAccount" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" prop="userPassword">
          <el-input
            v-model="form.userPassword"
            type="password"
            show-password
            :placeholder="form.id ? '留空则不修改密码' : '请输入密码（至少8位）'"
          />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
            <el-option label="男" :value="0" />
            <el-option label="女" :value="1" />
            <el-option label="未知" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="用户角色" prop="userRole">
          <el-select v-model="form.userRole" placeholder="请选择用户角色" style="width: 100%">
            <el-option label="管理员" :value="0" />
            <el-option label="普通用户" :value="1" />
            <el-option label="商家" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="userStatus">
          <el-select v-model="form.userStatus" placeholder="请选择状态" style="width: 100%">
            <el-option label="正常" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="评分" prop="score">
          <el-input-number v-model="form.score" :min="0" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="学号" prop="academicNumber">
          <el-input v-model="form.academicNumber" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="标签列表" prop="tags">
          <el-input v-model="form.tags" type="textarea" :rows="2" placeholder="请输入标签列表" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addAdminUser,
  deleteAdminUsers,
  downloadAdminFile,
  getAdminUser,
  listAdminUsers,
  updateAdminUser
} from '../../api/admin'
import { formatDateTime } from '../../utils/date'

const tableRef = ref()
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const userList = ref([])
const total = ref(0)
const selectedIds = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  userAccount: '',
  userRole: null,
  phone: ''
})

const defaultForm = () => ({
  id: null,
  username: '',
  userAccount: '',
  userPassword: '',
  avatarUrl: '',
  gender: 0,
  phone: '',
  userRole: 1,
  userStatus: 0,
  score: 0,
  academicNumber: '',
  tags: ''
})
const form = reactive(defaultForm())

const validatePassword = (rule, value, callback) => {
  if (!form.id && !value) {
    callback(new Error('请输入密码'))
    return
  }
  if (value && value.length < 8) {
    callback(new Error('密码长度不能小于8位'))
    return
  }
  callback()
}

const rules = {
  username: [{ required: true, message: '请输入用户昵称', trigger: 'blur' }],
  userAccount: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  userPassword: [{ validator: validatePassword, trigger: 'blur' }],
  userRole: [{ required: true, message: '请选择用户角色', trigger: 'change' }],
  userStatus: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const buildQuery = () => ({
  pageNum: query.pageNum,
  pageSize: query.pageSize,
  username: query.username || null,
  userAccount: query.userAccount || null,
  userRole: query.userRole,
  phone: query.phone || null
})

const getGenderText = (gender) => {
  if (gender === 0) return '男'
  if (gender === 1) return '女'
  return '未知'
}

const getRoleText = (userRole) => {
  if (userRole === 0) return '管理员'
  if (userRole === 2) return '商家'
  return '普通用户'
}

const getRoleTagType = (userRole) => {
  if (userRole === 0) return 'danger'
  if (userRole === 2) return 'success'
  return 'primary'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await listAdminUsers(buildQuery())
    userList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '获取客户列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  query.pageNum = 1
  getList()
}

const resetQuery = () => {
  query.username = ''
  query.userAccount = ''
  query.userRole = null
  query.phone = ''
  handleQuery()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map((item) => item.id)
}

const resetForm = () => {
  Object.assign(form, defaultForm())
  formRef.value?.clearValidate()
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  resetForm()
  try {
    const data = await getAdminUser(row.id)
    Object.assign(form, data)
    form.userPassword = ''
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '获取客户详情失败')
  }
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = {
        id: form.id,
        username: form.username,
        userAccount: form.userAccount,
        gender: form.gender,
        phone: form.phone,
        userRole: form.userRole,
        userStatus: form.userStatus,
        score: form.score,
        academicNumber: form.academicNumber,
        tags: form.tags
      }
      if (form.userPassword) {
        payload.userPassword = form.userPassword
      }
      if (form.id) {
        await updateAdminUser(payload)
        ElMessage.success('修改成功')
      } else {
        delete payload.id
        await addAdminUser(payload)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      getList()
    } catch (error) {
      ElMessage.error(error.message || '保存失败')
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`是否确认删除客户“${row.username || row.userAccount}”？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminUsers([row.id])
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`是否确认删除选中的 ${selectedIds.value.length} 个客户？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminUsers(selectedIds.value)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    await downloadAdminFile('/admin/user/export', buildQuery(), `users_${Date.now()}.xlsx`)
  } catch (error) {
    ElMessage.error(error.message || '导出失败')
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.toolbar {
  margin-bottom: 16px;
}

.avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
