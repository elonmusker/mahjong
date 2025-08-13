package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SGet_Location extends BaseSendMsg{
	public long roomID;
	public int pos;
	public double Latitude; //纬度
	public double Longitude; //精度
	
	public static SGet_Location make(long roomID, int pos, double Latitude, double Longitude) {
		SGet_Location ret = new SGet_Location();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.Latitude = Latitude;
        ret.Longitude = Longitude;
        return ret;
    }
}
