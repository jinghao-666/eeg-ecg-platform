package com.eeg.service;

import com.eeg.common.Result;
import com.eeg.vo.ProcessTaskVO;

import java.util.Map;

public interface ProcessService  {
    
    Result<ProcessTaskVO> submitTask(Long fileId, String dataType, String taskType);
    
    Result<Map<String, Object>> getPendingTasks(long page, long pageSize);
    
    Result<Map<String, Object>> getRunningTasks(long page, long pageSize);
    
    Result<Map<String, Object>> getTaskHistory(long page, long pageSize, String status);

    Result<Map<String, Object>> getProcessLogs(long page, long pageSize);
    
    Result<ProcessTaskVO> getTaskDetail(Long taskId);
    
    Result<String> startProcessing(Long taskId);
    
    Result<String> cancelTask(Long taskId);
    
    Result<String> deleteTask(Long taskId);
}
