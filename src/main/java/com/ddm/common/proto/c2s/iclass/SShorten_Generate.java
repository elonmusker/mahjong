package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SShorten_Generate extends BaseSendMsg {
    public String requestUrl;
    public static SShorten_Generate make(String requestUrl) {
    	SShorten_Generate ret = new SShorten_Generate();
        ret.requestUrl = requestUrl;
        return ret;
    }
}
