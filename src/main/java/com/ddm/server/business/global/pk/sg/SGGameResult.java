package com.ddm.server.business.global.pk.sg;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameType;

import java.util.ArrayList;


public class SGGameResult {
	public SGRoom<?> room; //房间
	
	public final int timesList[][] = {{1,1,1,1,1,1,1,1,2,3,3},{1,1,1,1,1,1,1,1,3,3,3}}; //倍数
	public final int specialtimesList[] = {3,3,5,7,9,9}; //倍数
	//public final int specialIndexList[] = {-1,0,1,2}; //倍数
	public final int endPointList[] = {1,2,4};//底分
	public final int goleTimesList[] = {1,1,1,1,1,1,1,2,2,3,4};//金币翻倍规则 
	public final int specialGoldTimesList[] = {1,1,5,6,8}; //倍数
	public  SGGameResult(SGRoom<?> room){
		this.room = room;
	}
	
	//计算分数 和庄家比
	@SuppressWarnings("unchecked")
	public void calcByCallBacker(){
 		SGRoomSet<?> set =  (SGRoomSet<?>) this.room.getCurSet();
		int callBacketCardType = 0;
		ArrayList<Byte> callBackerCardList = new ArrayList<Byte>();
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			SGRoomPos<?> setpos = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
			//CommLogD.info("calcByCallBacker setpos.privateCards:%s\n", setpos.privateCards.toString());
			int cardType = SGGameLogic.GetCardType(setpos.privateCards);
			//CommLogD.info(" calcByCallBacker  cardType:%d, setpos.privateCards:%s\n", cardType, setpos.privateCards.toString());
			if(i == set.getBackerPos()){
				callBacketCardType = SGGameLogic.GetCardTypeEx(setpos.privateCards);;
				callBackerCardList = (ArrayList<Byte>) setpos.privateCards.clone();
			}
			set.crawTypeList.set(i, cardType);	
		}
		ArrayList<Integer> tempPointList = (ArrayList<Integer>) set.pointList.clone();
		
		boolean isGold = PrizeType.Gold ==  this.room.getPrizeType() ? true : false;
		
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			if(i == set.getBackerPos()) continue;
			
			SGRoomPos<?> setpos = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
			boolean callbackerWin = false;
			int cardType = SGGameLogic.GetCardTypeEx(setpos.privateCards);;
			if(SGGameLogic.CompareCard(callBackerCardList, setpos.privateCards)){
				callbackerWin = true;
				cardType = callBacketCardType;
			}
			int point = 0;
			if (isGold) {
				point = calcGold(cardType,  i  );
			} else {
				point = calcPoint(cardType,  i  );
			}
			
