package com.eeg.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eeg.common.Result;
import com.eeg.entity.ProcessTask;
import com.eeg.entity.ResultFile;
import com.eeg.entity.UploadFile;
import com.eeg.entity.User;
import com.eeg.mapper.ProcessLogMapper;
import com.eeg.mapper.ProcessTaskMapper;
import com.eeg.mapper.ResultFileMapper;
import com.eeg.mapper.UploadFileMapper;
import com.eeg.service.ProcessService;
import com.eeg.util.MatlabExecutor;
import com.eeg.vo.ProcessLogVO;
import com.eeg.vo.ProcessTaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProcessServiceImpl implements ProcessService {

    private final ProcessLogMapper processLogMapper;
    private final ProcessTaskMapper processTaskMapper;
    private final UploadFileMapper uploadFileMapper;
    private final ResultFileMapper resultFileMapper;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.result-dir:results}")
    private String resultDir;

    @Override
    public Result<ProcessTaskVO> submitTask(Long fileId, String dataType, String taskType) {
        User currentUser = UserServiceImpl.getCurrentUser();
        UploadFile file = uploadFileMapper.selectById(fileId);
        if (file == null) {
            return Result.error("文件不存在");
        }

        ProcessTask task = new ProcessTask();
        task.setUserId(currentUser.getId());
        task.setFileId(fileId);
        task.setDataType(dataType);
        task.setTaskType(taskType);
        task.setStatus("pending");
        task.setUploadTime(file.getCreatedTime());
        processTaskMapper.insert(task);

        return Result.success(convertToVO(task, file.getOriginalName()));
    }

    @Override
    public Result<Map<String, Object>> getPendingTasks(long page, long pageSize) {
        User currentUser = UserServiceImpl.getCurrentUser();
        IPage<ProcessTaskVO> taskPage = new Page<>(page, pageSize);
        processTaskMapper.selectTasksWithFileName(taskPage, currentUser.getId(), Arrays.asList("pending"));

        Map<String, Object> result = new HashMap<>();
        result.put("list", taskPage.getRecords());
        result.put("total", taskPage.getTotal());

        return Result.success(result);
    }

    @Override
    public Result<Map<String, Object>> getRunningTasks(long page, long pageSize) {
        User currentUser = UserServiceImpl.getCurrentUser();
        IPage<ProcessTaskVO> taskPage = new Page<>(page, pageSize);
        processTaskMapper.selectTasksWithFileName(taskPage, currentUser.getId(), Arrays.asList("running", "completed"));

        Map<String, Object> result = new HashMap<>();
        result.put("list", taskPage.getRecords());
        result.put("total", taskPage.getTotal());

        return Result.success(result);
    }

    @Override
    public Result<Map<String, Object>> getTaskHistory(long page, long pageSize, String status) {
        User currentUser = UserServiceImpl.getCurrentUser();
        IPage<ProcessTaskVO> taskPage = new Page<>(page, pageSize);

        java.util.List<String> statuses;
        if (status != null && !status.isEmpty()) {
            statuses = Arrays.asList(status);
        } else {
            statuses = Arrays.asList("completed", "failed", "cancelled");
        }

        processTaskMapper.selectTasksWithFileName(taskPage, currentUser.getId(), statuses);

        Map<String, Object> result = new HashMap<>();
        result.put("list", taskPage.getRecords());
        result.put("total", taskPage.getTotal());

        return Result.success(result);
    }

    @Override
    public Result<Map<String, Object>> getProcessLogs(long page, long pageSize) {
        User currentUser = UserServiceImpl.getCurrentUser();
        IPage<ProcessLogVO> logPage = new Page<>(page, pageSize);
        processLogMapper.selectLogs(logPage, currentUser.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("list", logPage.getRecords());
        result.put("total", logPage.getTotal());

        return Result.success(result);
    }

    @Override
    public Result<ProcessTaskVO> getTaskDetail(Long taskId) {
        ProcessTask task = processTaskMapper.selectById(taskId);
        if (task == null) {
            return Result.error("任务不存在");
        }
        UploadFile file = uploadFileMapper.selectById(task.getFileId());
        return Result.success(convertToVO(task, file != null ? file.getOriginalName() : null));
    }

    @Override
    public Result<String> startProcessing(Long taskId) {
        User currentUser = UserServiceImpl.getCurrentUser();
        ProcessTask task = processTaskMapper.selectById(taskId);
        if (task == null) {
            return Result.error("任务不存在");
        }

        // 获取上传文件信息
        UploadFile uploadFile = uploadFileMapper.selectById(task.getFileId());
        if (uploadFile == null) {
            return Result.error("文件不存在");
        }

        // 构建文件路径
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path inputFile = uploadPath.resolve(uploadFile.getType())
                .resolve(uploadFile.getStoredName()).normalize();

        if (!inputFile.toFile().exists()) {
            return Result.error("文件不存在: " + inputFile);
        }

        // 创建结果目录
        Path resultPath = Paths.get(resultDir).toAbsolutePath().normalize(); // 获取绝对路径并规范路径
        Path outputDir = resultPath.resolve(uploadFile.getType()); // 解析输出目录并规范路径
        outputDir.toFile().mkdirs(); // 创建输出目录    

        // 更新任务状态为运行中
        task.setStatus("running");
        task.setStartTime(LocalDateTime.now());
        processTaskMapper.updateById(task);

        // 根据数据类型调用对应的Matlab脚本
        String dataType = task.getDataType();
        MatlabExecutor.ProcessResult matlabResult;

        try {
            if ("eeg".equals(dataType)) {
                matlabResult = MatlabExecutor.executeEeg(inputFile.toString(), outputDir.toString());
            } else if ("ecg".equals(dataType)) {
                matlabResult = MatlabExecutor.executeEcg(inputFile.toString(), outputDir.toString());
            } else if ("behavior".equals(dataType)) {
                matlabResult = MatlabExecutor.executeBehavior(inputFile.toString(), outputDir.toString());
            } else {
                return Result.error("不支持的数据类型: " + dataType);
            }

            // 更新任务状态
            task.setEndTime(LocalDateTime.now());

            if (matlabResult.isSuccess()) {
                task.setStatus("completed");

                // 保存结果文件记录
                saveResultFile(task, uploadFile, outputDir.toString(), currentUser.getId());
            } else {
                task.setStatus("failed");
            }
            processTaskMapper.updateById(task);

            if (matlabResult.isSuccess()) {
                return Result.success("任务处理完成");
            } else {
                return Result.error("任务处理失败: " + matlabResult.getErrorMessage());
            }

        } catch (Exception e) {
            task.setStatus("failed");
            task.setEndTime(LocalDateTime.now());
            processTaskMapper.updateById(task);
            return Result.error("处理异常: " + e.getMessage());
        }
    }

    private void saveResultFile(ProcessTask task, UploadFile uploadFile, String outputDir, Long userId) {
        File dir = new File(outputDir);
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }

        String baseName = getBaseName(uploadFile.getOriginalName());
        for (File file : files) {
            if (file.getName().contains(baseName) && !file.getName().equals(uploadFile.getOriginalName())) {
                ResultFile resultFile = new ResultFile();
                resultFile.setUserId(userId);
                resultFile.setTaskId(task.getId());
                resultFile.setSourceFileId(uploadFile.getId());
                resultFile.setDataType(uploadFile.getType());
                resultFile.setOriginalName(file.getName());
                resultFile.setStoredName(file.getName());
                resultFile.setContentType(getContentType(file.getName()));
                resultFile.setSize(file.length());
                resultFile.setStatus("completed");
                resultFile.setUrl("/results/" + uploadFile.getType() + "/" + file.getName());
                resultFileMapper.insert(resultFile);
            }
        }
    }

    private String getBaseName(String fileName) {
        if (fileName == null) return "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    private String getContentType(String fileName) {
        if (fileName.endsWith(".csv")) {
            return "text/csv";
        } else if (fileName.endsWith(".png")) {
            return "image/png";
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        }
        return "application/octet-stream";
    }

    @Override
    public Result<String> cancelTask(Long taskId) {
        ProcessTask task = processTaskMapper.selectById(taskId);
        if (task == null) {
            return Result.error("任务不存在");
        }
        task.setStatus("cancelled");
        task.setEndTime(LocalDateTime.now());
        processTaskMapper.updateById(task);
        return Result.success("任务已取消");
    }

    @Override
    public Result<String> deleteTask(Long taskId) {
        int rows = processTaskMapper.deleteById(taskId);
        if (rows > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败，任务可能不存在");
    }

    private ProcessTaskVO convertToVO(ProcessTask task, String originalName) {
        ProcessTaskVO vo = new ProcessTaskVO();
        vo.setId(task.getId());
        vo.setFileName(originalName);
        vo.setDataType(task.getDataType());
        vo.setUploadTime(task.getUploadTime());
        vo.setStartTime(task.getStartTime());
        vo.setStatus(task.getStatus());
        return vo;
    }
}
