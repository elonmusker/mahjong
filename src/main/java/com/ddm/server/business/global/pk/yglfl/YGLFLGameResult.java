package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.proto.c2s.cclass.yglfl.YGLFL_define.YGLFL_WANFA;

public class YGLFLGameResult {
	public YGLFLRoom<?> room; //房间
	
	public  YGLFLGameResult(YGLFLRoom<?> room){
		this.room = room;
	}
	
	/**
	 * 结算
	 * */
	public  void resultCalc(){
		if (this.room.isWanFaByType(YGLFL_WANFA.YGLFL_WANFA_JIANGLI2)) {
			this.rewardTwo();
		} else {
			this.rewardThree();
		}
	}
	
	/**
	 * 奖励两家
	 * */
	public void  rewardTwo() {
		int redRootNumber = 0;
		int blueRootNumber = 0;
		YGLFLRoomSet set = (YGLFLRoomSet) this.room.getCurSet();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			if (set.m_redPosList.contains(i)) {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					redRootNumber  += tempRoomtNumber*2;
				} else {
					redRootNumber  += tempRoomtNumber;
				}
			} else {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					blueRootNumber  += tempRoomtNumber*2;
				} else {
					blueRootNumber  += tempRoomtNumber;
				}
			}
		}
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			int rootNumber = 0;
			if (set.m_redPosList.contains(i)) {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					rootNumber  = tempRoomtNumber*2*3 - blueRootNumber - this.getOtherRootNumberInRewardTwo(i);
				} else {
					rootNumber  = tempRoomtNumber*2 - blueRootNumber - this.getOtherRootNumberInRewardTwo(i);
				}
			} else {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					rootNumber  = tempRoomtNumber*2*3 - redRootNumber - this.getOtherRootNumberInRewardTwo(i);
				} else {
					rootNumber  = tempRoomtNumber*2 - redRootNumber - this.getOtherRootNumberInRewardTwo(i);
				}
			}
			set.m_rewardPointList.set(i, rootNumber);
		}
	}
	
	/**
	 * 奖励三家
	 * */
	public void  rewardThree() {
		int redRootNumber = 0;
		int blueRootNumber = 0;
		YGLFLRoomSet set = (YGLFLRoomSet) this.room.getCurSet();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			if (set.m_redPosList.contains(i)) {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					redRootNumber  += tempRoomtNumber*2;
				} else {
					redRootNumber  += tempRoomtNumber;
				}
			} else {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					blueRootNumber  += tempRoomtNumber*2;
				} else {
					blueRootNumber  += tempRoomtNumber;
				}
			}
		}
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			int rootNumber = 0;
			if (set.m_redPosList.contains(i)) {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					rootNumber  = tempRoomtNumber*2*3 - blueRootNumber - this.getOtherRootNumberInRewardThree(i);
				} else {
					rootNumber  = tempRoomtNumber*3 - blueRootNumber - this.getOtherRootNumberInRewardThree(i);
				}
			} else {
				if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
					rootNumber  = tempRoomtNumber*2*3 - redRootNumber - this.getOtherRootNumberInRewardThree(i);
				} else {
					rootNumber  = tempRoomtNumber*3 - redRootNumber - this.getOtherRootNumberInRewardThree(i);
				}
			}
			set.m_rewardPointList.set(i, rootNumber);
		}
	}
	
	/**
	 * 根据位置获取同方的另一家的根数
	 * */
	public int getOtherRootNumberInRewardTwo(int pos) {
		int num = 0;
		YGLFLRoomSet set = (YGLFLRoomSet) this.room.getCurSet();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (pos == i) {
				continue;
			}
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			if (set.m_redPosList.contains(pos) && set.m_redPosList.contains(i)) {
				if (set.m_rootNumberList.get(i) > YGLFLRoomSet.CHONGGUAN) {
					num = tempRoomtNumber*2;
				} else {
					num = 0;
				}
				return num;
			} else if (!set.m_redPosList.contains(pos) && !set.m_redPosList.contains(i)){
				if (set.m_rootNumberList.get(i) > YGLFLRoomSet.CHONGGUAN) {
					num = tempRoomtNumber*2;
				} else {
					num = 0;
				}
				return num;
			}
		}
		return num;
	}
	
	/**
	 * 根据位置获取同方的另一家的根数
	 * */
	public int getOtherRootNumberInRewardThree(int pos) {
		int num = 0;
		YGLFLRoomSet set = (YGLFLRoomSet) this.room.getCurSet();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (pos == i) {
				continue;
			}
			int tempRoomtNumber = set.m_rootNumberList.get(i);
			if (set.m_redPosList.contains(pos) && set.m_redPosList.contains(i)) {
				if (set.m_rootNumberList.get(i) > YGLFLRoomSet.CHONGGUAN) {
					num = tempRoomtNumber*2;
				} else {
					num = tempRoomtNumber;
				}
				return num;
			} else if (!set.m_redPosList.contains(pos) && !set.m_redPosList.contains(i)){
				if (set.m_rootNumberList.get(i) > YGLFLRoomSet.CHONGGUAN) {
					num = tempRoomtNumber*2;
				} else {
					num = tempRoomtNumber;
				}
				return num;
			}
		}
		return num;
	}
}
