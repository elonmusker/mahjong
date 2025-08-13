package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CGet_Location extends BaseSendMsg {
	public long roomID; //房间id
	public String key;  //房间key
	public double Latitude; //纬度
	public double Longitude; //精度
	
	public static CGet_Location make(long roomID,String key, double Latitude, double Longitude) {
		CGet_Location ret = new CGet_Location();
        ret.roomID = roomID;
        ret.key = key;
        ret.Latitude = Latitude;
        ret.Longitude = Longitude;
        return ret;
    }
}
