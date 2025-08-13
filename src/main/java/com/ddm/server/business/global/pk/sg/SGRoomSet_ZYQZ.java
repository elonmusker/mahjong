package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
import com.ddm.common.server.common.utils.CommTime;


/**
 * 三公一局游戏逻辑
 * 
 * @author zaf
 *
 */

public class SGRoomSet_ZYQZ<T> extends SGRoomSet<T>{
	

	public SGRoomSet_ZYQZ(SGRoom<?> room) {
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
					this.setAllGameReady(true);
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
			if (this.getCallBackerCount() <= 1) {
				isRandBackerPos = false;
			}
			rand = (int) (Math.random()*this.callbackerList.size());
			Victory vic = this.callbackerList.get(rand);
			if(null != vic && vic.getNum() == 1){
				rand =vic.getPos();
			} else {
				for(int i = 0 ;i < this.callbackerList.size(); i++){
					rand = (rand + 1) % this.callbackerList.size();
					Victory temp = this.callbackerList.get(rand);
					if(null != temp && temp.getNum() == 1){
						rand =temp.getPos();
						break;
					}
				}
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
