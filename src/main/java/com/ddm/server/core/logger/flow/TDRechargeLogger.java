package com.ddm.server.core.logger.flow;

import com.ddm.common.server.common.CommLogD;
import com.ddm.server.core.server.ServerConfig;
import com.google.gson.JsonObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;


public class TDRechargeLogger {
    private static TDRechargeLogger instance = new TDRechargeLogger();

    public static TDRechargeLogger getInstance() {
        return instance;
    }

    public static void sendRechargeLog(String msgID, String status, String OS, String accountID, String orderID, double currencyAmount, String currencyType,
            double virtualCurrencyAmount, long chargeTime, int level) {
        try {
            JsonObject param = new JsonObject();
            param.addProperty("msgID", msgID);
            param.addProperty("status", status);
            param.addProperty("OS", OS);
            param.addProperty("accountID", accountID);
            param.addProperty("orderID", orderID);
            param.addProperty("currencyAmount", currencyAmount);
            param.addProperty("currencyType", currencyType);
            param.addProperty("virtualCurrencyAmount", "" + virtualCurrencyAmount);
            param.addProperty("chargeTime", chargeTime);
            param.addProperty("gameServer", ServerConfig.ServerID());
            param.addProperty("level", level);
            byte[] dataByte = gzip(param.toString());
            HttpClient clinet = new HttpClient("api.talkinggame.com", "80", "/api/charge/AFD01539828B4779B97DBE613E6FB89C");
            CommLogD.warn("result data : ", clinet.doPost(dataByte));

        } catch (Exception e) {
            CommLogD.warn("TD充值日志发送失败:{}", e.toString());
        }

    }

    /**
     * 將字符串压缩为 gzip 流 * @param content
     * 
     * @return
     */
    private static byte[] gzip(String content) {
        ByteArrayOutputStream baos = null;
        GZIPOutputStream out = null;
        byte[] ret = null;
        try {
            baos = new ByteArrayOutputStream();
            out = new GZIPOutputStream(baos);
            out.write(content.getBytes());
            out.close();
            baos.close();
            ret = baos.toByteArray();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                try {
                    baos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return ret;
    }

    public static class HttpClient {
    	HttpURLConnection connection = null;
        URL url = null;
        private String DEFAULT_PROTOCOL = "http";
        private String SLASH = "/";
        private String COLON = ":";
        public String DEFAULT_NET_ERROR = "NetError";
        public String POST = "POST";

        public String doPost(byte[] Message) {
            String result = "";
            try {
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod(POST);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/msgpack");
                connection.setRequestProperty("Content-Length", String.valueOf(Message.length));
                DataOutputStream ds = new DataOutputStream(connection.getOutputStream());
                ds.write(Message);
                ds.flush();
                ds.close();
                result = _gzipStream2Str(connection.getInputStream());
                connection.disconnect();
            } catch (Exception e) {
                if (connection != null) {
                    connection.disconnect(); // ✅ 安全调用
                }
                e.printStackTrace();
            }
            return result;
        }


        private String _gzipStream2Str(InputStream inputStream) throws IOException {
            GZIPInputStream gzipinputStream = new GZIPInputStream(inputStream);
            byte[] buf = new byte[1024];
            int num = -1;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            while ((num = gzipinputStream.read(buf, 0, buf.length)) != -1) {
                baos.write(buf, 0, num);
            }
            return new String(baos.toByteArray(), "utf-8");
        }

        public HttpClient(String ServerName, String ServerPort, String QuestPath) {
            try {
                String ServerURL = "";
                ServerURL += DEFAULT_PROTOCOL;
                ServerURL += COLON;
                ServerURL += SLASH;
                ServerURL += SLASH;
                ServerURL += ServerName;
                if ((ServerPort != null) && (ServerPort.trim().length() > 0)) {
                    ServerURL += COLON;
                    ServerURL += ServerPort.trim();
                }
                if (QuestPath.charAt(0) != '/') {
                    ServerURL += SLASH;
                }
                ServerURL += QuestPath;
                url = new URL(ServerURL);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
