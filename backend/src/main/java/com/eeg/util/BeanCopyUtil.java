package com.eeg.util;

import org.springframework.beans.BeanUtils;

/**
 * 对象转换工具类
 */
public class BeanCopyUtil {
    
    /**
     * 对象属性复制
     * @param source 源对象
     * @param targetClass 目标类
     * @return 转换后的对象
     */
    public static <T> T copyProperties(Object source, Class<T> targetClass) {
        try {
            T target = targetClass.newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("对象转换失败：" + e.getMessage());
        }
    }
}
