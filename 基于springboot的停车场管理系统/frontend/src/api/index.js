import request from './request'

export const auth = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data)
}

export const user = {
  page: (params) => request.get('/sys/user/page', { params }),
  getById: (id) => request.get(`/sys/user/${id}`),
  getRoleIds: (id) => request.get(`/sys/user/${id}/roles`),
  save: (data) => request.post('/sys/user/save', data),
  updateRoles: (userId, roleIds) => request.post(`/sys/user/${userId}/roles`, roleIds),
  delete: (id) => request.delete(`/sys/user/${id}`)
}

export const role = {
  list: () => request.get('/sys/role/list'),
  save: (data) => request.post('/sys/role/save', data)
}

export const zone = {
  list: () => request.get('/parking/zone/list'),
  getById: (id) => request.get(`/parking/zone/${id}`),
  save: (data) => request.post('/parking/zone/save', data),
  delete: (id) => request.delete(`/parking/zone/${id}`)
}

export const space = {
  list: (zoneId) => request.get('/parking/space/list', { params: { zoneId } }),
  getById: (id) => request.get(`/parking/space/${id}`),
  save: (data) => request.post('/parking/space/save', data),
  batch: (zoneId, count) => request.post('/parking/space/batch', null, { params: { zoneId, count } }),
  delete: (id) => request.delete(`/parking/space/${id}`)
}

export const billingRule = {
  list: () => request.get('/billing/rule/list'),
  getDefault: () => request.get('/billing/rule/default'),
  getById: (id) => request.get(`/billing/rule/${id}`),
  save: (data) => request.post('/billing/rule/save', data),
  delete: (id) => request.delete(`/billing/rule/${id}`)
}

export const entryExit = {
  entry: (data) => request.post('/parking/entry/in', data),
  exit: (data) => request.post('/parking/entry/out', data),
  pay: (data) => request.post('/parking/entry/pay', data)
}

export const order = {
  page: (params) => request.get('/parking/order/page', { params })
}

export const record = {
  page: (params) => request.get('/parking/record/page', { params })
}

export const reservation = {
  page: (params) => request.get('/parking/reservation/page', { params }),
  save: (data) => request.post('/parking/reservation/save', data),
  cancel: (id) => request.post(`/parking/reservation/cancel/${id}`)
}

export const monthlyCard = {
  typeList: (status) => request.get('/monthly/type/list', { params: { status } }),
  typeById: (id) => request.get(`/monthly/type/${id}`),
  saveType: (data) => request.post('/monthly/type/save', data),
  my: () => request.get('/monthly/my'),
  purchase: (data) => request.post('/monthly/purchase', data)
}

export const coupon = {
  page: (params) => request.get('/coupon/page', { params }),
  save: (data) => request.post('/coupon/save', data),
  delete: (id) => request.delete(`/coupon/${id}`),
  my: (status) => request.get('/coupon/my', { params: { status } }),
  receive: (couponId) => request.post(`/coupon/receive/${couponId}`)
}

export const blacklist = {
  page: (params) => request.get('/blacklist/page', { params }),
  save: (data) => request.post('/blacklist/save', data),
  delete: (id) => request.delete(`/blacklist/${id}`)
}

export const dashboard = {
  overview: () => request.get('/dashboard/overview'),
  revenue: (params) => request.get('/dashboard/revenue', { params }),
  heat: (params) => request.get('/dashboard/heat', { params })
}
