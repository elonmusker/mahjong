package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 环信语音sdk
 * */
public class CRoom_HXSDKChat extends BaseSendMsg {
	public long roomID; //房间ID
	public String conferenceID;//环信会议ID
	public String psd;//密码

    public static CRoom_HXSDKChat make(long roomID,String conferenceID, String psd) {
    	CRoom_HXSDKChat ret = new CRoom_HXSDKChat();
        ret.roomID = roomID;
        ret.conferenceID = conferenceID;
        ret.psd = psd;
        return ret;
    }


}