package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 短链接生成
 * @author Huaxing
 *
 */
public class CShorten_Generate extends BaseSendMsg {
    public String url;
    public static CShorten_Generate make(String url) {
    	CShorten_Generate ret = new CShorten_Generate();
        ret.url = url;
        return ret;
    

    }
}