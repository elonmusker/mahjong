package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Op_KongPai;

/**
 * 自由扑克
 * 
 * @author huaxing
 *
 */

public class SZYPK_Clean extends BaseSendMsg {
	public long roomID;
	public Op_KongPai kongPai; // 位置
	public int cardSize = 0;

	public static SZYPK_Clean make(long roomID, int pkCardSize, Op_KongPai kongPai) {
		SZYPK_Clean ret = new SZYPK_Clean();
		ret.roomID = roomID;
		ret.cardSize = pkCardSize;
		ret.kongPai = kongPai;
		return ret;
	}
}
