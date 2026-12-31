<template>
  <div class="order">
    <van-nav-bar title="订单页" />
    <van-search
      v-model="searchKeyword"
      placeholder="请输入商品名称搜索"
      shape="round"
      show-action
    >
      <template #action>
        <div @click="onSearch">搜索</div>
      </template>
    </van-search>

    <van-tabs v-model="active" @change="onTabChange" @click="onTabClick">
        <van-tab title="待付款" name="0"></van-tab>
        <van-tab title="待发货" name="1"></van-tab>
        <van-tab title="配送中" name="2"></van-tab>
        <van-tab title="已送达" name="3"></van-tab>
        <van-tab title="已完成" name="4"></van-tab>
        <van-tab title="已取消" name="5"></van-tab>
    </van-tabs>

    <div class="content">
      <!-- 订单列表 -->
      <div class="order-list" v-if="orderList.length > 0">
        <div 
          v-for="order in orderList" 
          :key="order.id" 
          class="order-card"
        >
          <!-- 第一行：商家信息 -->
          <div class="order-header">
            <div class="merchant-info">
              <img :src="$img(order.merchantImg)" :alt="order.merchantName" class="merchant-avatar" />
              <span class="merchant-name">{{ order.merchantName }}</span>
            </div>
            <div class="order-state">{{ order.orderState }}</div>
          </div>
          
          <!-- 第二行：商品信息 -->
          <div class="order-goods">
            <img :src="$img(order.goodsImg)" :alt="order.goodsName" class="goods-img" />
            <div class="goods-info">
              <h3 class="goods-name">{{ order.goodsName }}</h3>
              <p class="goods-desc">{{ order.goodsDesc }}</p>
              <div class="goods-meta">
                <span class="order-num">数量：{{ order.orderNum }}</span>
                <span class="total-price">总价：¥{{ order.totalPrice }}</span>
              </div>
            </div>
          </div>
          
          <!-- 第三行：操作按钮 -->
          <div class="order-actions">
            <van-button 
              type="primary" 
              size="small" 
              class="view-order-btn"
              @click="viewOrderDetail(order.id)"
            >
              查看订单
            </van-button>
          </div>
        </div>
      </div>
      
      <!-- 暂无订单提示 -->
      <div class="empty-tip" v-else>
        <van-empty description="暂无订单" />
      </div>
    </div>
  </div>
</template>

<script>
import { showToast } from 'vant';
import { getErrorMessage } from '../utils/error'

export default {
  name: 'Order',
  data() {
    return {
      active: 0,
      searchKeyword: '',
      orderList: [],
      loading: false,
      // 订单状态映射
      orderStates: ['待付款', '待发货', '配送中', '已送达', '已完成', '已取消']
    };
  },
  mounted() {
    // 页面加载时自动搜索订单
    this.searchOrders();
  },
  methods: {
    // 获取当前tab对应的订单状态
    getCurrentOrderState() {
      return this.orderStates[this.active];
    },
    
    // 搜索订单
    async searchOrders() {
      this.loading = true;
      try {
        const response = await fetch('/orders/myList', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
          body: JSON.stringify({
            orderState: this.getCurrentOrderState(),
            goodsName: this.searchKeyword || null
          })
        });
        
        const data = await response.json();
        
        if (data.code === 0) {
          this.orderList = data.data || [];
        } else {
          showToast(getErrorMessage(data, '获取订单失败'));
          this.orderList = [];
        }
      } catch (error) {
        console.error('搜索订单失败:', error);
        showToast('搜索订单失败');
        this.orderList = [];
      } finally {
        this.loading = false;
      }
    },
    
    // tab切换事件
    onTabChange(index) {
      this.active = index;
      this.searchOrders();
    },
    
    // 搜索事件
    onSearch() {
      this.searchOrders();
    },
    
    // tab点击事件（处理点击当前已激活的tab）
    onTabClick(tab) {
      // 如果点击的是当前已激活的tab，则重新搜索
      if (this.active === tab.name) {
        this.searchOrders();
      }
    },
    
    // 查看订单详情
    viewOrderDetail(orderId) {
      this.$router.push({
        path: '/order-detail',
        query: { id: orderId }
      });
    }
  }
}
</script>

<style scoped>
.order {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.content {
  padding: 16px;
}

/* 订单列表 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 订单卡片 */
.order-card {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 第一行：商家信息 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  min-height: 32px;
}

.merchant-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.merchant-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.merchant-name {
  font-size: 14px;
  color: #333;
}

.order-state {
  font-size: 12px;
  color: #666;
  padding: 4px 8px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

/* 第二行：商品信息 */
.order-goods {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.goods-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  object-fit: cover;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.goods-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0;
}

.goods-desc {
  font-size: 12px;
  color: #666;
  margin: 0;
  line-height: 1.4;
}

.goods-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
}

.order-num,
.total-price {
  font-size: 12px;
  color: #999;
}

.total-price {
  color: #ff4444;
  font-weight: 500;
}

/* 第三行：操作按钮 */
.order-actions {
  display: flex;
  justify-content: flex-end;
  min-height: 32px;
}

.view-order-btn {
  font-size: 12px;
  padding: 4px 12px;
}

/* 暂无订单提示 */
.empty-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
}
</style>