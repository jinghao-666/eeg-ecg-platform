package com.eeg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eeg.common.Result;
import com.eeg.entity.ResultFile;
import com.eeg.entity.UploadFile;
import com.eeg.entity.User;
import com.eeg.exception.BusinessException;
import com.eeg.mapper.ResultFileMapper;
import com.eeg.mapper.UploadFileMapper;
import com.eeg.service.ManagementService;
import com.eeg.service.ProcessService;
import com.eeg.vo.ManagementOriginalVO;
import com.eeg.vo.ManagementResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ManagementServiceImpl implements ManagementService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.result-dir:results}")
    private String resultDir;

    private final UploadFileMapper uploadFileMapper;
    private final ResultFileMapper resultFileMapper;
    private final ProcessService processService;

    @Override
    public Result<Map<String, Object>> listOriginal(long page, long pageSize, Map<String, String> params) {
        User current = requireCurrentUser();

        Page<UploadFile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<UploadFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UploadFile::getUserId, current.getId());

        String fileName = trimToNull(params.get("fileName"));
        if (fileName != null) {
            wrapper.like(UploadFile::getOriginalName, fileName);
        }

        String dataType = trimToNull(params.get("dataType"));
        if (dataType != null) {
            wrapper.eq(UploadFile::getType, dataType);
        }

        LocalDateTime[] range = parseRange(params, "uploadTime");
        if (range[0] != null) {
            wrapper.ge(UploadFile::getCreatedTime, range[0]);
        }
        if (range[1] != null) {
            wrapper.le(UploadFile::getCreatedTime, range[1]);
        }

        wrapper.orderByDesc(UploadFile::getCreatedTime);
        IPage<UploadFile> result = uploadFileMapper.selectPage(p, wrapper);

        Page<ManagementOriginalVO> voPage = new Page<>(page, pageSize);
        voPage.setTotal(result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toOriginalVO).toList());

        Map<String, Object> data = new HashMap<>();
        data.put("list", voPage.getRecords());
        data.put("total", voPage.getTotal());
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> listResult(long page, long pageSize, Map<String, String> params) {
        User current = requireCurrentUser();

        Page<ResultFile> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<ResultFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResultFile::getUserId, current.getId());

        String id = trimToNull(params.get("id"));
        if (id != null) {
            try {
                wrapper.eq(ResultFile::getId, Long.parseLong(id));
            } catch (NumberFormatException ignored) {
                // ignore invalid id filter
            }
        }

        String originalFile = trimToNull(params.get("originalFile"));
        if (originalFile != null) {
            wrapper.like(ResultFile::getOriginalName, originalFile);
        }

        LocalDateTime[] range = parseRange(params, "processTime");
        if (range[0] != null) {
            wrapper.ge(ResultFile::getCreatedTime, range[0]);
        }
        if (range[1] != null) {
            wrapper.le(ResultFile::getCreatedTime, range[1]);
        }

        wrapper.orderByDesc(ResultFile::getCreatedTime);
        IPage<ResultFile> result = resultFileMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords().stream().map(this::toResultVO).toList());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @Override
    public Result<String> deleteOriginal(Long id) {
        User current = requireCurrentUser();
        UploadFile record = uploadFileMapper.selectById(id);
        if (record == null) {
            return Result.fail(404, "文件不存在");
        }
        if (record.getUserId() != null && !record.getUserId().equals(current.getId())) {
            return Result.fail(403, "无权限删除该文件");
        }

        try {
            Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path typeDir = baseDir.resolve(record.getType()).normalize();
            Path target = typeDir.resolve(record.getStoredName()).normalize();
            if (target.startsWith(typeDir) && Files.exists(target)) {
                Files.delete(target);
            }
        } catch (IOException e) {
            return Result.fail(500, "删除文件失败: " + e.getMessage());
        }

        uploadFileMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    @Override
    public Result<String> deleteResult(Long id) {
        User current = requireCurrentUser();
        ResultFile record = resultFileMapper.selectById(id);
        if (record == null) {
            return Result.fail(404, "结果不存在");
        }
        if (record.getUserId() != null && !record.getUserId().equals(current.getId())) {
            return Result.fail(403, "无权限删除该结果");
        }

        try {
            Path baseDir = Paths.get(resultDir).toAbsolutePath().normalize();
            Path typeDir = baseDir.resolve(record.getDataType()).normalize();
            Path target = typeDir.resolve(record.getStoredName()).normalize();
            if (target.startsWith(typeDir) && Files.exists(target)) {
                Files.delete(target);
            }
        } catch (IOException e) {
            return Result.fail(500, "删除结果文件失败: " + e.getMessage());
        }

        resultFileMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    @Override
    public ResponseEntity<Resource> downloadOriginal(Long id) {
        User current = requireCurrentUser();
        UploadFile record = uploadFileMapper.selectById(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        if (record.getUserId() != null && !record.getUserId().equals(current.getId())) {
            return ResponseEntity.status(403).build();
        }

        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path typeDir = baseDir.resolve(record.getType()).normalize();
        Path target = typeDir.resolve(record.getStoredName()).normalize();
        if (!target.startsWith(typeDir) || !Files.exists(target)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(target.toFile());
        return buildDownloadResponse(resource, record.getOriginalName(), record.getContentType());
    }

    @Override
    public ResponseEntity<Resource> downloadResult(Long id) {
        User current = requireCurrentUser();
        ResultFile record = resultFileMapper.selectById(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        if (record.getUserId() != null && !record.getUserId().equals(current.getId())) {
            return ResponseEntity.status(403).build();
        }

        Path baseDir = Paths.get(resultDir).toAbsolutePath().normalize(); // 获取结果目录的绝对路径
        Path typeDir = baseDir.resolve(record.getDataType()).normalize(); // 拼接数据类型子目录
        Path target = typeDir.resolve(record.getStoredName()).normalize(); // 拼接文件名（storedName）
        if (!target.startsWith(typeDir) || !Files.exists(target)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(target.toFile());
        return buildDownloadResponse(resource, record.getOriginalName(), record.getContentType());
    }

    @Override
    public Result<String> reprocess(Long originalFileId) {
        User current = requireCurrentUser();
        UploadFile file = uploadFileMapper.selectById(originalFileId);
        if (file == null) {
            return Result.fail(404, "原始文件不存在");
        }
        if (file.getUserId() != null && !file.getUserId().equals(current.getId())) {
            return Result.fail(403, "无权限操作该文件");
        }
        // 复用现有处理任务提交逻辑，taskType 默认 analysis
        processService.submitTask(originalFileId, file.getType(), "analysis");
        return Result.success("已提交重新处理任务", null);
    }

    private User requireCurrentUser() {
        User current = UserServiceImpl.getCurrentUser();
        if (current == null) {
            throw new BusinessException(401, "未登录");
        }
        return current;
    }

    private ManagementOriginalVO toOriginalVO(UploadFile f) {
        return new ManagementOriginalVO(
                f.getId(),
                f.getOriginalName(),
                f.getType(),
                f.getSize(),
                f.getCreatedTime(),
                f.getStatus(),
                f.getUrl()
        );
    }

    private ManagementResultVO toResultVO(ResultFile f) {
        String originalName = f.getOriginalName();
        String fileName = originalName;
        String fileType = null;
        if (originalName != null) {
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex > 0 && dotIndex < originalName.length() - 1) {
                fileName = originalName.substring(0, dotIndex);
                fileType = originalName.substring(dotIndex + 1).toLowerCase();
            }
        }

        return new ManagementResultVO(
                f.getId(),
                f.getOriginalName(),
                f.getDataType(),
                f.getSize(),
                f.getCreatedTime(),
                f.getStatus(),
                f.getUrl(),
                fileName,
                fileType
        );
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    /**
     * 兼容前端 el-date-picker daterange 的多种序列化方式：
     * - uploadTime[0], uploadTime[1]
     * - uploadTime[]=...
     * - uploadTime=...（单值忽略）
     */
    private LocalDateTime[] parseRange(Map<String, String> params, String baseKey) {
        String start = params.get(baseKey + "[0]");
        String end = params.get(baseKey + "[1]");
        if (start == null) start = params.get(baseKey + "[]0");
        if (end == null) end = params.get(baseKey + "[]1");
        return new LocalDateTime[]{parseDateTime(start), parseDateTime(end)};
    }

    private LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) return null;
        // 常见：2024-12-20 或 2024-12-20 10:30:15 或 ISO 2024-12-20T10:30:15.000Z
        try {
            if (s.contains("T")) {
                // 去掉 Z 或毫秒
                String v = s.replace("Z", "");
                if (v.contains(".")) v = v.substring(0, v.indexOf('.'));
                return LocalDateTime.parse(v);
            }
            if (s.length() == 10) {
                return LocalDateTime.parse(s + "T00:00:00");
            }
            if (s.contains(" ")) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return LocalDateTime.parse(s, fmt);
            }
            return LocalDateTime.parse(s);
        } catch (Exception ignored) {
            return null;
        }
    }

    private ResponseEntity<Resource> buildDownloadResponse(Resource resource, String filename, String contentType) {
        String encoded = URLEncoder.encode(filename == null ? "download" : filename, StandardCharsets.UTF_8);
        String cd = "attachment; filename*=UTF-8''" + encoded;

        MediaType mt = MediaType.APPLICATION_OCTET_STREAM;
        if (contentType != null && !contentType.isBlank()) {
            try {
                mt = MediaType.parseMediaType(contentType);
            } catch (Exception ignored) {
            }
        }

        return ResponseEntity.ok()
                .contentType(mt)
                .header(HttpHeaders.CONTENT_DISPOSITION, cd)
                .body(resource);
    }
}

