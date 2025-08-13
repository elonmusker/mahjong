package com.ddm.common.server.common.utils;

import com.ddm.common.server.common.CommLogD;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class Txt2Utils {
    /**
     * 读取txt文件的内容
     *
     * @param file 想要读取的文件对象
     * @return 返回文件内容
     */
    public static String txt2String(File file) {
        StringBuilder result = new StringBuilder();
        try {
            String encoding = "GBK";
            InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);// 考虑到编码格式
            BufferedReader br = new BufferedReader(read);//构造一个BufferedReader类来读取文件
            String s = null;
            while ((s = br.readLine()) != null) {//使用readLine方法，一次读一行
                result.append(System.lineSeparator() + s);
            }
            br.close();
        } catch (Exception e) {
            CommLogD.error("txtFile to String error fileName:" + file.getName());
            e.printStackTrace();
        }
        return result.toString();
    }

    /**
     * 文本转换为map
     */
    public static Map<String, String> txt2Map(String filPath, String fileName, String encoding) {
        Map<String, String> result = new HashMap<String, String>();
        try (InputStream inputStream = Files.newInputStream(Paths.get(filPath + fileName))) {
            InputStreamReader read = new InputStreamReader(inputStream);
            BufferedReader br = new BufferedReader(read);//构造一个BufferedReader类来读取文件
            String s;
            while ((s = br.readLine()) != null) {//使用readLine方法，一次读一行

                s.trim();
                if (s.equals("")) {
                    continue;
                }

                String regex = "^(#|\\*|/*|//*/).(([\u0391-\uFFE5]+)|\\w+|.)";  //比配注释
                if (s.matches(regex)) {
                    continue;
                }

                if (s.indexOf("=") == -1) {
                    continue;
                }

                int find = s.indexOf("=");

                int lastPos = s.substring(find + 1).lastIndexOf(";");
                if (lastPos != -1) {
                    result.put(s.substring(0, find).trim(), s.substring(find + 1, find + 1 + lastPos).trim());
                } else {
                    result.put(s.substring(0, find).trim(), s.substring(find + 1).trim());
                }
            }
        } catch (Exception e) {
            CommLogD.error("txtFile to Map error file:" + filPath + fileName);
        }
        return result;
    }

    /**
     * 字符串转换为数组 integer
     */
    public static ArrayList<Integer> String2ListInteger(String str) {
        ArrayList<Integer> result = new ArrayList<Integer>();
        String txt = str.substring(str.indexOf("[") + 1, str.indexOf("]"));
        String[] strArray = txt.split(",");
        for (int i = 0; i < strArray.length; i++) {
            String temp = strArray[i];
            temp = temp.trim();
            if (temp.equals("")) {
                continue;
            }
            if (temp.startsWith("0x") || temp.startsWith("0X")) {
                result.add(Integer.parseInt(temp.substring(2), 16));
            } else {
                result.add(Integer.parseInt(temp));
            }
        }
        return result;
    }

    public static ArrayList<ArrayList<Integer>> String2Array(String str) {
        ArrayList<ArrayList<Integer>> result = new ArrayList<ArrayList<Integer>>();
        String txt = str.substring(str.indexOf("{") + 1, str.indexOf("}"));
        String[] strArray = txt.split(",,");
        for (int i = 0; i < strArray.length; i++) {
            String temp = strArray[i];
            result.add(String2ListInteger(temp));
        }
        return result;
    }
}
