package com.ddm.server.business.global.pk.nn;

import com.ddm.common.proto.c2s.cclass.nn.NN_define.NN_GameStatus;
import com.ddm.common.proto.c2s.iclass.nn.CNN_CallBacker;
import com.ddm.common.proto.c2s.iclass.nn.CNN_Shimosho;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;


/**
 * 牛牛一局游戏逻辑
 * 
 * @author Clark
 *
 */

public class NNRoomSet_GDZJ<T> extends NNRoomSet<T>{
	
	public static final int ONSHIMOSHOCOUNTSET = 3;

	public NNRoomSet_GDZJ(NNRoom<?> room) {
		super(room);
	}
	
	/*
	 * 设置默认参数
	 * **/
	@Override
	public void setDefeault(){
		RoomPosDelegateAbstract<?> roomPos = this.room.getPosMgr().getPosByPid(this.room.getControllerID());
		this.setBackerPos(roomPos.posID, false);
	}

	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 */
	@Override
	public boolean update(int sec) {
		boolean isClose = false;
		switch(this.getStatus()){
			case NN_GAME_STATUS_BET:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onBetEnd();
				}
				break;
			case NN_GAME_STATUS_SENDCARD_SECOND:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onSendCardEnd();
				}
				break;
			case NN_GAME_STATUS_RESULT:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					NNRoomPos<?> pos = (NNRoomPos<?>) this.room.getPosMgr().getPosByPid(this.room.getControllerID());
					if(this.room.cfg.score > 0 &&  pos.point <= 0){
						this.room.endRoom();
						return true;
					}else{
						this.setAllGameReady(true);
					}
				}
				isClose = true;
				break;
			default:
				break;
		}
		
		return isClose;
	}
		

	@Override
	public void onCallBacker(WebSocketRequest request, CNN_CallBacker Backer) {
		request.error(ErrorCode.NotAllow, "onCallBacker  do not callbacer  ");
	}


	@Override
	public void onShimosho(WebSocketRequest request, CNN_Shimosho addBet) {
		if(this.room.cfg.score <= 0){
			request.error(ErrorCode.NotAllow, "onShimosho is error do not shimosho");
			return;
		}
		
		if (ONSHIMOSHOCOUNTSET >  this.room.getCurSetID() || this.room.cfg.score <= 0) {
			request.error(ErrorCode.NotAllow, "onShimosho is error do not  curset:"+this.room.getCurSetID());
			return;
		}
		
		this.room.endRoom();
		request.response();
	}
	
	@Override
	public int getSendCardNumber() {
		// TODO 自动生成的方法存根
		int count = 0;
		if(this.getStatus() == NN_GameStatus.NN_GAME_STATUS_SENDCARD_SECOND)
		{
			count = 5;
		}
		return count;
	}

	@Override
	public NN_GameStatus getStartStatus() {
		// TODO 自动生成的方法存根
		return NN_GameStatus.NN_GAME_STATUS_BET;
	}

	@Override
	public void resultCalc() {
		// TODO 自动生成的方法存根
		NNGameResult result = new NNGameResult(this.room);
		result.calcByCallBacker();
	}

	@Override
	public void onHogEnd() {
	}
}
