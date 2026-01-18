package com.ai.digital.common.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;

public class PageConverter {

    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    /**
     * 泛型分页转换
     *
     * @param sourcePage  源分页对象
     * @param targetClass 目标类型 class
     * @param dateFields  时间字段映射，可以传 (源Getter, 目标Setter) 的 lambda
     * @param <S>         源对象类型
     * @param <T>         目标对象类型
     * @return 转换后的分页对象
     */
    public static <S, T> IPage<T> convert(
            IPage<S> sourcePage,
            Class<T> targetClass,
            List<BiConsumer<S, T>> dateFields // 可以传多个时间字段处理 lambda
    ) {
        IPage<T> targetPage = new Page<>();
        targetPage.setCurrent(sourcePage.getCurrent());
        targetPage.setSize(sourcePage.getSize());
        targetPage.setTotal(sourcePage.getTotal());

        // 批量拷贝对象
        List<T> records = BeanUtil.copyToList(
                sourcePage.getRecords(),
                targetClass,
                CopyOptions.create().ignoreError()
        );
        // 处理时间字段
        if (dateFields != null && !dateFields.isEmpty()) {
            IntStream.range(0, records.size()).forEach(i -> {
                S src = sourcePage.getRecords().get(i);
                T dest = records.get(i);

                // 遍历所有时间字段 lambda
                dateFields.forEach(fn -> fn.accept(src, dest));
            });
        }

        targetPage.setRecords(records);
        return targetPage;
    }

    /**
     * 泛型分页转换，并自动把源对象的 LocalDateTime 字段转换为 String
     *
     * @param sourcePage  源分页对象
     * @param targetClass 目标类
     * @param <S>         源对象类型
     * @param <T>         目标对象类型
     * @return 转换后的分页对象
     */
    public static <S, T> IPage<T> convert(IPage<S> sourcePage, Class<T> targetClass) {
        Page<T> targetPage = new Page<>();
        targetPage.setCurrent(sourcePage.getCurrent());
        targetPage.setSize(sourcePage.getSize());
        targetPage.setTotal(sourcePage.getTotal());

        // 批量拷贝对象
        List<T> records = BeanUtil.copyToList(
                sourcePage.getRecords(),
                targetClass,
                CopyOptions.create().ignoreError()
        );

        // 自动处理 LocalDateTime -> String
        IntStream.range(0, records.size()).forEach(i -> {
            S src = sourcePage.getRecords().get(i);
            T dest = records.get(i);

            Field[] destFields = dest.getClass().getDeclaredFields();
            for (Field destField : destFields) {
                // 只处理 String 类型字段
                if (destField.getType() == String.class) {
                    String fieldName = destField.getName();
                    try {
                        Field srcField = src.getClass().getDeclaredField(fieldName);
                        if (srcField.getType() == LocalDateTime.class) {
                            srcField.setAccessible(true);
                            Object value = srcField.get(src);
                            if (value != null) {
                                destField.setAccessible(true);
                                destField.set(dest, ((LocalDateTime) value).format(DEFAULT_FORMATTER));
                            }
                        }
                    } catch (NoSuchFieldException | IllegalAccessException ignored) {
                        // 源对象没有对应字段就跳过
                    }
                }
            }
        });

        targetPage.setRecords(records);
        return targetPage;
    }

    /**
     * Page<S> 转 Page<T> 并格式化 LocalDateTime 字段
     *
     * @param sourcePage  源分页对象
     * @param targetClass 目标类
     * @param <S>         源对象类型
     * @param <T>         目标对象类型
     * @return 转换后的 Page<T>
     */
    public static <S, T> Page<T> convert(Page<S> sourcePage, Class<T> targetClass) {
        Page<T> targetPage = new Page<>();
        targetPage.setCurrent(sourcePage.getCurrent());
        targetPage.setSize(sourcePage.getSize());
        targetPage.setTotal(sourcePage.getTotal());

        // 批量拷贝对象
        List<T> records = BeanUtil.copyToList(
                sourcePage.getRecords(),
                targetClass,
                CopyOptions.create().ignoreError()
        );

        // 自动处理 LocalDateTime -> String 的字段
        IntStream.range(0, records.size()).forEach(i -> {
            S src = sourcePage.getRecords().get(i);
            T dest = records.get(i);

            // 遍历目标对象的字段，如果类型是 String 且源对象对应字段是 LocalDateTime，则格式化
            BeanUtil.beanToMap(src).forEach((key, value) -> {
                try {
                    if (value instanceof LocalDateTime) {
                        var field = dest.getClass().getDeclaredField(key);
                        if (field.getType() == String.class) {
                            field.setAccessible(true);
                            field.set(dest, ((LocalDateTime) value).format(DEFAULT_FORMATTER));
                        }
                    }
                } catch (NoSuchFieldException | IllegalAccessException ignored) {
                }
            });
        });

        targetPage.setRecords(records);
        return targetPage;
    }
}