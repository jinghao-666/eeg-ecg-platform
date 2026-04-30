import request from '@/api/index'

export function uploadEeg(data) {
  return request({
    url: '/upload/eeg',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadEcg(data) {
  return request({
    url: '/upload/ecg',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadBehavior(data) {
  return request({
    url: '/upload/behavior',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadAnalysis(data) {
  return request({
    url: '/upload/analysis',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function getUploadList(params) {
  return request({
    url: '/upload/list',
    method: 'get',
    params
  })
}

export function deleteUploadFile(id) {
  return request({
    url: `/upload/${id}`,
    method: 'delete'
  })
}
