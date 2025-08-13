package com.ddm.server.core.server;

import com.ddm.common.server.common.CommLogD;


/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月15日
 */
public class ServerIDUtils {

    // 每个服务器ID 有 int型和string两个， 客户端只知道string，服务端内部传输用int
    // int 基本是代表顺序id，如1服/2服， string的如无特殊需求，与int相同。遇到特殊情况可能是硬件ID之类的，毫无意义
    public static String getSidsBySid(int sid) {
        return String.valueOf(sid);
    }

    public static int getSidBySids(String sids) {
        try {
            return Integer.valueOf(sids);
        } catch (Exception e) {
            CommLogD.error("无法将[{}]转化为相关的数字型id", sids);
        }
        return 0;
    }
}
