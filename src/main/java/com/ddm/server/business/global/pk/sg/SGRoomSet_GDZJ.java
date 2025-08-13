package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
import com.ddm.common.proto.c2s.iclass.sg.CSG_CallBacker;
import com.ddm.common.proto.c2s.iclass.sg.CSG_Shimosho;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;


/**
 * 三公一局游戏逻辑
 * 
 * @author Clark
 *
 */

public class SGRoomSet_GDZJ<T> extends SGRoomSet<T>{
	
	public static final int ONSHIMOSHOCOUNTSET = 3;

	public SGRoomSet_GDZJ(SGRoom<?> room) {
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
		if(m_isSetEnd) this.endSet();
		switch(this.getStatus()){
			case SG_GAME_STATUS_BET:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onBetEnd();
				}
				break;
			case SG_GAME_STATUS_RESULT:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					SGRoomPos<?> pos = (SGRoomPos<?>) this.room.getPosMgr().getPosByPid(this.room.getControllerID());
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
	public void onCallBacker(WebSocketRequest request, CSG_CallBacker Backer) {
		request.error(ErrorCode.NotAllow, "onCallBacker  do not callbacer  ");
	}


	@Override
	public void onShimosho(WebSocketRequest request, CSG_Shimosho addBet) {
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
	public SG_GameStatus getStartStatus() {
		// TODO 自动生成的方法存根
		return SG_GameStatus.SG_GAME_STATUS_BET;
	}

	@Override
	public void resultCalc() {
		// TODO 自动生成的方法存根
		SGGameResult result = new SGGameResult(this.room);
		result.calcByCallBacker();
	}

	@Override
	public void onHogEnd() {
	}
}
