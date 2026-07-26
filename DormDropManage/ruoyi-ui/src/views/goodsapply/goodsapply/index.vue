<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="申请人ID" prop="applicantId">
        <el-input
          v-model="queryParams.applicantId"
          placeholder="请输入申请人ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['goodsapply:goodsapply:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="goodsapplyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="id" align="center" prop="id" />
      <el-table-column label="申请人ID" align="center" prop="applicantId" />
      <el-table-column label="商品名称" align="center" prop="goodsName" />
      <el-table-column label="商品图片" align="center" prop="goodsImg">
        <template slot-scope="scope">
          <img v-if="scope.row.goodsImg" :src="scope.row.goodsImg" style="width: 40px; height: 40px; border-radius: 50%;" />
          <span v-else>无头像</span>
        </template>
      </el-table-column>
      <el-table-column label="商品类型" align="center" prop="goodsType" />
      <el-table-column label="商品价格" align="center" prop="goodsPrice" />
      <el-table-column label="数量" align="center" prop="goodsNum" />
      <el-table-column label="生产时间" align="center" prop="goodsTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.goodsTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="保质期" align="center" prop="goodsShelf" />
      <el-table-column label="商品说明" align="center" prop="goodsDesc" />
      <el-table-column label="申请时间" align="center" prop="applyTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.applyTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="处理时间" align="center" prop="handleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.handleTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="处理状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.application_status" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <template v-if="scope.row.status === '待处理'">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-check"
              @click="handlePass(scope.row)"
              v-hasPermi="['goodsapply:goodsapply:pass']"
            >通过</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-close"
              @click="handleReject(scope.row)"
              v-hasPermi="['goodsapply:goodsapply:reject']"
            >拒绝</el-button>
          </template>
          <template v-else>
            <span class="processed-text">已处理</span>
          </template>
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
  </div>
</template>

<script>
import { listGoodsapply, getGoodsapply, delGoodsapply, addGoodsapply, updateGoodsapply, passGoodsapply, rejectGoodsapply } from "@/api/goodsapply/goodsapply"

export default {
  name: "Goodsapply",
  dicts: ['application_status'],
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
      // 商品申请表格数据
      goodsapplyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        applicantId: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询商品申请列表 */
    getList() {
      this.loading = true
      listGoodsapply(this.queryParams).then(response => {
        this.goodsapplyList = response.rows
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
        applicantId: null,
        goodsName: null,
        goodsImg: null,
        goodsPrice: null,
        goodsNum: null,
        goodsTime: null,
        goodsShelf: null,
        goodsDesc: null,
        goodsType: null,
        applyTime: null,
        handleTime: null,
        status: null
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
      this.open = true
      this.title = "添加商品申请"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getGoodsapply(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改商品申请"
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateGoodsapply(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addGoodsapply(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 通过按钮操作 */
    handlePass(row) {
      const id = row.id
      this.$modal.confirm('是否确认通过商品申请编号为"' + id + '"的数据项？').then(function() {
        return passGoodsapply({id: id})
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("通过成功")
      }).catch(() => {})
    },
    /** 拒绝按钮操作 */
    handleReject(row) {
      const id = row.id
      this.$modal.confirm('是否确认拒绝商品申请编号为"' + id + '"的数据项？').then(function() {
        return rejectGoodsapply({id: id})
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("拒绝成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('goodsapply/goodsapply/export', {
        ...this.queryParams
      }, `goodsapply_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

<style scoped>
.processed-text {
  color: #409EFF;
  font-weight: 500;
}
</style>
