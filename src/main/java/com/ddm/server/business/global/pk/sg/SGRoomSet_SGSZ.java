package com.ddm.server.business.global.pk.sg;


import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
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

public class SGRoomSet_SGSZ<T> extends SGRoomSet<T>{
	

	public SGRoomSet_SGSZ(SGRoom<?> room) {
		super(room);
	}
	
	/*
	 * 确定庄家
	 * **/
	@Override
	public void setDefeault(){
		int backerPos = -1 ;
		boolean isRandBackerPos = false;
		if(this.room.getCurSetID() == 1){
			backerPos = this.getRandPos();
			isRandBackerPos = true;
		}else{
			backerPos = this.room.getCallBacker();
		}
		this.setBackerPos(backerPos, isRandBackerPos);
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
			case SG_GAME_STATUS_ONSURECALLBACKER:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onSureCallbacker();
				}
				break;
			case SG_GAME_STATUS_BET:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onBetEnd();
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
	public SG_GameStatus getStartStatus() {
		// TODO 自动生成的方法存根
		return SG_GameStatus.SG_GAME_STATUS_ONSURECALLBACKER;
	}

	@Override
	public void resultCalc() {
		// TODO 自动生成的方法存根
		SGGameResult result = new SGGameResult(this.room);
		result.calcByCallBacker();
		
		int maxCrawType = this.crawTypeList.get(0);
		int pos = 0;
		for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
			if(!this.playingList.get(i)) continue;
			int tempType = this.crawTypeList.get(i);
			if(maxCrawType < tempType){
				maxCrawType = tempType;
				pos =  i;
			}else if (maxCrawType == tempType) {
				SGRoomPos<?> tempRoomPos = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
				SGRoomPos<?> maxRoomPos = (SGRoomPos<?>) this.room.getPosMgr().getPos(pos);
				if (SGGameLogic.CompareCard(tempRoomPos.privateCards, maxRoomPos.privateCards)) {
					maxCrawType = tempType;
					pos =  i;
				}
			}
		}
		
		if (maxCrawType >= SGGameLogic.SG_SG) {
			this.room.setCallBacker(pos);
		}else{
			this.room.setCallBacker(this.getBackerPos());
		}
		
	}



	@Override
	public void onHogEnd() {
		// TODO 自动生成的方法存根
		
	}
}
