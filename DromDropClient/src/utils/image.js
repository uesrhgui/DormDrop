// 图片地址处理：数据库统一存储 /upload/... 相对路径；
// 同时兼容历史数据中 http://localhost:80/upload/... 等绝对地址，统一转为相对路径，
// 让图片跟随当前页面访问的 IP / 域名加载。
export function resolveImageUrl(url) {
  if (!url || typeof url !== 'string') {
    return url || ''
  }
  const trimmed = url.trim()
  if (!trimmed) {
    return ''
  }
  if (/^https?:\/\//i.test(trimmed)) {
    const uploadIndex = trimmed.indexOf('/upload/')
    if (uploadIndex >= 0) {
      return trimmed.slice(uploadIndex)
    }
  }
  return trimmed
}
