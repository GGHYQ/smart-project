package com.enterprise.scaffold.utils;

import java.util.Arrays;
import java.util.List;

/**
 * 集合工具类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
public class CollectionUtils {

    /**
     * 将数组转换为List
     * @param array 数组
     * @return List
     */
    public static <T> List<T> arrayToList(T[] array) {
        return Arrays.asList(array);
    }
}