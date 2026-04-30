package com.eeg.controller;

import com.eeg.common.Result;
import com.eeg.service.UploadService;
import com.eeg.vo.UploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/{type}")
    public Result<UploadVO> upload(@PathVariable("type") String type,
                                  @RequestParam("file") MultipartFile file) throws IOException {
        return uploadService.upload(type, file);
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(value = "page", defaultValue = "1") long page,
                                           @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
                                           @RequestParam(value = "type", required = false) String type) {
        return uploadService.list(page, pageSize, type);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable("id") Long id) throws IOException {
        return uploadService.delete(id);
    }
}

