package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class PDKGameResult {
	public PDKRoom<?> room; //房间
	
	
	public  PDKGameResult(PDKRoom<?> room){
		this.room = room;
	}
	
	/**
	 * 结算
	 * */
	public  void resultCalc(){
		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
		int winPos = -1;
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(set.resultCalcList.get(i)) continue;
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			if ( roomPos.privateCards.size() <= 0 ) {
				winPos = i;
				break;
			} 
		}
		
		if(winPos == -1) return;
		set.resultCalcList.set(winPos, true);
		if (this.room.getConfigMgr().getJiPaiFen() == this.room.cfg.resultCalc) {
			this.onJiPaiFenCalc(winPos);
		} else if (this.room.getConfigMgr().getGuDingFen() == this.room.cfg.resultCalc){
			this.onGuDingFenCalc(winPos);
		}else if (this.room.getConfigMgr().getPaiDuoTongShu() == this.room.cfg.resultCalc){
			this.onPaiDuoTongShuCalc(winPos);
		}
	}
	
	
	/**
	 * 记牌分
	 * */
	public  void onJiPaiFenCalc(int pos){
		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
		int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
		int robCloseAddDouble = this.room.getConfigMgr().getRobCloseAddDouble();
		int winTimer = Math.max(1, set.getAddDoubleNum(pos));
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(i == pos) continue;
			if(set.resultCalcList.get(i)) continue;
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			int num = Math.max(1, set.getAddDoubleNum(i)) * winTimer * Math.max(1, set.getRoomDouble(pos));
			
			if (!set.isRobCloseCalc()) {
				if (i == set.getFirstOpPos() && set.surplusCardList.get(i) == set.getFirstOpNum()) {
					num *= robCloseAddDouble;
				} else if(set.surplusCardList.get(i) == cardNum){
					num *= robCloseAddDouble;
				}
			}
			
			if (this.room.cfg.maxAddDouble > 0) {
				num = Math.min(this.room.getConfigMgr().getMaxAddDoubleList().get(this.room.cfg.maxAddDouble), num);
			}
			num *=  roomPos.privateCards.size() ;
			
			set.pointList.set(pos, set.pointList.get(pos) + num);
			set.pointList.set(i, set.pointList.get(i) - num);
		}
	}
	
	
	/**
	 * 固定分
	 * */
	public void onGuDingFenCalc(int pos){
		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
		int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
		int robCloseAddDouble = this.room.getConfigMgr().getRobCloseAddDouble();
		ArrayList<Integer> doubleList = this.getLoseList(pos);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(i == pos) continue;
			int num =  Math.max(1, set.getAddDoubleNum(pos));
			int addDoubleI = Math.max(1, set.getAddDoubleNum(i));
			num *= addDoubleI  * Math.max(1, set.getRoomDouble(pos));
			
			if (!set.isRobCloseCalc()) {
				if (i == set.getFirstOpPos() && set.surplusCardList.get(i) == set.getFirstOpNum()) {
					num *= robCloseAddDouble;
				} else if(set.surplusCardList.get(i) == cardNum){
					num *= robCloseAddDouble;
				}
			}
			
			if (this.room.cfg.maxAddDouble > 0) {
				num = Math.min(this.room.getConfigMgr().getMaxAddDoubleList().get(this.room.cfg.maxAddDouble), num);
			}
			num *=   doubleList.get(i) ;
			
			set.pointList.set(pos, set.pointList.get(pos) + num);
			set.pointList.set(i, set.pointList.get(i) - num);
		}
	}
	
	/**
	 * 牌多通输
	 * */
	public  void onPaiDuoTongShuCalc(int pos){
		this.onJiPaiFenCalc(pos);
		
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_XUEZHANDAODI)) return;
		
		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(i == pos ) continue;
			if(set.resultCalcList.get(i)) continue;
			PDKRoomPos<?> roomPosI = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			for (int j = i; j < this.room.getPlayerNum(); j++) {
				if(i == j) continue;
				if(j == pos) continue;
				if(set.resultCalcList.get(j)) continue;
				int num = Math.max(1, set.getAddDoubleNum(i));
				PDKRoomPos<?> roomPosJ = (PDKRoomPos<?>) this.room.getPosMgr().getPos(j);
				boolean isWin = roomPosI.privateCards.size() - roomPosJ.privateCards.size() >= 0 ? false : true;
				num *= Math.max(1, set.getAddDoubleNum(j)) * Math.max(1, set.getRoomDouble(pos));
				
				if (this.room.cfg.maxAddDouble > 0) {
					num = Math.min(this.room.getConfigMgr().getMaxAddDoubleList().get(this.room.cfg.maxAddDouble), num);
				}
				num *=   Math.abs( roomPosI.privateCards.size() - roomPosJ.privateCards.size() ) ;
				
				set.pointList.set(j, set.pointList.get(j) + num * (isWin ? -1 : 1));
				set.pointList.set(i, set.pointList.get(i) + num * (isWin ? 1 : -1));
			}
		}
	}
	
	
	/*
	 * 获取输家排序
	 * **/
	public ArrayList<Integer> getLoseList(int winPos){
		int playerNum = this.room.getPlayerNum();
		ArrayList<Integer> list = new ArrayList<Integer>(Collections.nCopies(playerNum, 0));
		ArrayList<Victory> cardList = new ArrayList<Victory>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(i == winPos) continue;
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			cardList.add(new Victory(i, roomPos.privateCards.size()));
		}
		cardList.sort(sorter);
		for (int i = 1; i <= cardList.size(); ) {
			Victory victory  = cardList.get(i-1);
			if(null != victory){
				int count = this.getSameCardNum(cardList, victory.getNum());
				for (int j = 0; j < count; j++) {
					Victory vic = cardList.get(i-1+j);
					if(null != vic)
						list.set(vic.getPos(), this.getTimesByLoseNum(i+count-1));
				}
				i += count;
			}else{
				++i;
			}
		}
		return list;
	}
	
	/*
	 * 排序 大到小
	 */
	public  Comparator<Victory> sorter = (left, right) -> {
		return  left.getNum() -  right.getNum();
	};
	
	/*
	 * 获取剩余牌相同玩家个数
	 * **/
	public int getSameCardNum(ArrayList<Victory> cardList, int sameCardNum){
		int count = 0;
		for (Victory victory : cardList) {
			if (null != victory) {
				if (sameCardNum == victory.getNum()) {
					count++;
				}
			}
		}
		return count ;
	}
	
	/*
	 * 计算分数
	 * **/
//	public int calcPoint(int pos, int size){
//		int point = 0;
//		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
//		int num = Math.max(1, set.getAddDoubleNum(pos));
//		//point = size * this.getSurplusNum(size) * num * set.getRoomDouble();
//		point = size  * num * set.getRoomDouble();
//		return point;
//	}
	
//	/*
//	 *根据牌数计算倍数 
//	 * **/
//	public int getSurplusNum(int size){
//		int num = 1;
//		int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
//		if (size == cardNum) {
//			num = 4;
//		} else if(size < cardNum &&  size >= cardNum*3/4){
//			num = 3;
//		}else if(size < cardNum*3/4 &&  size >= cardNum/2){
//			num = 2;
//		}
//		return num;
//	}
	
	/*
	 * 根据输家排位获取倍数
	 * */
	public int  getTimesByLoseNum(int num) {
		int time = 1;
		switch (num) {
		case 1:
			time = 1;
			break;
		case 2:
			time = 2;
			break;
		case 3:
			time = 3;
			break;
		default:
			time = 1;
			break;
		}
		return time;
	}
}
