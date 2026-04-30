function process_ecg(inputFile, outputDir)
%process_ecg 心电数据处理脚本 - HRV分析
%   输入:
%       inputFile - 输入文件路径(.xlsx格式，存储RR间期，单位秒)
%       outputDir - 输出目录路径
%   输出:
%       生成结果xlsx文件

    fprintf('开始处理心电文件: %s\n', inputFile);
    
    % 检查文件是否存在
    if ~exist(inputFile, 'file')
        error('输入文件不存在: %s', inputFile);
    end
    
    % 创建输出目录
    if ~exist(outputDir, 'dir')
        mkdir(outputDir);
    end
    
    % 读取XLSX文件（RR间期数据）
    try
        RR = readmatrix(inputFile);
        RRI = diff(RR);
        fprintf('成功读取数据，共 %d 个RR间期\n', length(RRI));
    catch ME
        error('读取XLSX文件失败: %s', ME.message);
    end
    
    % HRV分析参数（可根据需求修改）
    segment = 300;     % 分段时长（秒）
    overlap = 0.5;     % 重叠比例
    
    fprintf('正在进行HRV分段分析...\n');
    
    % ===================== 核心HRV计算 =====================
    t = cumsum(RRI);
    dt = 0.25;
    tq = 0:dt:t(end);
    rriq = spline(t, RRI, tq);
    hr = 60 ./ rriq;
    total_time = t(end);
    RRI1 = RRI .* 1000; % 转为毫秒
    L = segment;
    M = ceil((abs(t(end)-L))/(L*(1-overlap)));
    step = L*(1-overlap);
    
    % 预分配所有HRV指标数组
    SDNN = zeros(1,M);
    PNN50 = zeros(1,M);
    RMSSD = zeros(1,M);
    NN50= zeros(1,M);
    hrvti=zeros(1,M);
    tinn=zeros(1,M);
    aVLF=zeros(1,M);
    aLF=zeros(1,M);
    aHF=zeros(1,M);
    aTotal=zeros(1,M);
    LFHF=zeros(1,M);
    pVLF=zeros(1,M);
    pLF=zeros(1,M);
    pHF=zeros(1,M);
    nLF=zeros(1,M);
    nHF=zeros(1,M);
    peakVLF=zeros(1,M);
    peakLF=zeros(1,M);
    peakHF=zeros(1,M);
    SD1=zeros(1,M);
    SD2=zeros(1,M);
    SDratio=zeros(1,M);
    sampen=zeros(1,M);
    Alpha1=zeros(1,M);
    Alpha2=zeros(1,M);
    Apen=zeros(1,M);
    new_RRI = zeros(1,M);
    
    % 分段循环计算
    for i = 1:M
        % 定位窗口起止
        start_index = find(t >= (i-1)*step, 1);
        end_index = find(t < (i-1)*step+L, 1, 'last');
        
        if isempty(start_index) || isempty(end_index) || start_index >= end_index
            continue;
        end
        
        rri_window = RRI1(start_index:end_index);
        rri_window2 = RRI(start_index:end_index);
        time_window = t(start_index:end_index);
        
        % 时阈指标
        median_RRI = median(rri_window2);
        new_RRI(i) = median_RRI;
        SDNN(i) = std(rri_window);
        rri_diff = diff(rri_window);
        rri_over50 = sum(abs(rri_diff) > 50);
        NN50(i) = rri_over50;
        PNN50(i) = rri_over50 / sum(~isnan(rri_window)) * 100;
        differences = abs(diff(rri_window));
        RMSSD(i) = sqrt(sum(differences.^2)/length(differences));
        
        % HRVTI & TINN
        dt_win = max(rri_window)-min(rri_window);
        binWidth = 1/128*1000;
        nBins = round(dt_win/binWidth);
        [n,~] = hist(rri_window, nBins);
        hrvti(i) = length(rri_window)/max(n);
        
        [vals, bins] = hist(rri_window, 0:(1/128*1000):max(rri_window)+1000*1/128*100);
        [~,pos] = max(vals);
        R = zeros(3, pos*(length(bins)-pos));
        counter = 1;
        for M1 = 1:pos
            for N = pos+1:length(bins)
                f = zeros(1,length(bins));
                f(M1:pos) = linspace(0,vals(pos),pos-M1+1);
                f(pos:N) = linspace(vals(pos),0,N-pos+1);
                R(:,counter) = [trapz((vals-f).^2); M1; N];
                counter = counter + 1;
            end
        end
        [~, pos_min] = min(R(1,:));
        tinn(i) = bins(R(3,pos_min)) - bins(R(2,pos_min));
        
        % 获取当前窗口的长度
        window_length = length(time_window);
        % 赋值 idata 的相应部分
        idata(1:window_length, 1) = time_window';
        idata(1:window_length, 2) = rri_window2';
        idata(window_length+1:end, :) = [];
        
        % 频域指标
        try
            FDoutput.welch = freqDomainHRV(idata, [0,0.04], [0.04,0.15],[0.15,0.4], 30, 15, 256, 4, 'welch');
            aVLF(i)=FDoutput.welch.hrv.aVLF;
            aLF(i)=FDoutput.welch.hrv.aLF;
            aHF(i)=FDoutput.welch.hrv.aHF;
            aTotal(i)=FDoutput.welch.hrv.aTotal;
            LFHF(i)=FDoutput.welch.hrv.LFHF*100;
            pVLF(i)=FDoutput.welch.hrv.pVLF;
            pLF(i)=FDoutput.welch.hrv.pLF;
            pHF(i)=FDoutput.welch.hrv.pHF;
            nLF(i)=FDoutput.welch.hrv.nLF;
            nHF(i)=FDoutput.welch.hrv.nHF;
            peakVLF(i)=FDoutput.welch.hrv.peakVLF;
            peakLF(i)=FDoutput.welch.hrv.peakLF;
            peakHF(i)=FDoutput.welch.hrv.peakHF;
        catch
            continue;
        end
        
        % 非线性指标
        try
            output=nonlinearHRV(idata,5,0.2);
            SD1(i)=output.SD1;
            SD2(i)=output.SD2;
            SDratio(i)=output.SDratio*100;
            sampen(i)=output.sampen(1,1);
            Alpha1(i)=output.Alpha1;
            Alpha2(i)=output.Alpha2;
            Apen(i)=output.Apen;
        catch
            continue;
        end
    end
    
    HR = 60 ./ new_RRI;
    
    % ===================== 保存结果为 XLSX =====================
    [~, baseName, ~] = fileparts(inputFile);
    resultFile = fullfile(outputDir, [baseName, '_HRV_result.xlsx']);
    
    % 构造表格
    T = table(...
        (1:M)', new_RRI', HR', SDNN', PNN50', RMSSD', NN50', tinn', hrvti',...
        aVLF', aLF', aHF', aTotal', LFHF', pVLF', pLF', pHF', nLF', nHF',...
        peakVLF', peakLF', peakHF', SD1', SD2', SDratio', sampen', Alpha1', Alpha2', Apen',...
        'VariableNames',{...
        'Segment','MeanRR','HR','SDNN','PNN50','RMSSD','NN50','TINN','HRVTI',...
        'aVLF','aLF','aHF','aTotal','LFHF','pVLF','pLF','pHF','nLF','nHF',...
        'peakVLF','peakLF','peakHF','SD1','SD2','SDratio','SampEn','Alpha1','Alpha2','Apen'});
    
    % 写入xlsx
    writetable(T, resultFile);
    
    fprintf('HRV分析完成，结果已保存到: %s\n', resultFile);
    fprintf('心电处理完成!\n');
end