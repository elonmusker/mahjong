package com.ddm.common.server.common.data;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.ref.RefBase;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public class RefAssert {

    /**
     * 校验配表长度是否一致
     * 
     * @param lista
     *            第一个列表
     * @param listb
     *            第二个列表
     * @param lists
     *            剩余列表
     * @return
     */
    public static boolean listSize(List<?> lista, List<?> listb, List<?>... lists) {
        if (lista == null) {
            CommLogD.error("[RefAssert.listSize] list(1) 为空");
            return false;
        }
        if (listb == null) {
            CommLogD.error("[RefAssert.listSize] list(2) 为空");
            return false;
        }
        if (lista.size() != listb.size()) {
            CommLogD.error("[RefAssert.listSize] list(1) 长度:{}, list(2)长度:{}", lista.size(), listb.size());
            return false;
        }

        int size = lista.size();
        for (int i = 0; i < lists.length; ++i) {
            List<?> list = lists[i];
            if (list == null) {
                CommLogD.error("[RefAssert.listSize] list({}) 为空", i + 3);
                return false;
            }
            if (list.size() != size) {
                CommLogD.error("[RefAssert.listSize] list({}) 长度:{}, 其他list长度:{}", i + 3, list.size(), size);
                return false;
            }
        }
        return true;
    }

    /**
     * 校验配表字段的值是否在指定可选值范围内
     * 
     * @param value
     *            要校验的值，可以是列表
     * @param options
     *            范围值
     * @return
     */
    public static boolean inList(Object value, Object option1, Object... options) {
        if (value.getClass().isArray() || List.class.isAssignableFrom(value.getClass())) {
            for (Object v : (Iterable<?>) value) {
                if (!v.equals(option1) && !contained(options, v)) {
                    return false;
                }
            }
        } else {
            return value.equals(option1) || contained(options, value);
        }
        return false;
    }

    /**
     * 校验配表字段的值是否在指定配表的指定字段的值
     * 
     * @param value
     *            要校验的值，可以是列表
     * @param clazz
     *            目标配表
     * @param fieldName
     *            目标配表字段
     * @param option
     *            可选值，若为可选值则跳过校验
     * @return
     */
    public static boolean inRef(Object value, Class<? extends RefBase> clazz, String fieldName, Object... option) {
        Field field = null;
        try {
            field = clazz.getField(fieldName);
        } catch (Exception e) {
            CommLogD.error("校验配表数值失败：[{}]表没有字段[{}]", clazz.getSimpleName(), fieldName);
            return false;
        }
        RefField refField = field.getAnnotation(RefField.class);
        boolean iskey = refField != null && refField.iskey();
        if (value.getClass().isArray() || List.class.isAssignableFrom(value.getClass())) {
            List<Object> list = iskey ? new ArrayList<>() : getRefValues(clazz, field);
            for (Object v : (Iterable<?>) value) {
                if (contained(option, v)) {
                    continue;
                }
                if (iskey && AbstractRefDataMgr.get(clazz, v) == null) {
                    CommLogD.error("校验配表数值失败, 配表数值[{}]不存在于[{}]表的[{}]字段中", v, clazz.getSimpleName(), fieldName);
                    return false;
                } else if (!iskey && !list.contains(v)) {
                    CommLogD.error("校验配表数值失败, 配表数值[{}]不存在于[{}]表的[{}]字段中", v, clazz.getSimpleName(), fieldName);
                    return false;
                }
            }
        } else {
            if (contained(option, value)) {
                return true;
            }
            if (iskey && AbstractRefDataMgr.get(clazz, value) == null) {
                CommLogD.error("校验配表数值失败, 配表数值[{}]不存在于[{}]表的[{}]字段中", value, clazz.getSimpleName(), fieldName);
                return false;
            } else if (!iskey && !getRefValues(clazz, field).contains(value)) {
                CommLogD.error("校验配表数值失败, 配表数值[{}]不存在于[{}]表的[{}]字段中", value, clazz.getSimpleName(), fieldName);
                return false;
            }
        }
        return true;
    }

    public static boolean inRef(Object value, Class<? extends RefBase> clazz, Object... option) {
        return inRef(value, clazz, "id", option);
    }

    private static List<Object> getRefValues(Class<? extends RefBase> clazz, Field field) {
        RefContainer<?> container = AbstractRefDataMgr.getAll(clazz);
        List<Object> list = new ArrayList<>();
        for (Object ref : container.values()) {
            try {
                list.add(field.get(ref));
            } catch (Exception e) {
                CommLogD.error("校验配表数值失败：[{}]表没有字段[{}]", clazz.getSimpleName(), field.getName());
            }
        }
        return list;
    }

    private static boolean contained(Object[] array, Object v) {
        for (Object a : array) {
            if (v.equals(a)) {
                return true;
            }
        }
        return false;
    }

}
