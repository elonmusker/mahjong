package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C1004_Login extends BaseSendMsg {
    
    public long accountID;
    public String openid;
    public String unionid;
    public String token;
    public String nickName;
    public byte sex;
    public String headImageUrl;
    public int serverID;
    public String version;


    public static C1004_Login make(long accountID,String openid,String unionid,String token, String nickName, byte sex, String headImageUrl, int serverID, String version) {
        C1004_Login ret = new C1004_Login();
        ret.accountID = accountID;
        ret.openid = openid;
        ret.unionid = unionid;
        ret.token = token;
        ret.nickName = nickName;
        ret.sex = sex;
        ret.headImageUrl = headImageUrl;
        ret.serverID = serverID;
        ret.version = version;

        return ret;
    

    }
}