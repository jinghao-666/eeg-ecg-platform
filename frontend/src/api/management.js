import request from '@/api/index'

export function getOriginalData(params) {
  return request({
    url: '/management/original',
    method: 'get',
    params
  })
}

export function getResultData(params) {
  return request({
    url: '/management/result',
    method: 'get',
    params
  })
}

export function deleteOriginalFile(id) {
  return request({
    url: `/management/original/${id}`,
    method: 'delete'
  })
}

export function deleteResultFile(id) {
  return request({
    url: `/management/result/${id}`,
    method: 'delete'
  })
}

export function downloadOriginalFile(id) {
  return request({
    url: `/management/download/original/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

export function downloadResultFile(id) {
  return request({
    url: `/management/download/result/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

export function reprocessFile(id) {
  return request({
    url: `/management/reprocess/${id}`,
    method: 'post'
  })
}

export function getSystemLogs(params) {
  return request({
    url: '/system/logs',
    method: 'get',
    params
  })
}

export function clearSystemLogs() {
  return request({
    url: '/system/logs/clear',
    method: 'post'
  })
}

export function exportSystemLogs(params) {
  return request({
    url: '/system/logs/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
