<template>
  <div class="merchant-order">
    <van-nav-bar title="商家订单" left-arrow @click-left="$router.back()" />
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
          <!-- 第一行：用户信息 -->
          <div class="order-header">
            <div class="user-info">
              <img :src="$img(order.userImg)" :alt="order.userName" class="user-avatar" />
              <span class="user-name">{{ order.userName }}</span>
            </div>
            <div class="order-state">{{ order.orderState }}</div>
          </div>
          
          <!-- 第二行：商品信息 -->
          <div class="order-goods">
            <img :src="$img(order.goodsImg)" :alt="order.goodsName" class="goods-img" />
            <div class="goods-info">
              <h3 class="goods-name">{{ order.goodsName }}</h3>
              <p class="goods-desc">{{ order.remark || '无备注' }}</p>
              <div class="goods-meta">
                <span class="order-num">数量：{{ order.orderNum }}</span>
                <span class="total-price">总价：¥{{ order.totalPrice }}</span>
              </div>
            </div>
          </div>
          
          <!-- 第三行：地址信息 -->
          <div class="order-address" v-if="order.address">
            <div class="address-item">
              <span class="address-label">配送地址：</span>
              <span class="address-value">{{ order.address }}</span>
            </div>
          </div>
          
          <!-- 第四行：时间信息 -->
          <div class="order-times" v-if="order.orderState !== '已取消'">
            <div class="time-item" v-if="order.orderTime">
              <span class="time-label">下单时间：</span>
              <span class="time-value">{{ formatTime(order.orderTime) }}</span>
            </div>
            <div class="time-item" v-if="(order.orderState === '待发货' || order.orderState === '配送中' || order.orderState === '已送达' || order.orderState === '已完成') && order.payTime">
              <span class="time-label">支付时间：</span>
              <span class="time-value">{{ formatTime(order.payTime) }}</span>
            </div>
            <div class="time-item" v-if="order.orderState === '已完成' && order.finishTime">
              <span class="time-label">完成时间：</span>
              <span class="time-value">{{ formatTime(order.finishTime) }}</span>
            </div>
          </div>
          
          <!-- 第五行：操作按钮 -->
          <div class="order-actions">
            <van-button
              size="small"
              plain
              type="primary"
              @click="contactBuyer(order)"
            >
              联系买家
            </van-button>
            <van-button
              v-if="order.orderState === '待发货'"
              type="primary"
              size="small"
              @click="startDelivery(order.id)"
            >
              开始配送
            </van-button>
            <van-button
              v-if="order.orderState === '配送中'"
              type="success"
              size="small"
              @click="chooseDeliveryPhoto(order.id)"
            >
              拍照送达
            </van-button>
          </div>
        </div>
      </div>
      
      <!-- 暂无订单提示 -->
      <div class="empty-tip" v-else>
        <van-empty description="暂无订单" />
      </div>
    </div>

    <input
      ref="deliveryInput"
      type="file"
      accept="image/*"
      capture="environment"
      style="display: none"
      @change="handleDeliveryPhotoChange"
    />
  </div>
</template>

<script>
import { showToast, showConfirmDialog } from 'vant';

export default {
  name: 'MerchantOrder',
  data() {
    return {
      active: 0,
      searchKeyword: '',
      orderList: [],
      loading: false,
      deliveryOrderId: null,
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
        const response = await fetch('/orders/merchantList', {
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
          showToast(this.getErrorMessage(data, '获取订单失败'));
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
    
    // 格式化时间
    formatTime(timeString) {
      if (!timeString) return '';
      
      try {
        const date = new Date(timeString);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        
        return `${year}-${month}-${day} ${hours}:${minutes}`;
      } catch (error) {
        console.error('时间格式化错误:', error);
        return timeString;
      }
    },
    
    // 开始配送
    async startDelivery(orderId) {
      showConfirmDialog({
        title: '确认开始配送',
        message: '确定要开始配送这个订单吗？',
      }).then(async () => {
        try {
          const response = await fetch(`/orders/update?id=${orderId}`, {
            method: 'GET',
            credentials: 'include'
          });
          
          const data = await response.json();
          
          if (data.code === 0) {
            showToast('开始配送成功');
            // 重新加载订单列表
            this.searchOrders();
          } else {
            showToast(this.getErrorMessage(data, '开始配送失败'));
          }
        } catch (error) {
          console.error('开始配送失败:', error);
          showToast('开始配送失败');
        }
      }).catch(() => {
        // 用户取消
      });
    },
    
    getErrorMessage(data, fallback) {
      if (data && data.description && data.description.trim() !== '') {
        return data.description;
      }
      return (data && data.message) || fallback;
    },

    // 联系买家
    async contactBuyer(order) {
      try {
        const response = await fetch('/im/start', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
          body: JSON.stringify({ orderId: order.id })
        });
        const data = await response.json();
        if (data.code === 40100) {
          showToast('请先登录');
          this.$router.push('/login');
          return;
        }
        if (data.code === 0 && data.data) {
          this.$router.push({ path: '/chat-window', query: { conversationId: data.data } });
        } else {
          showToast(this.getErrorMessage(data, '发起会话失败'));
        }
      } catch (error) {
        console.error('联系买家失败:', error);
        showToast('联系买家失败，请稍后重试');
      }
    },

    // 拍照送达：打开相机/选择图片
    chooseDeliveryPhoto(orderId) {
      this.deliveryOrderId = orderId;
      if (this.$refs.deliveryInput) {
        this.$refs.deliveryInput.value = '';
        this.$refs.deliveryInput.click();
      }
    },

    // 上传送达照片并发送到聊天框
    async handleDeliveryPhotoChange(event) {
      const file = event.target.files && event.target.files[0];
      if (!file || !this.deliveryOrderId) return;
      if (!file.type.startsWith('image/')) {
        showToast('请选择图片文件');
        event.target.value = '';
        return;
      }
      const orderId = this.deliveryOrderId;
      const formData = new FormData();
      formData.append('id', orderId);
      formData.append('file', file);
      try {
        const response = await fetch('/orders/deliver', {
          method: 'POST',
          credentials: 'include',
          body: formData
        });
        const data = await response.json();
        if (data.code === 40100) {
          showToast('请先登录');
          this.$router.push('/login');
          return;
        }
        if (data.code === 0) {
          showToast('已送达，照片已发送到聊天框');
          this.searchOrders();
        } else {
          showToast(this.getErrorMessage(data, '送达失败'));
        }
      } catch (error) {
        console.error('送达失败:', error);
        showToast('送达失败，请稍后重试');
      } finally {
        event.target.value = '';
        this.deliveryOrderId = null;
      }
    }
  }
}
</script>

<style scoped>
.merchant-order {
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

/* 第一行：用户信息 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  min-height: 32px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name {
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

/* 第三行：地址信息 */
.order-address {
  margin-bottom: 12px;
  padding: 8px 0;
  border-top: 1px solid #f0f0f0;
}

.address-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12px;
}

.address-label {
  color: #999;
  white-space: nowrap;
}

.address-value {
  color: #666;
  flex: 1;
  line-height: 1.4;
}

/* 第四行：时间信息 */
.order-times {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
  padding: 8px 0;
  border-top: 1px solid #f0f0f0;
}

.time-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}

.time-label {
  color: #999;
}

.time-value {
  color: #666;
}

/* 第五行：操作按钮 - 商家订单页面不需要操作按钮 */
.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  min-height: 32px;
}

/* 暂无订单提示 */
.empty-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
}
</style>