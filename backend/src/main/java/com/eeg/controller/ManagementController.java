package com.eeg.controller;

import com.eeg.common.Result;
import com.eeg.service.ManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/management")
@RequiredArgsConstructor
public class ManagementController {

    private final ManagementService managementService;

    @GetMapping("/original")
    public Result<Map<String, Object>> getOriginalData(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
            @RequestParam Map<String, String> params,
            HttpServletRequest request
    ) {
        Map<String, String> merged = mergeRangeParams(params, request, "uploadTime");
        return managementService.listOriginal(page, pageSize, merged);
    }

    @GetMapping("/result")
    public Result<Map<String, Object>> getResultData(
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
            @RequestParam Map<String, String> params,
            HttpServletRequest request
    ) {
        Map<String, String> merged = mergeRangeParams(params, request, "processTime");
        return managementService.listResult(page, pageSize, merged);
    }

    @DeleteMapping("/original/{id}")
    public Result<String> deleteOriginal(@PathVariable("id") Long id) {
        return managementService.deleteOriginal(id);
    }

    @DeleteMapping("/result/{id}")
    public Result<String> deleteResult(@PathVariable("id") Long id) {
        return managementService.deleteResult(id);
    }

    @GetMapping("/download/original/{id}")
    public ResponseEntity<Resource> downloadOriginal(@PathVariable("id") Long id) {
        return managementService.downloadOriginal(id);
    }

    @GetMapping("/download/result/{id}")
    public ResponseEntity<Resource> downloadResult(@PathVariable("id") Long id) {
        return managementService.downloadResult(id);
    }

    @PostMapping("/reprocess/{id}")
    public Result<String> reprocess(@PathVariable("id") Long originalFileId) {
        return managementService.reprocess(originalFileId);
    }

    /**
     * 兼容 el-date-picker daterange 参数序列化成重复参数的情况。
     * Spring 用 @RequestParam Map 时会丢失重复键，所以这里从 request 里补回来。
     */
    private Map<String, String> mergeRangeParams(Map<String, String> params, HttpServletRequest request, String key) {
        Map<String, String> merged = new HashMap<>(params);
        String[] values = request.getParameterValues(key);
        if (values == null || values.length == 0) {
            values = request.getParameterValues(key + "[]");
        }
        if (values != null && values.length >= 2) {
            merged.put(key + "[0]", values[0]);
            merged.put(key + "[1]", values[1]);
        }
        return merged;
    }
}

