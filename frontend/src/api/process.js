import request from '@/api/index'

export function getPendingTasks(params) {
  return request({
    url: '/process/pending',
    method: 'get',
    params
  })
}

export function getRunningTasks(params) {
  return request({
    url: '/process/running',
    method: 'get',
    params
  })
}

export function startProcess(data) {
  return request({
    url: '/process/start',
    method: 'post',
    data
  })
}

export function stopProcess(id) {
  return request({
    url: `/process/stop/${id}`,
    method: 'post'
  })
}

export function getProcessLogs(params) {
  return request({
    url: '/process/logs',
    method: 'get',
    params
  })
}

export function getProcessDetail(id) {
  return request({
    url: `/process/detail/${id}`,
    method: 'get'
  })
}
