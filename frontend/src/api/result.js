import request from '@/api/index'

export function getEegResults(params) {
  return request({
    url: '/result/eeg',
    method: 'get',
    params
  })
}

export function getEcgResults(params) {
  return request({
    url: '/result/ecg',
    method: 'get',
    params
  })
}

export function getBehaviorResults(params) {
  return request({
    url: '/result/behavior',
    method: 'get',
    params
  })
}

export function getResultDetail(id) {
  return request({
    url: `/result/detail/${id}`,
    method: 'get'
  })
}

export function downloadResult(id) {
  return request({
    url: `/result/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

export function getResultChartData(id) {
  return request({
    url: `/result/chart/${id}`,
    method: 'get'
  })
}
