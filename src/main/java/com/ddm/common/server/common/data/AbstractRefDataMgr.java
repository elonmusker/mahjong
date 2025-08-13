package com.ddm.common.server.common.data;

import BaseCommon.CommClass;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.ref.RefBase;
import com.ddm.common.server.common.data.ref.RefFactor;
import com.ddm.common.server.common.data.ref.RefGeneral;
import com.ddm.common.server.common.data.ref.matcher.NumberRange;
import com.ddm.common.server.common.utils.CommFile;
import com.ddm.common.server.common.utils.CommTime;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.*;
import java.net.URL;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 *
 * @date 2016年1月12日
 */
public abstract class AbstractRefDataMgr {

    private static AbstractRefDataMgr instance = null;

    protected AbstractRefDataMgr() {
        instance = this;
    }

    public static AbstractRefDataMgr getInstance() {
        return instance;
    }

    protected Map<Class<? extends RefBase>, RefContainer<?>> refs = new ConcurrentHashMap<>();
    private List<String> dulError = new ArrayList<>();
    private boolean assertPassed = false;

    @SuppressWarnings("unchecked")
    public static <T extends RefBase> T get(Class<T> clazz, Object key) {
        T ret = null;
        if (instance.refs.containsKey(clazz)) {
            ret = (T) instance.refs.get(clazz).get(key);
        }
        if (ret == null)
            CommLogD.warn("BaseRefDataMgr get clazz:{}, key:{} failed!!", clazz.getSimpleName(), key.toString());
        return ret;
    }

    @SuppressWarnings("unchecked")
    public static <T extends RefBase> T getOrLast(Class<T> clazz, Object key) {
        T ret = null;
        if (instance.refs.containsKey(clazz)) {
            ret = (T) instance.refs.get(clazz).get(key);
        }
        if (ret == null)
            return getAll(clazz).last();
        return ret;
    }

    @SuppressWarnings("unchecked")
    public static <T extends RefBase> RefContainer<T> getAll(Class<T> clazz) {
        if (!instance.refs.containsKey(clazz)) {
            instance.refs.put(clazz, new RefContainer<T>());
        }
        return (RefContainer<T>) instance.refs.get(clazz);
    }

    public static <T extends RefBase> int size(Class<T> clazz) {
        if (!instance.refs.containsKey(clazz)) {
            instance.refs.put(clazz, new RefContainer<T>());
        }
        return instance.refs.get(clazz).size();
    }

    public static int getFactor(String name) {
        try {
            RefFactor ref = get(RefFactor.class, name);
            if (ref != null) {
                return ref.Value;
            }
        } catch (Exception e) {
            return 0;
        }
        return 0;
    }

    public static int getFactor(String name, int defaultValue) {
        try {
            RefFactor ref = get(RefFactor.class, name);
            if (ref != null) {
                return ref.Value;
            }
        } catch (Exception e) {
            return defaultValue;
        }
        return defaultValue;
    }

    public static String getGeneral(String name, String defaultValue) {
        try {
            RefGeneral ref = get(RefGeneral.class, name);
            if (ref != null) {
                return ref.Value;
            }
        } catch (Exception e) {
            return defaultValue;
        }
        return defaultValue;
    }

    public static List<String> getGeneral(String name) {
        List<String> list = new ArrayList<>();
        RefGeneral ref;
        ref = get(RefGeneral.class, name);
        try {
            if (ref != null) {
                String[] lists = ref.Value.split(";");
                list = Arrays.asList(lists);
                return list;
            }
        } catch (Exception e) {
            if (null == ref) {
                CommLogD.error("getGeneral name:{}, null", name);
            } else {
                CommLogD.error("getGeneral name:{}, value:{} parse List failed", name, ref.Value);
            }
            return list;
        }
        return list;
    }

    public void reload() {
        CommLogD.info("=======开始加载配表");
        dulError.clear();
        // 加载 准备工作
        checkDirects();
        renameRefFilesToLowcase();


        renameRefFilesToLowercaseEx();

        // 加载 配表信息
        load(RefBase.class);// 默认加载
        onCustomLoad();// 自定义加载

        // 进行配表校验
        assertPassed = assertRefs();
        CommLogD.info("=======配表加载结束");
    }

