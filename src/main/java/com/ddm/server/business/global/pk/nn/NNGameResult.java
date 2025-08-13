package com.ddm.server.business.global.pk.nn;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.nn.NN_define.NN_GameType;

import java.util.ArrayList;


public class NNGameResult {
	public NNRoom<?> room; //房间
	
	public final int timesList[][] = {{1,1,1,1,1,1,1,2,2,3,4},{1,1,1,1,1,1,1,1,2,2,3}}; //倍数
	public final int specialtimesList[] = {1,1,5,6,8}; //倍数
	public final int specialIndexList[] = {-1,-1,0,1,2}; //倍数
	public final int endPointList[] = {1,2,4};//底分
	public final int goleTimesList[] = {1,1,1,1,1,1,1,2,2,3,4};//金币翻倍规则 
	public final int specialGoldTimesList[] = {1,1,5,6,8}; //倍数
	public  NNGameResult(NNRoom<?> room){
		this.room = room;
	}
	
	//计算分数 和庄家比
	@SuppressWarnings("unchecked")
	public void calcByCallBacker(){
 		NNRoomSet<?> set =  (NNRoomSet<?>) this.room.getCurSet();
		int callBacketCardType = 0;
		ArrayList<Byte> callBackerCardList = new ArrayList<Byte>();
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			NNRoomPos<?> setpos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
//			CommLogD.info("calcByCallBacker setpos.privateCards:%s\n", setpos.privateCards.toString());
			int cardType = NNGameLogic.GetCardType(setpos.privateCards);
//			CommLogD.info(" calcByCallBacker  cardType:%d, setpos.privateCards:%s\n", cardType, setpos.privateCards.toString());
			if(i == set.getBackerPos()){
				callBacketCardType = cardType;
				callBackerCardList = (ArrayList<Byte>) setpos.privateCards.clone();
			}
			set.crawTypeList.set(i, cardType);	
		}
		ArrayList<Integer> tempPointList = (ArrayList<Integer>) set.pointList.clone();
		
		boolean isGold = PrizeType.Gold ==  this.room.getPrizeType() ? true : false;
		
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			if(i == set.getBackerPos()) continue;
			
			NNRoomPos<?> setpos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			boolean callbackerWin = false;
			int cardType = set.crawTypeList.get(i);
			if(NNGameLogic.CompareCard(callBackerCardList, setpos.privateCards)){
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
		NNRoomSet<?> set = (NNRoomSet<?>) this.room.getCurSet();

		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			NNRoomPos<?> setpos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			int cardType = NNGameLogic.GetCardType(setpos.privateCards);

			set.crawTypeList.set(i, cardType);	
		}
		
		ArrayList<Integer> tempPointList = (ArrayList<Integer>) set.pointList.clone();
		
		boolean isGold = PrizeType.Gold ==  this.room.getPrizeType() ? true : false;
		
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!(boolean) set.playingList.get(i) ) continue;
			NNRoomPos<?> setpos_i = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			for (int j = i+1; j < this.room.getMaxPlayerNum(); j++) {
				if(!(boolean) set.playingList.get(j) ) continue;
				if(i == j) continue;
				
				NNRoomPos<?> setpos_j = (NNRoomPos<?>) this.room.getPosMgr().getPos(j);
				boolean isWin = false;
				int  winCardType = set.crawTypeList.get(j); 
				if(NNGameLogic.CompareCard(setpos_i.privateCards, setpos_j.privateCards)){
					isWin = true;
					winCardType = set.crawTypeList.get(i);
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
		NNRoomSet<?> set = (NNRoomSet<?>) this.room.getCurSet();
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(!set.playingList.get(i)) continue;
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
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
		NNRoomSet<?> set = (NNRoomSet<?>) this.room.getCurSet();
		int num = set.getCallbackerNum(set.getBackerPos());
		num = num > 0 ? num : 1;
		total = this.room.getBaseMark() *  num * set.betList.get(pos) * this.getGoldTimes(cardType);
		return total;
	}
	
	//计算得分
	public int calcPoint( int cardType, int pos){
		int total = 0;
		NNRoomSet<?> set = (NNRoomSet<?>) this.room.getCurSet();
		if (this.room.cfg.sign == NN_GameType.NN_TBNN.value()) {
			total = this.getTimes(cardType)*endPointList[this.room.cfg.endPoints];
		} else {
			total = this.getTimes(cardType)*set.betList.get(pos);
		}
		
		if(this.room.cfg.sign == NN_GameType.NN_MPQZ.value()){ 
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
			int idx = cardType - NNGameLogic.OX_THREE_SAME;
			if(this.getSpecialCardTypeSelected(this.specialIndexList[idx])){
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
		if(cardType > 10){
			int idx = cardType - NNGameLogic.OX_THREE_SAME;
			times = this.specialGoldTimesList[idx];
		}else{
			times = this.goleTimesList[cardType];
		}
		return times;
	}

	//特殊牌型
	public boolean getSpecialCardTypeSelected(int idx){
		for(Integer index : this.room.cfg.teshupaixing){
			if(idx == index) return true;
		}
		return false;
	}
}
