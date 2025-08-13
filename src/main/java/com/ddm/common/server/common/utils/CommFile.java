package com.ddm.common.server.common.utils;

import com.ddm.common.server.common.CommLogD;

import java.io.*;
import java.nio.CharBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class CommFile {

    public static void close(Closeable... closeables) {
        for (Closeable c : closeables) {
            try {
                if (c != null) {
                    c.close();
                }
            } catch (IOException e) {
                CommLogD.error(NetUtil.class.getName(), e);
            }
        }
    }

    /**
     * 读文件
     *
     * @param path
     * @return
     * @throws IOException
     */
    public static String bufferedReader(String path) throws IOException {
        File file = new File(path);
        if (!file.exists() || file.isDirectory()) {
            throw new FileNotFoundException("file not exist:" + path);
        }

        BufferedReader br = new BufferedReader(new FileReader(file));
        StringBuilder sb = new StringBuilder();

        String line = null;
        while ((line = br.readLine()) != null) {
            sb.append(line).append("\n");
        }
        br.close();
        return sb.toString();
    }

    /**
     * 读文件, 解决编码问题
     *
     * @param path
     * @param code
     * @return
     * @throws IOException
     */
    @SuppressWarnings("resource")
    public static String BufferedReaderEncode(String path, String code) throws IOException {
        File file = new File(path);
        if (!file.exists() || file.isDirectory()) {
            throw new FileNotFoundException();
        }

        FileInputStream fr = new FileInputStream(path);
        BufferedReader br = new BufferedReader(new InputStreamReader(fr, code));

        StringBuilder sb = new StringBuilder();
        String temp = br.readLine();

        while (null != temp) {
            sb.append(temp).append(" ");
            temp = br.readLine();
        }
        return sb.toString();
    }

    /**
     * 将文件内容解析为二维表
     *
     * @param path
     * @param fieldLine
     *            字段所在行(首行从1算起)
     * @param contentLine
     *            正文起始行
     * @return
     */
    public static Map<String, Map<String, String>> GetTable(String path, int fieldLine, int contentLine) {
        Map<String, Map<String, String>> table = new HashMap<>();

        File file = new File(path);
        if (!file.exists() || file.isDirectory() || fieldLine >= contentLine || fieldLine <= 0 || contentLine <= 0) {
            CommLogD.error("file not exist:{} ", path);
            return table;
        }

        Charset cs = Charset.forName("utf-8");
        BufferedReader br = null;
        try {
            FileInputStream fr = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fr, cs));
        } catch (FileNotFoundException e) {
            CommLogD.error(null, e);
        }
        if (null == br) {
            CommLogD.error("Refdata readfailed:{} ", path);
            return table;
        }

        String temp = null;

        String[] fields = null;
        int curLine = 0;
        do {
            try {
                temp = br.readLine();
                if (null == temp) {
                    break;
                }

                temp = temp.trim();
                curLine += 1;

                if (temp.equals("")) {
                    continue;
                }

                if (fieldLine == curLine) {
                    // 解析表头
                    String[] values = temp.split("\t");
                    if (0 >= values.length) {
                        CommFile.close(br);
                        CommLogD.error("ParseTable fieldCnt <= 0, path:{}", path);
                        return table;
                    }
                    // 过滤空格
                    fields = new String[values.length];
                    for (int index = 0; index < values.length; index++) {
                        fields[index] = values[index].trim();
                    }
                } else if (curLine >= contentLine) {
                    if (null == fields) {
                        CommFile.close(br);
                        CommLogD.error("ParseTable fieldCnt null(fieldLine: {}), path:{}", fieldLine, path);
                        return table;
                    }

                    // 解析内容
                    String[] values = temp.split("\t");
                    if (fields.length < values.length) {
                        CommLogD.error("解析表失败 [{}]头部字段数({})<值字段数({}) 无法解析, content:{}, path:{}", file.getName(), fields.length, values.length, temp);
                        continue;
                    }

                    // 单行字典
                    Map<String, String> lineValue = new ConcurrentHashMap<>();
                    for (int index = 0; index < fields.length; index++) {
                        if (values.length > index) {
                            lineValue.put(fields[index], values[index].trim());
                        } else {
                            lineValue.put(fields[index], "");
                        }
                    }

                    // 放入总表
                    String key = values[0];
                    if (table.containsKey(key)) {
                        CommLogD.error("键值重复: {}, at line:{}, path:{}", key, curLine, path);
                    }
                    table.put(key, lineValue);
                }
            } catch (IOException e) {
                CommLogD.error(null, e);
            }
        } while (null != temp);

        CommFile.close(br);

        return table;
    }

    /**
     * 将文件内容解析为行表
     *
     * @param path
     * @param fieldLine
     *            字段所在行(首行从1算起)
     * @param contentLine
     *            正文起始行
     * @return
     */
    public static List<Map<String, String>> GetRowSet(String path, int fieldLine, int contentLine) {
        List<Map<String, String>> lines = new ArrayList<>();
        Map<String, Map<String, String>> table = new ConcurrentHashMap<>();

        File file = new File(path);
        if (!file.exists() || file.isDirectory() || fieldLine >= contentLine || fieldLine <= 0 || contentLine <= 0) {
            return lines;
        }

        Charset cs = Charset.forName("utf-8");
        BufferedReader br = null;
        try {
            FileInputStream fr = new FileInputStream(file);
            br = new BufferedReader(new InputStreamReader(fr, cs));
        } catch (FileNotFoundException e) {
            CommLogD.error(null, e);
        }
        if (null == br) {
            return lines;
        }

        String temp = null;

        String[] fields = null;
        int curLine = 0;
        do {
            try {
                temp = br.readLine();
                if (null == temp) {
                    break;
                }

                temp = temp.trim();
                curLine += 1;

                if (temp.equals("")) {
                    continue;
                }

                if (fieldLine == curLine) {
                    // 解析表头
                    String[] values = temp.split("\t");
                    if (0 >= values.length) {
                        CommFile.close(br);
                        CommLogD.error("ParseTable fieldCnt <= 0, path:{}", path);
                        return lines;
                    }
                    // 过滤空格
                    fields = new String[values.length];
                    for (int index = 0; index < values.length; index++) {
                        fields[index] = values[index].trim();
                    }
                } else if (curLine >= contentLine) {
                    if (null == fields) {
                        CommFile.close(br);
                        CommLogD.error("ParseTable fieldCnt null(fieldLine: {}), path:{}", fieldLine, path);
                        return lines;
                    }

                    // 解析内容
                    String[] values = temp.split("\t");
                    if (fields.length < values.length) {
                        CommLogD.error("解析表失败 代码字段({}) < 配表字段({}), content:{}, path:{}", fields.length, values.length, temp, path);
                        continue;
                    }

                    // 单行字典
                    Map<String, String> lineValue = new ConcurrentHashMap<>();
                    for (int index = 0; index < fields.length; index++) {
                        if (values.length > index) {
                            lineValue.put(fields[index], values[index].trim());
                        } else {
                            lineValue.put(fields[index], "");
                        }
                    }

                    // 放入总表
                    String key = values[0];
                    if (table.containsKey(key)) {
                        CommLogD.error("键值重复: {}, at line:{}, path:{}", key, curLine, path);
                    }
                    table.put(key, lineValue);
                    lines.add(lineValue);
                }
            } catch (IOException e) {
                CommLogD.error(null, e);
            }
        } while (null != temp);

        CommFile.close(br);

        return lines;
    }

    /**
     * 递归获取指定后缀的文件
     *
     * @param dirPath
     * @param fileList
     * @param postfix
     */
    public static void getFileListByPath(String dirPath, List<File> fileList, String postfix) {
        File dir = new File(dirPath);
        File[] files = dir.listFiles();

        if (files == null || files.length == 0) {
            return;
        }

        List<File> subDirFileList = new ArrayList<>();
        List<File> curDirFileList = new ArrayList<>();

        for (File file : files) {
            if (file.isDirectory()) {
                getFileListByPath(file.getAbsolutePath(), subDirFileList, postfix);
            } else {
                if (!postfix.isEmpty() && !file.getName().toLowerCase().endsWith("." + postfix.trim())) {
                    // curDirFileList.add(file);
                    continue;
                } else {
                    curDirFileList.add(file);
                }
            }
        }

        fileList.addAll(subDirFileList);
        fileList.addAll(curDirFileList);
    }

    public static void getLinesFromFile(List<String> methodList, String strFilePath) {
        File file = null;
        BufferedReader br = null;
        String strLine = null;
        try {
            file = new File(strFilePath);// 文件路径
            br = new BufferedReader(new FileReader(file));
            while ((strLine = br.readLine()) != null) {
                if (!strLine.trim().isEmpty()) {
                    methodList.add(strLine.trim());
                }
            }
        } catch (FileNotFoundException e) {
            CommLogD.error(null, e);
        } catch (IOException e) {
            CommLogD.error(null, e);
        }
    }

    /**
     * get the byte data of the file
     *
     * @param filePath
     * @return char array of the file content
     */
    public static CharBuffer getFileData(String filePath) {
        CharBuffer data = null;

        File file = new File(filePath);
        if (!file.exists())
            return null;
        FileInputStream fin = null;
        InputStreamReader isReader = null;
        BufferedReader bufReader = null;

        try {
            fin = new FileInputStream(file);
            isReader = new InputStreamReader(fin, "UTF-8");
            bufReader = new BufferedReader(isReader);

            data = CharBuffer.allocate((int) file.length());
            int count = bufReader.read(data);
            data.limit(count);
        } catch (Exception e) {
            return null;
        } finally {
            if (fin != null) {
                try {
                    fin.close();
                } catch (IOException e) {
                }
            }
            if (isReader != null) {
                try {
                    isReader.close();
                } catch (IOException e) {
                }
            }
            if (bufReader != null) {
                try {
                    bufReader.close();
                } catch (IOException e) {
                }
            }
        }

        return data;
    }

    public static String getTextFromFile(String strFilePath) {
        CharBuffer buf = getFileData(strFilePath);
        if (buf != null) {
            String res = new String(buf.array());
            return res.trim();
        }
        return null;
    }

    public static Set<String> getLineSetsFromFile(String strFilePath) {
        Set<String> rowsets = new HashSet<>();
        List<String> lines = getLinesFromFile(strFilePath);
        for (String line : lines) {
            rowsets.add(line);
        }

        return rowsets;
    }

    public static List<String> getLinesFromFile(String strFilePath) {
        File file = null;
        BufferedReader br = null;
        String strLine = null;
        List<String> rowsets = new LinkedList<>();
        try {
            file = new File(strFilePath);// 文件路径
            br = new BufferedReader(new FileReader(file));
            while ((strLine = br.readLine()) != null) {
                if (!strLine.trim().isEmpty()) {
                    rowsets.add(strLine.trim());
                }
            }
        } catch (FileNotFoundException e) {
            CommLogD.error("getLinesFromFile", e);
        } catch (IOException e) {
            CommLogD.error("getLinesFromFile", e);
        } finally {
            if (br != null) {
                try {
                    br.close();

                } catch (Exception e) {
                    CommLogD.error("getLinesFromFile", e);
                }
            }
        }
        return rowsets;
    }

    /**
     * 拷贝文件
     * 
     * @param from
     * @param to
     * @throws IOException
     */
    public static void Copy(String from, String to) throws IOException {
        RandomAccessFile fromFile = null;
        RandomAccessFile toFile = null;
        try {

            String currentDir = System.getProperty("user.dir");
            CommLogD.info("Current dir using System:" + currentDir);

            fromFile = new RandomAccessFile(from, "r");
            FileChannel fromChannel = fromFile.getChannel();

            toFile = new RandomAccessFile(to, "rw");
            FileChannel toChannel = toFile.getChannel();

            long size = fromChannel.size();

            fromChannel.transferTo(0, size, toChannel);

        } finally {
            if (fromFile != null) {
                fromFile.close();
            }
            if (toFile != null) {
                toFile.close();
            }
        }
    }

    /**
     * 保存内容到路径
     * 
     * @param path
     * @param content
     * @throws IOException
     */
    public static void Write(String path, byte[] content) throws IOException {
        Write(path, new String(content));
    }

    public static void Write(String path, String content) throws IOException {
        File f = new File(path);

        FileOutputStream fos = new FileOutputStream(f);
        OutputStreamWriter osw = new OutputStreamWriter(fos, "UTF-8");
        osw.write(content);
        osw.flush();
        osw.close();
    }
}
