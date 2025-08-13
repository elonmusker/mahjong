package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_Notice;

import java.util.ArrayList;

/**
 * 自由扑克 公共通知
 * 
 * @author huaxing
 *
 */

public class SZYPK_Notice extends BaseSendMsg {
	public long roomID;
	public ZYPK_Notice notice; // 位置
	public int pos = -1;
	public ArrayList<Byte> publicCardList = null;

	public static SZYPK_Notice make(long roomID, ZYPK_Notice notice, int value) {
		SZYPK_Notice ret = new SZYPK_Notice();
		ret.roomID = roomID;
		ret.notice = notice;
		ret.pos = value;
		return ret;
	}

	public static SZYPK_Notice make(long roomID, ZYPK_Notice notice, int value, ArrayList<Byte> publicCardList) {
		SZYPK_Notice ret = new SZYPK_Notice();
		ret.roomID = roomID;
		ret.notice = notice;
		ret.pos = value;
		ret.publicCardList = publicCardList;
		return ret;
	}

	public static SZYPK_Notice make(long roomID, ZYPK_Notice notice, ArrayList<Byte> publicCardList) {
		SZYPK_Notice ret = new SZYPK_Notice();
		ret.roomID = roomID;
		ret.notice = notice;
		ret.publicCardList = publicCardList;
		return ret;
	}

}
