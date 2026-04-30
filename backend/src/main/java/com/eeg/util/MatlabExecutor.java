package com.eeg.util;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
public class MatlabExecutor {

    private static final String MATLAB_SCRIPTS_PATH = "scripts/matlab/";
    private static final String MATLAB_EXE = "matlab";

    public static ProcessResult execute(String dataType, String inputFile, String outputDir) {
        String scriptName;
        switch (dataType) {
            case "eeg":
                scriptName = "process_eeg";
                break;
            case "ecg":
                scriptName = "process_ecg";
                break;
            case "behavior":
                scriptName = "process_behavior";
                break;
            default:
                throw new IllegalArgumentException("不支持的数据类型: " + dataType);
        }
        String scriptPath = MATLAB_SCRIPTS_PATH + dataType + "/" + scriptName + ".m"; // 拼接脚本路径
        return executeScript(scriptPath, dataType, inputFile, outputDir);
    }

    public static ProcessResult executeEeg(String inputFile, String outputDir) {
        return execute("eeg", inputFile, outputDir);
    }

    public static ProcessResult executeEcg(String inputFile, String outputDir) {
        return execute("ecg", inputFile, outputDir);
    }

    public static ProcessResult executeBehavior(String inputFile, String outputDir) {
        return execute("behavior", inputFile, outputDir);
    }

    private static ProcessResult executeScript(String scriptPath, String dataType, String inputFile, String outputDir) {
        ProcessResult result = new ProcessResult();
        long startTime = System.currentTimeMillis();

        try {
            String scriptName = scriptPath.replace(".m", "").replace(MATLAB_SCRIPTS_PATH + dataType + "/", ""); // 提取脚本名
            String command = String.format(
                "cd('%s'); %s('%s', '%s'); exit;",
                (getProjectRoot().getAbsolutePath() + File.separator + MATLAB_SCRIPTS_PATH + dataType).replace("\\", "/"),
                scriptName,
                inputFile.replace("\\", "/"),
                outputDir.replace("\\", "/")
            );

            String[] cmdArray = { MATLAB_EXE, "-batch", command };

            log.info("执行Matlab脚本: {} -> {}", dataType, scriptPath);

            ProcessBuilder builder = new ProcessBuilder(cmdArray);
            builder.directory(getProjectRoot());
            builder.redirectErrorStream(true);

            Process process = builder.start();

            // 读取输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    log.debug("Matlab: {}", line);
                }
            }

            // 等待进程完成
            int exitCode = process.waitFor();
            long duration = System.currentTimeMillis() - startTime;

            result.setExitCode(exitCode);
            result.setOutput(output.toString());
            result.setDuration(duration);

            if (exitCode == 0) {
                result.setSuccess(true);
                log.info("Matlab脚本执行成功，耗时: {}ms", duration);
            } else {
                result.setSuccess(false);
                log.error("Matlab脚本执行失败，退出码: {}", exitCode);
            }

        } catch (IOException e) {
            result.setSuccess(false);
            result.setErrorMessage("IO异常: " + e.getMessage());
            log.error("执行Matlab脚本失败", e);
        } catch (InterruptedException e) {
            result.setSuccess(false);
            result.setErrorMessage("脚本执行被中断: " + e.getMessage());
            log.error("Matlab脚本执行被中断", e);
            Thread.currentThread().interrupt();
        }

        return result;
    }

    private static File getProjectRoot() {
        String userDir = System.getProperty("user.dir");
        return new File(userDir);
    }

    private static String getScriptDirectory() {
        return getProjectRoot().getAbsolutePath() + File.separator + MATLAB_SCRIPTS_PATH;
    }

    // 定义Matlab脚本执行结果类
    public static class ProcessResult {
        private boolean success;
        private int exitCode;
        private String output;
        private String errorMessage;
        private long duration;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public int getExitCode() { return exitCode; }
        public void setExitCode(int exitCode) { this.exitCode = exitCode; }
        public String getOutput() { return output; }
        public void setOutput(String output) { this.output = output; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public long getDuration() { return duration; }
        public void setDuration(long duration) { this.duration = duration; }

        @Override
        public String toString() {
            return "ProcessResult{" +
                    "success=" + success +
                    ", exitCode=" + exitCode +
                    ", duration=" + duration + "ms" +
                    ", output='" + output + "'" +
                    ", errorMessage='" + errorMessage + "'" +
                    '}';
        }
    }
}
