package com.ddm.common.proto.c2s.iclass.lymj;

public class CLYMJ_SeeSSY {
	public long roomID;
    public long pid;
	public boolean seeSSY = false;//T：明查，F：暗查
    public static CLYMJ_SeeSSY make(long roomID,long pid,boolean seeSSY) {
    	CLYMJ_SeeSSY ret = new CLYMJ_SeeSSY();
    	ret.roomID = roomID;
        ret.pid = pid;
        ret.seeSSY = seeSSY;
        return ret;
    }
}
