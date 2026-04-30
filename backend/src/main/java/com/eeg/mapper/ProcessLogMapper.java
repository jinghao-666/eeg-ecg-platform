package com.eeg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.eeg.entity.ProcessLog;
import com.eeg.vo.ProcessLogVO;
import org.apache.ibatis.annotations.Param;

public interface ProcessLogMapper extends BaseMapper<ProcessLog> {

    IPage<ProcessLogVO> selectLogs(IPage<ProcessLogVO> page, @Param("userId") Long userId);
}

