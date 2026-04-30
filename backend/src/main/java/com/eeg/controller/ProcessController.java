package com.eeg.controller;

import com.eeg.common.Result;
import com.eeg.service.ProcessService;
import com.eeg.vo.ProcessTaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/process")
@RequiredArgsConstructor
public class ProcessController {
    
    private final ProcessService processService;
    
    @PostMapping("/submit")
    public Result<ProcessTaskVO> submitTask(@RequestBody Map<String, String> params) {
        Long fileId = Long.parseLong(params.get("fileId"));
        String dataType = params.get("dataType");
        String taskType = params.getOrDefault("taskType", "analysis");
        return processService.submitTask(fileId, dataType, taskType);
    }
    
    @GetMapping("/pending")
    public Result<Map<String, Object>> getPendingTasks(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize) {
        return processService.getPendingTasks(page, pageSize);
    }
    
    @GetMapping("/running")
    public Result<Map<String, Object>> getRunningTasks(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize) {
        return processService.getRunningTasks(page, pageSize);
    }

    @GetMapping("/logs")
    public Result<Map<String, Object>> getProcessLogs(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize) {
        return processService.getProcessLogs(page, pageSize);
    }
    
    @GetMapping("/history")
    public Result<Map<String, Object>> getTaskHistory(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
            @RequestParam(value = "status", required = false) String status) {
        return processService.getTaskHistory(page, pageSize, status);
    }
    
    @GetMapping("/detail/{id}")
    public Result<ProcessTaskVO> getTaskDetail(@PathVariable("id") Long taskId) {
        return processService.getTaskDetail(taskId);
    }
    
    @PostMapping("/start")
    public Result<String> startProcessing(@RequestBody Map<String, Long> payload) {
        Long taskId = payload.get("taskId");
        return processService.startProcessing(taskId);
    }
    
    @PostMapping("/stop/{id}")
    public Result<String> cancelTask(@PathVariable("id") Long taskId) {
        return processService.cancelTask(taskId);
    }
    
    @DeleteMapping("/{taskId}")
    public Result<String> deleteTask(@PathVariable("taskId") Long taskId) {
        return processService.deleteTask(taskId);
    }
}
