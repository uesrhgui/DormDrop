<template>
  <div class="admin-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline label-width="72px">
        <el-form-item label="申请人ID">
          <el-input v-model="query.applicantId" placeholder="请输入申请人ID" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="query.goodsName" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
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
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="applicantId" label="申请人ID" width="100" align="center" />
        <el-table-column label="商品图片" width="90" align="center">
          <template #default="{ row }">
            <img v-if="row.goodsImg" :src="$img(row.goodsImg)" class="goods-img" alt="商品图片" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="goodsType" label="商品类型" width="100" align="center" />
        <el-table-column prop="goodsPrice" label="价格" width="90" align="center" />
        <el-table-column prop="goodsNum" label="数量" width="70" align="center" />
        <el-table-column label="生产时间" width="110" align="center">
          <template #default="{ row }">{{ formatDate(row.goodsTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="保质期(天)" width="100" align="center">
          <template #default="{ row }">{{ row.goodsShelf != null ? row.goodsShelf : '无' }}</template>
        </el-table-column>
        <el-table-column prop="goodsDesc" label="商品说明" min-width="150" show-overflow-tooltip />
        <el-table-column prop="exchangeNote" label="换物备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="申请时间" width="165" align="center">
          <template #default="{ row }">{{ formatDateTime(row.applyTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="处理时间" width="165" align="center">
          <template #default="{ row }">{{ formatDateTime(row.handleTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="处理状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <template v-if="row.status === '待处理'">
              <el-button type="success" link @click="handlePass(row)">通过</el-button>
              <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
            </template>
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

    <el-dialog v-model="detailVisible" title="商品申请详情" width="620px">
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="申请ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="申请人ID">{{ detail.applicantId }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="商品类型">{{ detail.goodsType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品价格">{{ detail.goodsPrice }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detail.goodsNum }}</el-descriptions-item>
        <el-descriptions-item label="生产时间">{{ formatDate(detail.goodsTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="保质期(天)">{{ detail.goodsShelf != null ? detail.goodsShelf : '无' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(detail.applyTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ formatDateTime(detail.handleTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ detail.status }}</el-descriptions-item>
        <el-descriptions-item label="商品图片">
          <img v-if="detail.goodsImg" :src="$img(detail.goodsImg)" class="detail-img" alt="商品图片" />
        </el-descriptions-item>
        <el-descriptions-item label="商品说明" :span="2">{{ detail.goodsDesc || '-' }}</el-descriptions-item>
        <el-descriptions-item label="换物备注" :span="2">{{ detail.exchangeNote || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  downloadAdminFile,
  getAdminGoodsApply,
  listAdminGoodsApply,
  passAdminGoodsApply,
  rejectAdminGoodsApply
} from '../../api/admin'
import { formatDate, formatDateTime } from '../../utils/date'

const loading = ref(false)
const applyList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  applicantId: '',
  goodsName: '',
  status: ''
})

const buildQuery = () => ({
  pageNum: query.pageNum,
  pageSize: query.pageSize,
  applicantId: query.applicantId === '' || query.applicantId === null ? null : Number(query.applicantId),
  goodsName: query.goodsName || null,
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
    const data = await listAdminGoodsApply(buildQuery())
    applyList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '获取商品申请列表失败')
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
  query.goodsName = ''
  query.status = ''
  handleQuery()
}

const handleDetail = async (row) => {
  try {
    detail.value = await getAdminGoodsApply(row.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '获取申请详情失败')
  }
}

const handlePass = (row) => {
  ElMessageBox.confirm(`是否确认通过“${row.goodsName}”的商品申请？`, '提示', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await passAdminGoodsApply(row.id)
      ElMessage.success('通过成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm(`是否确认拒绝“${row.goodsName}”的商品申请？`, '提示', {
    confirmButtonText: '拒绝',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await rejectAdminGoodsApply(row.id)
      ElMessage.success('拒绝成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    await downloadAdminFile('/admin/goodsapply/export', buildQuery(), `goodsapply_${Date.now()}.xlsx`)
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

.goods-img {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
}

.detail-img {
  width: 90px;
  height: 90px;
  border-radius: 6px;
  object-fit: cover;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
