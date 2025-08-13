package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.server.business.global.room.delegate.RoomPlayBackImplAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

public class PDKRoomPlayBackImpl extends RoomPlayBackImplAbstract {
	private static final String opCard = "OpCard";	//监听的消息
	private final static  String SetStart	= "SetStart";
	
	public PDKRoomPlayBackImpl(RoomPosMgrDelegateAbstract<?> roomPosMgrDelegateAbstract) {
		super(roomPosMgrDelegateAbstract);
	}

	@Override
	public boolean isOpCard(BaseSendMsg msg) {
		if(msg.getOpName().indexOf(opCard) > 0 || msg.getOpName().indexOf(SetStart) > 0) {
			return true;
		}
		return false;
	}
}
