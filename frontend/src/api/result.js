import request from '@/api/index'

export function getEegResults(params) {
  return request({
    url: '/management/result',
    method: 'get',
    params: { ...params, dataType: 'eeg' }
  })
}

export function getEcgResults(params) {
  return request({
    url: '/management/result',
    method: 'get',
    params: { ...params, dataType: 'ecg' }
  })
}

export function getBehaviorResults(params) {
  return request({
    url: '/management/result',
    method: 'get',
    params: { ...params, dataType: 'behavior' }
  })
}

export function getResultDetail(id) {
  return request({
    url: `/management/result/${id}`,
    method: 'get'
  })
}

export function downloadResult(id) {
  return request({
    url: `/management/download/result/${id}`,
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