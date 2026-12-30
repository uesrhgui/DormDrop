// 后台管理接口封装
function getErrorMessage(data, fallback = '请求失败') {
  if (data && data.description && data.description.trim() !== '') {
    return data.description
  }
  if (data && data.message) {
    return data.message
  }
  return fallback
}

async function request(url, options = {}) {
  let response
  try {
    response = await fetch(url, {
      credentials: 'include',
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {})
      }
    })
  } catch (error) {
    throw new Error('网络异常，请稍后重试')
  }
  if (!response.ok) {
    throw new Error(`请求失败(${response.status})`)
  }
  const data = await response.json()
  if (data.code === 40100) {
    localStorage.removeItem('adminUser')
    if (window.location.pathname !== '/admin/login') {
      window.location.href = '/admin/login'
    }
    throw new Error(getErrorMessage(data, '请先登录'))
  }
  if (data.code !== 0) {
    throw new Error(getErrorMessage(data))
  }
  return data.data
}

function post(url, data) {
  return request(url, {
    method: 'POST',
    body: JSON.stringify(data === undefined ? {} : data)
  })
}

function get(url) {
  return request(url, { method: 'GET' })
}

// 管理员登录
export async function adminLogin(userAccount, userPassword) {
  const data = await post('/user/login', { userAccount, userPassword })
  if (!data || data.userRole !== 0) {
    await fetch('/user/logout', { method: 'POST', credentials: 'include' }).catch(() => {})
    throw new Error('该账号没有管理员权限')
  }
  localStorage.setItem('adminUser', JSON.stringify(data))
  return data
}

// 管理员退出登录
export async function adminLogout() {
  try {
    await fetch('/user/logout', { method: 'POST', credentials: 'include' })
  } catch (error) {
    console.error('退出登录失败:', error)
  } finally {
    localStorage.removeItem('adminUser')
  }
}

// 统计数据
export function getAdminStats() {
  return get('/admin/stats')
}

// 商品管理
export function listAdminGoods(query) {
  return post('/admin/goods/list', query)
}

export function getAdminGoods(id) {
  return get(`/admin/goods/detail?id=${id}`)
}

export function getAdminGoodsClasses() {
  return get('/admin/goods/classes')
}

export function addAdminGoods(data) {
  return post('/admin/goods/add', data)
}

export function updateAdminGoods(data) {
  return post('/admin/goods/update', data)
}

export function deleteAdminGoods(ids) {
  return post('/admin/goods/delete', ids)
}

// 商品申请管理
export function listAdminGoodsApply(query) {
  return post('/admin/goodsapply/list', query)
}

export function getAdminGoodsApply(id) {
  return get(`/admin/goodsapply/detail?id=${id}`)
}

export function passAdminGoodsApply(id) {
  return post('/admin/goodsapply/pass', { id })
}

export function rejectAdminGoodsApply(id) {
  return post('/admin/goodsapply/reject', { id })
}

// 商家申请管理
export function listAdminMerchantApply(query) {
  return post('/admin/merchantapply/list', query)
}

export function passAdminMerchantApply(id) {
  return post('/admin/merchantapply/pass', { id })
}

export function rejectAdminMerchantApply(id) {
  return post('/admin/merchantapply/reject', { id })
}

// 客户管理
export function listAdminUsers(query) {
  return post('/admin/user/list', query)
}

export function getAdminUser(id) {
  return get(`/admin/user/detail?id=${id}`)
}

export function addAdminUser(data) {
  return post('/admin/user/add', data)
}

export function updateAdminUser(data) {
  return post('/admin/user/update', data)
}

export function deleteAdminUsers(ids) {
  return post('/admin/user/delete', ids)
}

// 文件导出
export async function downloadAdminFile(url, body, filename) {
  let response
  try {
    response = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify(body || {})
    })
  } catch (error) {
    throw new Error('网络异常，请稍后重试')
  }
  const contentType = response.headers.get('content-type') || ''
  if (contentType.includes('application/json')) {
    const data = await response.json()
    if (data.code === 40100) {
      localStorage.removeItem('adminUser')
      window.location.href = '/admin/login'
    }
    throw new Error(getErrorMessage(data, '导出失败'))
  }
  if (!response.ok) {
    throw new Error('导出失败')
  }
  const blob = await response.blob()
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(link.href)
}
