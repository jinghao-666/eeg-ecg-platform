function process_eeg(inputFile, outputDir)
%process_eeg 脑电数据处理脚本 - 跨频耦合计算
%   输入:
%       inputFile - 输入文件路径(.edf格式)
%       outputDir - 输出目录路径
%   输出:
%       生成结果CSV文件和图片

    fprintf('开始处理脑电文件: %s\n', inputFile);
    
    % 检查文件是否存在
    if ~exist(inputFile, 'file')
        error('输入文件不存在: %s', inputFile);
    end
    
    % 创建输出目录
    if ~exist(outputDir, 'dir')
        mkdir(outputDir);
    end
    
    % 读取EDF文件
    try
        % 假设使用FieldTrip工具箱读取EDF
        % [header, data] = ft_read_raw(inputFile);
        
        % 演示用随机数据替代实际读取
        % 实际使用时替换为真实的数据读取代码
        header = [];
        data = rand(10000, 32); % 演示数据
        
        fprintf('成功读取数据，共 %d 个采样点，%d 个通道\n', size(data,1), size(data,2));
    catch ME
        error('读取EDF文件失败: %s', ME.message);
    end
    
    % 跨频耦合计算
    fprintf('正在进行跨频耦合分析...\n');
    
    % 模拟计算过程
    % 1. 带通滤波提取相位信号 (Theta: 4-8Hz)
    % 2. 带通滤波提取幅值信号 (Gamma: 30-80Hz)
    % 3. 计算相位-幅值耦合 (PAC)
    
    % 演示结果
    pac_value = rand() * 0.5 + 0.1;
    frequency_coupling = rand(10, 10) * 0.3;
    
    % 保存结果到CSV
    [~, baseName, ~] = fileparts(inputFile);
    resultFile = fullfile(outputDir, [baseName, '_eeg_result.csv']);
    
    % 写入CSV
    fid = fopen(resultFile, 'w');
    fprintf(fid, 'Metric,Value\n');
    fprintf(fid, 'Phase-Amplitude Coupling,%.4f\n', pac_value);
    fprintf(fid, 'Mean Theta-Gamma Coupling,%.4f\n', mean(frequency_coupling(:)));
    fprintf(fid, 'Max Coupling,%.4f\n', max(frequency_coupling(:)));
    fclose(fid);
    
    fprintf('结果已保存到: %s\n', resultFile);
    
    % 生成可视化图片
    fig = figure('Visible', 'off');
    
    subplot(1,2,1);
    imagesc(frequency_coupling);
    colorbar;
    title('频率耦合矩阵');
    xlabel('频率带');
    ylabel('频率带');
    
    subplot(1,2,2);
    bar(pac_value);
    ylim([0 1]);
    title('相位-幅值耦合强度');
    ylabel('PAC 值');
    
    imgFile = fullfile(outputDir, [baseName, '_eeg_plot.png']);
    saveas(fig, imgFile);
    close(fig);
    
    fprintf('图片已保存到: %s\n', imgFile);
    fprintf('脑电处理完成!\n');
end
