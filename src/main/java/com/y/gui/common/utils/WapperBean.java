package com.y.gui.common.utils;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WapperBean {
    private static final Logger logger = LoggerFactory.getLogger(WapperBean.class);

    /**
     * 对象实体转换
     *
     * @param source 源
     * @param target 目标
     * @param <T> 源类型
     * @param <V> 目标类型
     * @return 结果
     */
    public static <T, V> V wrapperBean(T source, Class<V> target) {
        try {
            return JSON.parseObject(JSON.toJSONString(source), target);
        } catch (Exception e) {
            logger.error("实体转换失败", e);
        }
        return null;
    }
}
