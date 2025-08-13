package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_QiangZhuang;

/**
 * 自由扑克
 * @author huaxing
 *
 */

public class SZYPK_Zhuang extends BaseSendMsg {
	public long roomID;
    public ZYPK_QiangZhuang qiangZhuang;  //位置
    public int dPos = -1;
 
    public static SZYPK_Zhuang make(long roomID,ZYPK_QiangZhuang qiangZhuang) {
    	SZYPK_Zhuang ret = new SZYPK_Zhuang();
        ret.roomID = roomID;
        ret.qiangZhuang = qiangZhuang;
        return ret;
    }
    
    public static SZYPK_Zhuang make(long roomID,ZYPK_QiangZhuang qiangZhuang,int dPos) {
    	SZYPK_Zhuang ret = new SZYPK_Zhuang();
        ret.roomID = roomID;
        ret.qiangZhuang = qiangZhuang;
        ret.dPos = dPos;
        return ret;
    }
}