			if(callbackerWin){
				set.pointList.set(i,  -point);
				set.pointList.set(set.getBackerPos(), set.pointList.get(set.getBackerPos()) + point);
			}else{
				set.pointList.set(i,  point);
				set.pointList.set(set.getBackerPos(), set.pointList.get(set.getBackerPos()) - point);
			}
		}
		
		this.setWinOrLose(set.pointList, tempPointList);
	}
	
	//计算分数 和所有玩家比
	@SuppressWarnings("unchecked")
	public void calcByAll(){
		SGRoomSet<?> set = (SGRoomSet<?>) this.room.getCurSet();

		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			SGRoomPos<?> setpos = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
			int cardType = SGGameLogic.GetCardType(setpos.privateCards);

			set.crawTypeList.set(i, cardType);	
		}
		
		ArrayList<Integer> tempPointList = (ArrayList<Integer>) set.pointList.clone();
		
		boolean isGold = PrizeType.Gold ==  this.room.getPrizeType() ? true : false;
		
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			SGRoomPos<?> setpos_i = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			for (int j = i+1; j < this.room.getMaxPlayerNum(); j++) {
				if(!(boolean) set.playingList.get(j) ) continue;
				if(i == j) continue;
				
				SGRoomPos<?> setpos_j = (SGRoomPos<?>) this.room.getPosMgr().getPos(j);
				boolean isWin = false;
				int  winCardType = SGGameLogic.GetCardTypeEx(setpos_j.privateCards);
				if(SGGameLogic.CompareCard(setpos_i.privateCards, setpos_j.privateCards)){
					isWin = true;
					winCardType = SGGameLogic.GetCardTypeEx(setpos_i.privateCards);
				}
				int point = 0;
				
				if (isGold) {
					point = calcGold(winCardType, isWin ? i : j  );
				} else {
					point = calcPoint(winCardType, isWin ? i : j  );
				}
				
				if(!isWin){
					set.pointList.set(i,  set.pointList.get(i) -point);
					set.pointList.set(j, set.pointList.get(j) + point);
				}else{
					set.pointList.set(i,  set.pointList.get(i) + point);
					set.pointList.set(j, set.pointList.get(j) - point);				
				}
			}
		}
		
		this.setWinOrLose(set.pointList, tempPointList);
	}
	
	//设置输赢
	public void setWinOrLose(ArrayList<Integer> nowPointList, ArrayList<Integer> oldPointList){
		SGRoomSet<?> set = (SGRoomSet<?>) this.room.getCurSet();
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!set.playingList.get(i)) continue;
			SGRoomPos<?> roomPos = (SGRoomPos<?>) this.room.getPosMgr().getPos(i);
			if(nowPointList.get(i) > oldPointList.get(i)){
				roomPos.addWin(1);
			}else if(nowPointList.get(i) == oldPointList.get(i)){
				roomPos.addFlat(1);
			}else if(nowPointList.get(i) < oldPointList.get(i)){
				roomPos.addLose(1);
			}
		}
	}
	
	
	//计算得分
	public int calcGold( int cardType, int pos){
		int total = 0;
		SGRoomSet<?> set = (SGRoomSet<?>) this.room.getCurSet();
		int num = set.getCallbackerNum(set.getBackerPos());
		num = num > 0 ? num : 1;
		total = this.room.getBaseMark() *  num * set.betList.get(pos) * this.getGoldTimes(cardType);
		return total;
	}
	
	//计算得分
	public int calcPoint( int cardType, int pos){
		int total = 0;
		SGRoomSet<?> set = (SGRoomSet<?>) this.room.getCurSet();
		if (this.room.cfg.sign == SG_GameType.SG_TBSG.value()) {
			total = this.getTimes(cardType)*endPointList[this.room.cfg.endPoints];
		} else {
			total = this.getTimes(cardType)*set.betList.get(pos);
		}
		
		if(this.room.cfg.sign == SG_GameType.SG_MPQZ.value()){ 
			int num = set.getCallbackerNum(set.getBackerPos());
			num = num > 0 ? num : 1;
			total = total * num;
		}
		return total;
	}

	
	//获取倍数
	public int getTimes(int cardType){
		int times = 1;
		if(cardType > 10){
			int idx = cardType - SGGameLogic.SG_SINGLESG;
			if(cardType >= SGGameLogic.SG_SINGLESG){//(this.getSpecialCardTypeSelected(this.specialIndexList[idx])){
				times = this.specialtimesList[idx];
			}else{
				int DoubleRules = this.room.cfg.fanbeiguize;
				times = timesList[DoubleRules][10];
			} 
		}else{
			int DoubleRules = this.room.cfg.fanbeiguize;
			times = timesList[DoubleRules][cardType];
		}
		return times;
	}
	
	//获取金币倍数
	public int getGoldTimes(int cardType){
		int times = 1;
		if(cardType >= SGGameLogic.SG_SINGLESG){
			int idx = cardType - SGGameLogic.SG_SINGLESG;
			times = this.specialGoldTimesList[idx];
		}else{
			times = this.goleTimesList[cardType];
		}
		return times;
	}

	//特殊牌型
//	public boolean getSpecialCardTypeSelected(int idx){
////		for(Integer index : this.room.cfg.teshupaixing){
////			if(idx == index) return true;
////		}
////		return false;
//		return 
//	}
}
