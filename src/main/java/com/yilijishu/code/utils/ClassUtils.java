package com.yilijishu.code.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class ClassUtils {

    /**
     * 收集当前类 + 所有父类的所有属性字段
     * @param clazz cls
     * @return list
     */
    public static List<Field> getAllFieldsIncludeSuper(Class<?> clazz) {
        List<Field> fieldList = new ArrayList<>();
        Class<?> current = clazz;
        // 向上遍历所有父类
        while (current != Object.class) {
            Field[] fields = current.getDeclaredFields();
            for (Field field : fields) {
                int mod = field.getModifiers();
                // 过滤静态、常量字段
                if (Modifier.isStatic(mod) || Modifier.isFinal(mod)) {
                    continue;
                }
                fieldList.add(field);
            }
            current = current.getSuperclass();
        }
        return fieldList;
    }
}
