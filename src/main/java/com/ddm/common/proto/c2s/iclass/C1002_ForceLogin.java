package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C1002_ForceLogin extends BaseSendMsg {
    
    public int loginkey;
    public long pid;


    public static C1002_ForceLogin make(int loginkey, long pid) {
        C1002_ForceLogin ret = new C1002_ForceLogin();
        ret.loginkey = loginkey;
        ret.pid = pid;

        return ret;
    

    }
}