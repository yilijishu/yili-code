package com.yilijishu.code.utils;

import java.io.File;
import java.lang.annotation.Annotation;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class TableClassScanner {

    /**
     * 扫描指定包下所有带 @Table 注解的类
     * @param basePackage 基础包名，如 com.demo.entity
     * @return 带@Table注解的Class集合
     * @throws Exception 异常
     */
    public static List<Class<?>> scanTableAnnotatedClasses(String basePackage) throws Exception {
        List<Class<?>> result = new ArrayList<>();
        // 把包路径转为文件路径
        String packagePath = basePackage.replace(".", "/");
        Enumeration<URL> urls = Thread.currentThread().getContextClassLoader().getResources(packagePath);

        while (urls.hasMoreElements()) {
            URL url = urls.nextElement();
            File file = new File(url.getFile());
            scanFile(file, basePackage, result);
        }
        return result;
    }

    /**
     * 递归扫描文件夹
     * @param file 文件
     * @param packageName 包名
     * @param result 返回列表
     * @throws ClassNotFoundException 找不到错误
     */
    private static void scanFile(File file, String packageName, List<Class<?>> result) throws ClassNotFoundException {
        if (!file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File subFile : files) {
                    scanFile(subFile, packageName + "." + subFile.getName(), result);
                }
            }
        } else if (file.getName().endsWith(".class")) {
            // 去掉 .class 后缀
            String className = packageName.substring(0, packageName.lastIndexOf("."));
            Class<?> clazz = Class.forName(className);
            // 判断是否包含 @Table 注解
            if (clazz.isAnnotationPresent((Class<? extends Annotation>)Class.forName("com.yilijishu.mybatis.ann.Table"))) {
                result.add(clazz);
            }
        }
    }

}