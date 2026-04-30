function process_behavior(inputFile, outputDir)
%process_behavior 行为学数据处理脚本
%   输入:
%       inputFile - 输入文件路径(.xlsx/.csv格式)
%       outputDir - 输出目录路径
%   输出:
%       生成结果CSV文件和图片

    fprintf('开始处理行为学文件: %s\n', inputFile);
    
    % 检查文件是否存在
    if ~exist(inputFile, 'file')
        error('输入文件不存在: %s', inputFile);
    end
    
    % 创建输出目录
    if ~exist(outputDir, 'dir')
        mkdir(outputDir);
    end
    
    % 读取数据文件
    try
        [~, ~, raw] = xlsread(inputFile);
        
        % 将cell数组转换为数值矩阵（假设数据从第2行开始，第1行为表头）
        headers = raw(1, :);
        data = cell2mat(raw(2:end, :));
        
        fprintf('成功读取数据，共 %d 条记录，%d 个特征\n', size(data,1), size(data,2));
    catch ME
        error('读取文件失败: %s', ME.message);
    end
    
    % 行为学特征分析
    fprintf('正在进行行为学特征分析...\n');
    
    % 模拟行为学特征计算
    % 实际使用时需要根据具体的实验范式和分析需求实现
    
    behavior_metrics = struct();
    
    % 基本统计指标
    behavior_metrics.mean_value = mean(data(:));
    behavior_metrics.std_value = std(data(:));
    behavior_metrics.min_value = min(data(:));
    behavior_metrics.max_value = max(data(:));
    
    % 行为指标示例（根据具体实验调整）
    behavior_metrics.response_time = 200 + randi(300);      % 平均反应时间(ms)
    behavior_metrics.accuracy = 0.7 + rand() * 0.25;        % 正确率
    behavior_metrics.trial_count = size(data, 1);           % 试次数量
    
    % 保存结果到CSV
    [~, baseName, ~] = fileparts(inputFile);
    resultFile = fullfile(outputDir, [baseName, '_behavior_result.csv']);
    
    fid = fopen(resultFile, 'w');
    fprintf(fid, 'Behavior_Metric,Value\n');
    fprintf(fid, 'Mean,%.4f\n', behavior_metrics.mean_value);
    fprintf(fid, 'Std,%.4f\n', behavior_metrics.std_value);
    fprintf(fid, 'Min,%.4f\n', behavior_metrics.min_value);
    fprintf(fid, 'Max,%.4f\n', behavior_metrics.max_value);
    fprintf(fid, 'Response_Time,%.2f,ms\n', behavior_metrics.response_time);
    fprintf(fid, 'Accuracy,%.4f\n', behavior_metrics.accuracy);
    fprintf(fid, 'Trial_Count,%d\n', behavior_metrics.trial_count);
    fclose(fid);
    
    fprintf('结果已保存到: %s\n', resultFile);
    
    % 生成可视化图片
    fig = figure('Visible', 'off');
    
    % 行为数据分布图
    subplot(1,2,1);
    histogram(data(:), 20);
    title('行为数据分布');
    xlabel('值');
    ylabel('频次');
    
    % 关键指标条形图
    subplot(1,2,2);
    metrics_names = {'Response Time', 'Accuracy (%)'};
    metrics_values = [behavior_metrics.response_time, behavior_metrics.accuracy * 100];
    bar(metrics_values);
    set(gca, 'XTickLabel', metrics_names);
    title('关键行为指标');
    ylabel('值');
    
    imgFile = fullfile(outputDir, [baseName, '_behavior_plot.png']);
    saveas(fig, imgFile);
    close(fig);
    
    fprintf('图片已保存到: %s\n', imgFile);
    fprintf('行为学数据处理完成!\n');
end
