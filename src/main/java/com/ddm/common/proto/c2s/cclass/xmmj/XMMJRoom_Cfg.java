package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.proto.c2s.cclass.BaseRoomCfgAbstract;

public class XMMJRoom_Cfg extends BaseRoomCfgAbstract {
	public int beishu = 0;
	public int dapai = 0;

	@Override
	public String toString() {
		return "XMMJRoom_Cfg [beishu=" + beishu + ", dapai=" + dapai + ", setCount=" + setCount + ", playerNum=" + playerNum + ", paymentRoomCardType=" + paymentRoomCardType + ", wanfa=" + wanfa + ", kexuanwanfa=" + kexuanwanfa + ", clubID=" + clubID + ", gameIndex=" + gameIndex + ", createType=" + createType + "]";
	}

}
