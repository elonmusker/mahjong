package com.ddm.server.business.global.pk.sss;

import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.iclass.sss.SSSS_CardReadyChg;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

public class SSSRoomPos<T> extends RoomPosDelegateAbstract<T>{

	// 十三水
	private boolean isCardReady = false; // 是否已经准备好，全部准备好，才能开始进行第一轮游戏
	public SSSRoomPos(int posID, RoomDelegateAbstract<?> room) {
		super(posID, room);
	}

	
	/**
	 * 玩家的牌准备
	 * 
	 * @param request
	 * @param isReady
	 * @param pid
	 */
	public void playerCardReady(WebSocketRequest request, boolean isReady, long pid) {
		if (this.room.getState() != RoomState.Playing) {
			request.error(ErrorCode.NotAllow, "cur state：" + this.room.getState().toString());
			return;
		}
		setCardReady(isReady);
		request.response();
	}


	/**
	 * 十三水 设置准备
	 * 
	 * @param isReady
	 */
	public void setCardReady(boolean isReady) {
		if (this.isCardReady)
			return;
		this.isCardReady = isReady;
		clearLatelyOutCardTime();
		this.room.notify2All(SSSS_CardReadyChg.make(this.room.getRoomID(), posID, isReady));
	}

	/**
	 * 十三水 清除牌序准备状态
	 */
	public void clearCardReady() {
		this.isCardReady = false;
	}

	/**
	 * 十三水 获取牌序状态
	 * 
	 * @return
	 */
	public boolean isCardReady() {
		return this.isCardReady;
	}
	
	public BaseRoom_Pos getNotify_PosInfo() {
		BaseRoom_Pos tmPos = super.getNotify_PosInfo();
		tmPos.trusteeship = isTrusteeship;// 托管状态
		tmPos.isCardReady = isCardReady;
//		tmPos.isPlaying = this.isPlayTheGame();


		return tmPos;
	}

}