    private boolean renameRefFilesToLowercaseEx() {

        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath*:configs/client/*.txt");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename != null) {
                    Resource newResource = resolver.getResource(resource.getURI().getPath() + "/" + filename.toLowerCase() + ".txt");
                    if(!newResource.exists()){
                        InputStream inputStream = resource.getInputStream();
                        //inputstream 写入newResource中
                        File newFile = new File(newResource.getURI().getPath());

                    }

                }
                //判断是否存在


            }
        } catch (Exception e) {


        }


        return false;

    }

    public boolean assertRefs() {
        long begin = CommTime.nowMS();
        CommLogD.info("进行配表检测...");
        boolean rtn = true;
        for (Entry<Class<? extends RefBase>, RefContainer<?>> pair : refs.entrySet()) {
            for (RefBase ref : pair.getValue().values()) {
                try {
                    if (!ref.Assert()) {
                        CommLogD.error("[{}] 配表自校验发现问题:{}", ref.getClass().getSimpleName(), CommClass.getClassPropertyInfos(ref));
                        rtn = false;
                    }
                } catch (Throwable e) {
                    CommLogD.error("[{}] 配表自校验发现问题:{},异常:", ref.getClass().getSimpleName(), CommClass.getClassPropertyInfos(ref), e);
                    rtn = false;
                }
            }
            try {
                RefBase base = pair.getKey().newInstance();
                if (!base.AssertAll(pair.getValue())) {
                    CommLogD.error("[{}] 配表全局校验发现问题", pair.getKey().getSimpleName());
                    rtn = false;
                }
            } catch (Throwable e) {
                CommLogD.error("[{}] 配表全局校验发现问题, 异常:", pair.getKey().getSimpleName(), e);
                rtn = false;
            }
        }
        try {
            if (!assertAll()) {
                CommLogD.error("配表总检不通过");
                rtn = false;
            }
        } catch (Throwable e) {
            CommLogD.error("refdata自校验不通过", e);
            rtn = false;
        }
        CommLogD.info("配表检测完毕，用时:{}ms", CommTime.nowMS() - begin);
        return rtn;
    }

    protected abstract boolean assertAll();

    public boolean isAssertPassed() {
        return assertPassed;
    }

    public <T extends RefBase> void load(Class<T> clazz) {
        List<Class<?>> refdatas = CommClass.getAllClassByInterface(clazz, clazz.getPackage().getName());
        for (Class<?> cs : refdatas) {
            RefBase refdata = null;
            try {
                refdata = (RefBase) CommClass.forName(cs.getName()).newInstance();
            } catch (Exception e) {
                CommLogD.error("onAutoLoad occured error:{}", e.getMessage());
            }
            if (null == refdata)
                continue;

            RefContainer<?> data = refs.get(cs);

            if (data == null) {
                data = new RefContainer<>();
                refs.put(refdata.getClass(), data);
            }

            this.loadByClazz(refdata.getClass(), data);
        }
    }

    /**
     * 自动加载到refs字典
     */
    protected abstract void onCustomLoad();

    public abstract String getRefPath();

    public boolean checkDirects() {
        File path = new File(this.getRefPath());
        if (!path.exists() || !path.isDirectory()) {
            CommLogD.error("【【【Refdata文件夹地址(" + path.getAbsolutePath() + ")配置错误！！！】】】");
            System.exit(-1);
        }
        return true;
    }

    public boolean renameRefFilesToLowcase() {
        File path = new File(this.getRefPath());
        File files[] = path.listFiles();
        for (File refFile : files) {
            if (!refFile.isFile()) {
                // 不是文件，跳过
                continue;
            }
            if (!refFile.getName().toLowerCase().endsWith(".txt")) {
                // 不是配置文件，跳过
                continue;
            }
            File lowcaseFile = new File(refFile.getParentFile(), refFile.getName().toLowerCase());
            if (lowcaseFile.exists()) {
                // 已经是小写文件 || windows底下不区分则跳过
                continue;
            }
            refFile.renameTo(lowcaseFile);
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public <T extends RefBase> void loadByClazz(Class<? extends RefBase> clazz, RefContainer<T> data) {
        String name = clazz.getSimpleName();
        String path = String.format("%s%c%s.txt", this.getRefPath(), File.separatorChar, name.substring(3).toLowerCase());
        Map<String, Map<String, String>> table = CommFile.GetTable(path, 2, 3);

        Field keysField = null;
        for (Field f : clazz.getFields()) {
            RefField annotation = f.getAnnotation(RefField.class);
            if (annotation != null && annotation.iskey()) {
                if (keysField != null) {
                    CommLogD.error("[{}]配置了多个键值({},{})", clazz.getSimpleName(), f.getName(), keysField.getName());
                    System.exit(1);
                } else {
                    keysField = f;
                }
            }
        }
        if (keysField == null) {
            CommLogD.error("[{}]未配置键值", clazz.getSimpleName());
            System.exit(1);
        }

        for (Map<String, String> lineValue : table.values()) {
            String keysrtvalue = lineValue.get(keysField.getName());
            if (keysrtvalue == null) {
                CommLogD.error("[{}]txt配表上缺少键值[{}]的值配置", clazz.getName(), keysField.getName());
                System.exit(1);
            }
            Object keyvalue = parseCreateObj(keysField.getType(), keysrtvalue, clazz.getSimpleName(), keysField.getName());
            if (keyvalue == null) {
                CommLogD.error("[{}]txt配表上缺少键值[{}]值[{}]解析失败", clazz.getName(), keysField.getName(), keysrtvalue);
                continue;
            }
            T ref = data.get(keyvalue);
            if (ref == null) {
                try {
                    ref = (T) clazz.newInstance();
                } catch (Exception e) {
                    CommLogD.error("[{}]创建实例失败", e);
                    System.exit(1);
                }
                data.put(keyvalue, ref);
            }
            try {
                loadLineValue(ref, lineValue);
            } catch (Exception e) {
                CommLogD.error("[{}]解析配置时发生错误", clazz.getName(), e);
            }
        }
    }

    /**
     * 把字典里的key、value 对应设置到obj身上
     *
     * @param <M>
     * @param <T>
     * @param obj
     * @param lineValue
     * @throws IllegalAccessException
     * @throws IllegalArgumentException
     * @throws InstantiationException
     */
    @SuppressWarnings("unchecked")
    public <T extends RefBase> void loadLineValue(T obj, Map<String, String> lineValue) throws Exception {
        String parsingTable = obj.getClass().getSimpleName();
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                // SKIP static field
                continue;
            }
            RefField annotation = field.getAnnotation(RefField.class);
            if (annotation != null && !annotation.isfield()) {
                continue;
            }
            String varName = field.getName();
            String varValue = lineValue.get(varName);
            Class<?> typeClass = field.getType();
            Object fieldValue;

            // --------------------------------------------------
            // List<M>
            if (List.class.isAssignableFrom(typeClass)) {
                List<Object> listValue = null;
                if (typeClass.isAssignableFrom(List.class)) {// 声明为list接口
                    listValue = new ArrayList<>();
                } else {
                    listValue = (List<Object>) typeClass.newInstance();
                }

                if (null != varValue && !varValue.equals("")) {
                    Type gt = field.getGenericType(); // 得到泛型类型
                    ParameterizedType pt = (ParameterizedType) gt;
                    Class<?> clazz = (Class<?>) pt.getActualTypeArguments()[0];
                    String[] valueList = varValue.split(";");
                    int length = valueList.length;
                    for (int index = 0; index < length; index++) {
                        listValue.add(parseCreateObj(clazz, valueList[index], parsingTable, varName));
                    }
                }
                fieldValue = listValue;
            } // M[] 不支持int等简单类型
            else if (typeClass.isArray()) {
                Class<Object[]> typeListClass = (Class<Object[]>) field.getType();

                // M的类型
                Class<Object> subTypeClass = (Class<Object>) typeClass.getComponentType();

                Object[] listValue = (Object[]) Array.newInstance(subTypeClass, 0);
                if (null != varValue && !varValue.equals("")) {
                    String[] valueList = varValue.split(";");
                    int length = valueList.length;

                    listValue = (Object[]) Array.newInstance(subTypeClass, length);

                    for (int index = 0; index < length; index++) {
                        listValue[index] = parseCreateObj(typeListClass.getComponentType(), valueList[index], parsingTable, varName);
                    }
                }

                fieldValue = listValue;
            } // 非重复类型
            else if (null != varValue) {
                fieldValue = parseCreateObj(typeClass, varValue, parsingTable, varName);
            } else {
                fieldValue = null;
            }

            // --------------------------------------------------
            // 填充
            if (null != fieldValue) {
                field.set(obj, fieldValue);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object parseCreateObj(Class<?> field, String value, String tbName, String fieldName) {
        try {
            if (field == int.class || field == Integer.class) {
                // 小数取整
                int index = value.indexOf(".");
                if (-1 != index) {
                    value = value.substring(0, index);
                }
                // 空取0
                if (value.equals("")) {
                    return 0;
                }
                int ret = Integer.valueOf(value);
                return ret;
            } else if (field == long.class || field == Long.class) {
                // 空取0
                if (value.equals("")) {
                    return 0L;
                }
                return Long.valueOf(value);
            } else if (field == float.class || field == Float.class) {
                // 空取0
                if (value.equals("")) {
                    return 0F;
                }
                return Float.valueOf(value);
            } else if (field == double.class || field == Double.class) {
                // 空取0
                if (value.equals("")) {
                    return 0F;
                }
                return Double.valueOf(value);
            } else if (field == boolean.class || field == Boolean.class) {
                return Boolean.valueOf(value);
            } else if (field == NumberRange.class) {
                return NumberRange.parse(value);
            } else if (field == String.class) {
                return value;
            } else if (field.isEnum()) {
                if (value.isEmpty()) {
                    value = "None";
                }
                return Enum.valueOf((Class) field, value);
            }
            // 自定义类 暂不支持，容易导致初始化时查找对象死循环
        } catch (Exception e) {
            log("BaseRefDataMgr 解析值失败 [%s] field:[%s] type:[%s] value:[%s] ", tbName, fieldName, field.getSimpleName(), value);
        }
        return null;
    }

    private void log(String format, Object... param) {
        String err = String.format(format, param);
        if (!dulError.contains(err)) {
            CommLogD.error(err);
            dulError.add(err);
        }
    }
}