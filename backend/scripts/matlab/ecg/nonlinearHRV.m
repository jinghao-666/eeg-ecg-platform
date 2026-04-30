function output = nonlinearHRV(ibi,m,r)
    ibi(:,2)=ibi(:,2).*1000; 
    output.sampen=sampen(ibi(:,2),m,r,0,0);
    sd=diff(ibi(:,2)); %successive differences
    rr=ibi(:,2);
    SD1=sqrt( 0.5*std(sd)^2 );
    SD2=sqrt( 2*(std(rr)^2) - (0.5*std(sd)^2) );
    
    %format decimal places
    output.SD1=round(SD1*10)/10; %ms
    output.SD2=round(SD2*10)/10; %ms
    output.SDratio=output.SD2/output.SD1;
    % 调用DFA函数
    [alpha1, alpha2] = yourAnalysisFunction(ibi(:,2));
    output.Alpha1=alpha1;
    output.Alpha2=alpha2;
    %计算近似熵和样本熵
    output.samp=SampEn(ibi(:,2));
    output.Apen=approximateEntropy(ibi(:,2));
end
function [e,se,A,B]=sampen(y,m,r,sflag,vflag)
%function e=sampen(y,M,r);
%
%Input Parameters
%
%   y:  input signal vector
%   m:  maximum template length (default m=5)
%   r:  matching threshold in standard deviations (default r=.2)
%
%Output Parameters
%
%   e sample entropy estimates for m=0,1,...,M-1
%
%Full usage:
%
%   [e,se,A,B]=sampen(y,m,r,sflag,cflag,vflag)
%
%Input Parameters
%
%   sflag    flag to standardize signal(default yes/sflag=1) 
%   vflag    flag to calculate standard errors (default no/vflag=0) 
%
%Output Parameters
%
%   se standard error estimates for m=0,1,...,M-1
%   A number of matches for m=1,...,M
%   B number of matches for m=0,...,M-1
%   (excluding last point in Matlab version)
%
% Ref: http://www.physionet.org/physiotools/sampen/matlab/1.1/

    if ~exist('m','var')||isempty(m),m=5;end
    if ~exist('r','var')||isempty(r),r=.2;end
    if ~exist('sflag','var')||isempty(sflag),sflag=1;end
    if ~exist('vflag','var')||isempty(vflag),vflag=0;end

    y=y(:);
    n=length(y);
    %normalize ?
    if sflag>0
       y=y-mean(y);
       s=sqrt(mean(y.^2));   
       y=y/s;
    end
    if vflag>0
        se=sampense(y,m,r);
    else
        se=[];
    end        
    
    r=r*std(y);
    [e,A,B]=sampenc(y,m,r);
    
    %format decimal places
    e=round(e.*1000)./1000;
    
    return    
end

function [e,A,B]=sampenc(y,M,r)
%function [e,A,B]=sampenc(y,M,r);
%
%Input
%
%   y input data
%   M maximum template length
%   r matching tolerance
%
%Output
%
%   e sample entropy estimates for m=0,1,...,M-1
%   A number of matches for m=1,...,M
%   B number of matches for m=0,...,M-1 excluding last point
%
% http://www.physionet.org/physiotools/sampen/matlab/1.1/
    n=length(y);
    lastrun=zeros(1,n);
    run=zeros(1,n);
    A=zeros(M,1);
    B=zeros(M,1);
    p=zeros(M,1);
    e=zeros(M,1);
    for i=1:(n-1)
       nj=n-i;
       y1=y(i);
       for jj=1:nj
          j=jj+i;      
          if abs(y(j)-y1)<r
             run(jj)=lastrun(jj)+1;
             M1=min(M,run(jj));
             for m=1:M1           
                A(m)=A(m)+1;
                if j<n
                   B(m)=B(m)+1;
                end            
             end
          else
             run(jj)=0;
          end      
       end
       for j=1:nj
          lastrun(j)=run(j);
       end
    end
    N=n*(n-1)/2;
    B=[N;B(1:(M-1))];
    p=A./B;
    e=-log(p);
end
%去趋势波动分析
function [Alpha1,Alpha2]=yourAnalysisFunction(RR_intervals)
    % 假设 RR_intervals 是你的 RR 间隔数据

    % 定义 DFA 分析的窗口大小
    pts = [4, 6, 8, 10, 12, 14, 16];

    % 调用 DFA 函数进行 DFA 分析
    [A, F] = DFA_fun(RR_intervals, pts, 1);

    % 新增的代码：计算 Alpha-1 和 Alpha-2
    % 将 pts 分为短时间尺度和长时间尺度
    short_scales = pts <= 8;
    long_scales = pts > 8;

    % 计算 Alpha-1
    A_short = polyfit(log(pts(short_scales)), log(F(short_scales)), 1);
    alpha1 = A_short(1);

    % 计算 Alpha-2
    A_long = polyfit(log(pts(long_scales)), log(F(long_scales)), 1);
    alpha2 = A_long(1);
    Alpha1=alpha1;
    Alpha2=alpha2;
    % 输出结果，或者进行进一步的处理
    %disp(['Alpha-1: ', num2str(alpha1)]);
    %disp(['Alpha-2: ', num2str(alpha2)]);

    % 这里可以添加其他代码，例如进一步分析或将结果保存到文件中
