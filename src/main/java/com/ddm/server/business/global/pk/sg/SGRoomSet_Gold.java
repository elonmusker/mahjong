package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
import com.ddm.common.server.common.utils.CommTime;

import java.util.ArrayList;


/**
 * 三公一局游戏逻辑
 * 
 * @author Clark
 *
 */

public class SGRoomSet_Gold<T> extends SGRoomSet<T>{
	

	public SGRoomSet_Gold(SGRoom<?> room) {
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
			case SG_GAME_STATUS_HOG:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onHogEnd();
				}
				break;	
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
					//this.setAllGameReady(true);
					
				}
				isClose = true;
				break;
			default:
				break;
		}
		
		return isClose;
	}
	
	
	//抢庄结束
	@Override
	public void onHogEnd(){		
		int rand = 0;
		boolean isRandBackerPos = true;
		if (this.getCallBackerCount() > 0) {
			
			ArrayList<Victory> maxCallBackerList = new ArrayList<Victory>();
			int  maxCallBackerNum = 0;
			int  maxCallBackerPos = 0;
			for (Victory vic : this.callbackerList) {
				if(vic.getNum() > maxCallBackerNum ){
					maxCallBackerPos = vic.getPos();
					maxCallBackerNum = vic.getNum();
					maxCallBackerList.clear();
				}else if(maxCallBackerNum >= 1 && vic.getNum() == maxCallBackerNum ){
					if (maxCallBackerList.size() == 0) {
						maxCallBackerList.add(new Victory(maxCallBackerPos, maxCallBackerNum));
					} 
					maxCallBackerList.add(vic);
				}
			}
			
			if (maxCallBackerNum >  0) {
				if (maxCallBackerList.size() == 0) {
					rand = maxCallBackerPos;
					isRandBackerPos = false;
				} else {
					rand = (int) (Math.random()*maxCallBackerList.size());
					rand = maxCallBackerList.get(rand).getPos();
				}
			}else{
				rand = this.getRandPos();
			}
		}else{
			rand = this.getRandPos();
		}
		int callbacker = rand;
		
		
		this.setBackerPos(callbacker, isRandBackerPos);
		
		this.setStatus(SG_GameStatus.SG_GAME_STATUS_ONSURECALLBACKER);

		this.sendTuZhuPoint();
	
		
	}
	
	@Override
	public SG_GameStatus getStartStatus() {
		// TODO 自动生成的方法存根
		return SG_GameStatus.SG_GAME_STATUS_HOG;
	}

	@Override
	public void resultCalc() {
		// TODO 自动生成的方法存根
		SGGameResult result = new SGGameResult(this.room);
		result.calcByCallBacker();
	}



	@Override
	public void setDefeault() {
		// TODO 自动生成的方法存根
		
	}
}
