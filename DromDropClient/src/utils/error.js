// 统一错误信息提取：后端业务错误通常把具体原因放在 description，
// message 是通用错误码说明，因此优先读取 description，其次 message。
export function getErrorMessage(data, fallback = '操作失败') {
  if (data && typeof data === 'object') {
    if (data.description != null && String(data.description).trim() !== '') {
      return String(data.description)
    }
    if (data.message != null && String(data.message).trim() !== '') {
      return String(data.message)
    }
  }
  return fallback
}
