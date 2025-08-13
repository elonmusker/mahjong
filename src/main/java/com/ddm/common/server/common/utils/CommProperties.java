package com.ddm.common.server.common.utils;

import com.ddm.common.server.common.CommLogD;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;


/**
 * 管理加载的properties文件
 *
 * @author Deniulor
 */
public class CommProperties {

    private static Set<String> loadedProperties = new HashSet<>();

    /**
     * 从指定配置文件中读取properties配置
     *
     * @param file
     * @return
     */
    public static boolean load(String file) {
        return load(file, true);
    }

    public static boolean load(String file, boolean userlogger) {
        // 输入有效则开始读取对应配置
        System.err.println("properties file is:" + file);
        try ( InputStream fileInputStream  = Files.newInputStream(Paths.get(file))) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(fileInputStream));
            Properties properties = new Properties();
            properties.load(reader);
            Properties pre = System.getProperties();
            for (Entry<Object, Object> entry : properties.entrySet()) {
                String key = entry.getKey().toString().trim();
                String value = entry.getValue().toString().trim();
                if (value.endsWith(";")) {
                    value = value.substring(0, value.length() - 1);
                }
                System.out.println("property key:" + key + "  value:" + value);
                pre.setProperty(key, value);
            }
            CommProperties.loadedProperties.add(file);
        } catch (IOException e) {
            System.err.println("加载properties[" + file + "]失败, inputStream is null");
            return false;
        }
        return true;
    }

    /**
     * 输出所有的读取过的配置文件信息
     */
    public static void printPropertis() {
        for (String filepath : loadedProperties) {
            CommLogD.info("");
            CommLogD.info("print properties in file:{}", filepath);
            try (BufferedReader bf = new BufferedReader(new InputStreamReader(new FileInputStream(filepath)))) {
                Properties properties = new Properties();
                properties.load(bf);
                for (Entry<Object, Object> entry : properties.entrySet()) {
                    String key = entry.getKey().toString().trim();
                    String value = entry.getValue().toString().trim();
                    if (value.endsWith(";")) {
                        value = value.substring(0, value.length() - 1);
                    }
                    CommLogD.info("property key:{}  value:{}", key, value);
                }
            } catch (Exception e) {
                CommLogD.error("file({}) load failed", e);

            }
        }
    }
}
