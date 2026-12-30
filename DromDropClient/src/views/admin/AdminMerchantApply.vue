<template>
  <div class="admin-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline label-width="72px">
        <el-form-item label="申请人ID">
          <el-input v-model="query.applicantId" placeholder="请输入申请人ID" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待处理" value="待处理" />
            <el-option label="申请通过" value="申请通过" />
            <el-option label="申请驳回" value="申请驳回" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="warning" @click="handleExport">导出</el-button>
      </div>

      <el-table v-loading="loading" :data="applyList" border>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="applicantId" label="申请人ID" width="120" align="center" />
        <el-table-column label="申请时间" min-width="170" align="center">
          <template #default="{ row }">{{ formatDateTime(row.applyTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="处理时间" min-width="170" align="center">
          <template #default="{ row }">{{ formatDateTime(row.handleTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="处理状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <template v-if="row.status === '待处理'">
              <el-button type="success" link @click="handlePass(row)">通过</el-button>
              <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
            </template>
            <span v-else class="processed-text">已处理</span>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  downloadAdminFile,
  listAdminMerchantApply,
  passAdminMerchantApply,
  rejectAdminMerchantApply
} from '../../api/admin'
import { formatDateTime } from '../../utils/date'

const loading = ref(false)
const applyList = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  applicantId: '',
  status: ''
})

const buildQuery = () => ({
  pageNum: query.pageNum,
  pageSize: query.pageSize,
  applicantId: query.applicantId === '' || query.applicantId === null ? null : Number(query.applicantId),
  status: query.status || null
})

const getStatusTagType = (status) => {
  if (status === '申请通过') return 'success'
  if (status === '申请驳回') return 'danger'
  if (status === '已取消') return 'info'
  return 'warning'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await listAdminMerchantApply(buildQuery())
    applyList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '获取商家申请列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  query.pageNum = 1
  getList()
}

const resetQuery = () => {
  query.applicantId = ''
  query.status = ''
  handleQuery()
}

const handlePass = (row) => {
  ElMessageBox.confirm(`是否确认通过申请人 ${row.applicantId} 的商家申请？`, '提示', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await passAdminMerchantApply(row.id)
      ElMessage.success('通过成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm(`是否确认拒绝申请人 ${row.applicantId} 的商家申请？`, '提示', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await rejectAdminMerchantApply(row.id)
      ElMessage.success('拒绝成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    await downloadAdminFile('/admin/merchantapply/export', buildQuery(), `merchantapply_${Date.now()}.xlsx`)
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

.processed-text {
  color: #909399;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
