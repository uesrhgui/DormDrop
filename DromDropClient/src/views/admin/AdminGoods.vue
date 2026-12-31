<template>
  <div class="admin-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline label-width="72px">
        <el-form-item label="商品名称">
          <el-input v-model="query.goodsName" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="商家ID">
          <el-input v-model="query.merchantId" placeholder="请输入商家ID" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="商品类型">
          <el-select v-model="query.goodsClass" placeholder="全部" clearable style="width: 140px">
            <el-option v-for="item in goodsClasses" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="0" />
            <el-option label="已下架" :value="1" />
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
        <el-button type="primary" @click="handleAdd">新增商品</el-button>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
        <el-button type="warning" @click="handleExport">导出</el-button>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="goodsList"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="商品图片" width="90" align="center">
          <template #default="{ row }">
            <img v-if="row.goodsImg" :src="$img(row.goodsImg)" class="goods-img" alt="商品图片" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="merchantId" label="商家ID" width="90" align="center" />
        <el-table-column label="商品类型" width="100" align="center">
          <template #default="{ row }">{{ getClassName(row.goodsClass) }}</template>
        </el-table-column>
        <el-table-column prop="goodsPrice" label="价格" width="90" align="center" />
        <el-table-column prop="soldNum" label="已售" width="70" align="center" />
        <el-table-column prop="remainNum" label="库存" width="70" align="center" />
        <el-table-column label="生产时间" width="110" align="center">
          <template #default="{ row }">{{ formatDate(row.goodsTime) || '-' }}</template>
        </el-table-column>
        <el-table-column label="保质期(天)" width="100" align="center">
          <template #default="{ row }">{{ row.goodsShelf != null ? row.goodsShelf : '无' }}</template>
        </el-table-column>
        <el-table-column prop="goodsDesc" label="商品说明" min-width="150" show-overflow-tooltip />
        <el-table-column prop="exchangeNote" label="换物备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'">
              {{ row.status === 0 ? '正常' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '修改商品' : '新增商品'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="商家ID" prop="merchantId">
          <el-input-number v-model="form.merchantId" :min="1" :controls="false" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片" prop="goodsImg">
          <el-input v-model="form.goodsImg" placeholder="请输入商品图片链接" />
        </el-form-item>
        <el-form-item label="商品价格" prop="goodsPrice">
          <el-input-number v-model="form.goodsPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品类型" prop="goodsClass">
          <el-select v-model="form.goodsClass" placeholder="请选择商品类型" style="width: 100%">
            <el-option v-for="item in goodsClasses" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择商品状态" style="width: 100%">
            <el-option label="正常" :value="0" />
            <el-option label="已下架" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="已售数" prop="soldNum">
          <el-input-number v-model="form.soldNum" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="剩余数量" prop="remainNum">
          <el-input-number v-model="form.remainNum" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-checkbox v-model="form.hasExpiry">有生产日期和保质期</el-checkbox>
        </el-form-item>
        <el-form-item label="生产时间" prop="goodsTime" v-if="form.hasExpiry">
          <el-date-picker
            v-model="form.goodsTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择生产时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="保质期(天)" prop="goodsShelf" v-if="form.hasExpiry">
          <el-input-number v-model="form.goodsShelf" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品说明" prop="goodsDesc">
          <el-input v-model="form.goodsDesc" type="textarea" :rows="3" placeholder="请输入商品说明" />
        </el-form-item>
        <el-form-item label="换物备注" prop="exchangeNote">
          <el-input
            v-model="form.exchangeNote"
            type="textarea"
            :rows="2"
            maxlength="500"
            show-word-limit
            placeholder="如：可用XXX交换"
          />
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
  addAdminGoods,
  deleteAdminGoods,
  downloadAdminFile,
  getAdminGoods,
  getAdminGoodsClasses,
  listAdminGoods,
  updateAdminGoods
} from '../../api/admin'
import { formatDate } from '../../utils/date'

const tableRef = ref()
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const goodsList = ref([])
const goodsClasses = ref([])
const total = ref(0)
const selectedIds = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  goodsName: '',
  merchantId: '',
  goodsClass: null,
  status: null
})

const defaultForm = () => ({
  id: null,
  merchantId: null,
  goodsName: '',
  goodsImg: '',
  goodsPrice: 0,
  soldNum: 0,
  remainNum: 1,
  goodsTime: '',
  goodsShelf: 1,
  hasExpiry: true,
  goodsDesc: '',
  exchangeNote: '',
  goodsClass: null,
  status: 0
})
const form = reactive(defaultForm())

const rules = {
  merchantId: [{ required: true, message: '请输入商家ID', trigger: 'blur' }],
  goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  goodsImg: [{ required: true, message: '请输入商品图片链接', trigger: 'blur' }],
  goodsPrice: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  goodsClass: [{ required: true, message: '请选择商品类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择商品状态', trigger: 'change' }],
  remainNum: [{ required: true, message: '请输入剩余数量', trigger: 'blur' }],
  goodsTime: [{ required: true, message: '请选择生产时间', trigger: 'change' }],
  goodsShelf: [{ required: true, message: '请输入保质期', trigger: 'blur' }]
}

const buildQuery = () => ({
  pageNum: query.pageNum,
  pageSize: query.pageSize,
  goodsName: query.goodsName || null,
  merchantId: query.merchantId === '' || query.merchantId === null ? null : Number(query.merchantId),
  goodsClass: query.goodsClass,
  status: query.status
})

const getClassName = (goodsClass) => {
  const item = goodsClasses.value.find((goodsclass) => goodsclass.id === goodsClass)
  return item ? item.name : '-'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await listAdminGoods(buildQuery())
    goodsList.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  query.pageNum = 1
  getList()
}

const resetQuery = () => {
  query.goodsName = ''
  query.merchantId = ''
  query.goodsClass = null
  query.status = null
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
    const data = await getAdminGoods(row.id)
    Object.assign(form, data)
    form.hasExpiry = Boolean(data.goodsTime) || (data.goodsShelf !== null && data.goodsShelf !== undefined)
    form.goodsTime = formatDate(data.goodsTime)
    if (!form.hasExpiry) {
      form.goodsTime = ''
      form.goodsShelf = null
    }
    form.exchangeNote = data.exchangeNote || ''
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '获取商品详情失败')
  }
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = { ...form }
      if (!payload.hasExpiry) {
        payload.goodsTime = null
        payload.goodsShelf = null
      }
      delete payload.hasExpiry
      if (payload.id) {
        await updateAdminGoods(payload)
        ElMessage.success('修改成功')
      } else {
        delete payload.id
        await addAdminGoods(payload)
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
  ElMessageBox.confirm(`是否确认删除商品“${row.goodsName}”？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminGoods([row.id])
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`是否确认删除选中的 ${selectedIds.value.length} 个商品？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminGoods(selectedIds.value)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    await downloadAdminFile('/admin/goods/export', buildQuery(), `goods_${Date.now()}.xlsx`)
  } catch (error) {
    ElMessage.error(error.message || '导出失败')
  }
}

onMounted(async () => {
  try {
    goodsClasses.value = await getAdminGoodsClasses()
  } catch (error) {
    ElMessage.error(error.message || '获取商品分类失败')
  }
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

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
