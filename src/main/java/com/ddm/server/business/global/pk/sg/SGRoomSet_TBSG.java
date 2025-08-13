package com.ddm.server.business.global.pk.sg;


import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
import com.ddm.common.proto.c2s.iclass.sg.CSG_AddBet;
import com.ddm.common.proto.c2s.iclass.sg.CSG_CallBacker;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;


/**
 * 三公一局游戏逻辑
 * 
 * @author Clark
 *
 */

public class SGRoomSet_TBSG<T> extends SGRoomSet<T>{
	

	public SGRoomSet_TBSG(SGRoom<?> room) {
		super(room);
	}
	

	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 */
	public boolean update(int sec) {
		boolean isClose = false;
		if(m_isSetEnd) this.endSet();
		switch(this.getStatus()){
			case SG_GAME_STATUS_NOMAL:
				if(CommTime.nowMS() - this.startMS >=  1000){
					this.endSet();
				}
				break;
			case SG_GAME_STATUS_RESULT:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.setAllGameReady(true);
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
	public void onAddBet(WebSocketRequest request, CSG_AddBet addBet) {
		request.error(ErrorCode.NotAllow, "onAddBet  do not addBet");
	}

	@Override
	public SG_GameStatus getStartStatus() {
		// TODO 自动生成的方法存根
		return SG_GameStatus.SG_GAME_STATUS_NOMAL;
	}

	@Override
	public void resultCalc() {
		// TODO 自动生成的方法存根
		SGGameResult result = new SGGameResult(this.room);
		result.calcByAll();
	}





	@Override
	public void setDefeault() {
		// TODO 自动生成的方法存根
		
	}


	@Override
	public void onHogEnd() {
		// TODO 自动生成的方法存根
		
	}
}