end
function[A,F] = DFA_fun(data,pts,order)
% -----------------------------------------------------
% DESCRIPTION:
% Function for the DFA analysis.
% INPUTS: 
% data: a one-dimensional data vector.
% pts: sizes of the windows/bins at which to evaluate the fluctuation
% order: (optional) order of the polynomial for the local trend correction.
% if not specified, order == 1;
% OUTPUTS: 
% A: a 2x1 vector. A(1) is the scaling coefficient "alpha",
% A(2) the intercept of the log-log regression, useful for plotting (see examples).
% F: A vector of size Nx1 containing the fluctuations corresponding to the
% windows specified in entries in pts.
% -----------------------------------------------------
% Checking the inputs
if nargin == 2
   order = 1; 
end
sz = size(data);
if sz(1)< sz(2)
    data = data';
end
exit = 0;
if min(pts) == order+1
        disp(['WARNING: The smallest window size is ' num2str(min(pts)) '. DFA order is ' num2str(order) '.'])
        disp('This severly affects the estimate of the scaling coefficient')
        disp('(If order == [] (so 1), the corresponding fluctuation is zero.)')
elseif min(pts) < (order+1)
        disp(['ERROR: The smallest window size is ' num2str(min(pts)) '. DFA order is ' num2str(order) ':'])
        disp(['Aborting. The smallest window size should be of ' num2str(order+1) ' points at least.'])
        exit = 1;
end
if exit == 1
    return
end
% DFA
npts = numel(pts);
F = zeros(npts,1);
N = length(data);
for h = 1:npts
    
    w = pts(h);
    
    n = floor(N/w);
    Nfloor = n*pts(h);
    D = data(1:Nfloor);
    
    y = cumsum(D-mean(D));
    
    bin = 0:w:(Nfloor-1);
    vec = 1:w;
    
    coeff = arrayfun(@(j) polyfit(vec',y(bin(j) + vec),order),1:n,'uni',0);
    y_hat = cell2mat(cellfun(@(y) polyval(y,vec),coeff,'uni',0));
    F(h)  = mean((y - y_hat').^2)^0.5;
    
end
A = polyfit(log(pts),log(F)',1);
end

%样本熵
function SampEnVal = SampEn(data)
% SampEn  计算时间序列data的样本熵
% 输入：data是数据一维列向量
%      m重构维数，一般选择1或2，优先选择2，一般不取m>2
%      r 阈值大小，一般选择r=0.1~0.25*Std(data)
% 输出：SampEnVal样本熵值大小


r=std(data);
N = length(data);
Nkx1 = 0;
Nkx2 = 0;
m=2;
for k = N - m:-1:1
    x1(k, :) = data(k:k + m - 1);
    x2(k, :) = data(k:k + m);
end

for k = N - m:-1:1
    x1temprow = x1(k, :);
    x1temp    = ones(N - m, 1)*x1temprow;   
    dx1(k, :) = max(abs(x1temp - x1), [], 2)';   
    Nkx1 = Nkx1 + (sum(dx1(k, :) < r) - 1)/(N - m - 1);    
    x2temprow = x2(k, :);
    x2temp    = ones(N - m, 1)*x2temprow;
    dx2(k, :) = max(abs(x2temp - x2), [], 2)';
    Nkx2      = Nkx2 + (sum(dx2(k, :) < r) - 1)/(N - m - 1);
end
Bmx1 = Nkx1/(N - m);
Bmx2 = Nkx2/(N - m);
SampEnVal = -log(Bmx2/Bmx1);
end
%近似熵
function ApEn = approximateEntropy(data)
    U=data;
    m=2;
    r=0.2*std(data);
    N = length(U);
    function [phi] = phiFunc(m)
        C = zeros(N - m + 1, 1);
        for i = 1:(N - m + 1)
            for j = 1:(N - m + 1)
                if max(abs(U(i:i + m - 1) - U(j:j + m - 1))) <= r
                    C(i) = C(i) + 1;
                end
            end
        end
        C = C / (N - m + 1);
        phi = sum(log(C)) / (N - m + 1);
    end
    ApEn = phiFunc(m) - phiFunc(m + 1);
end