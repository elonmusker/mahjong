package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 十三水 接收客户端数据 解散房间
 * 
 * @author Huaxing
 *
 */
public class CSSS_DissolveRoom extends BaseSendMsg {

	public long roomID;

	public static CSSS_DissolveRoom make(long roomID) {
		CSSS_DissolveRoom ret = new CSSS_DissolveRoom();
		ret.roomID = roomID;
		return ret;

	}
}