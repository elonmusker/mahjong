package com.ddm.server.business.global.room.delegate;

import com.ddm.common.proto.c2s.cclass.Room_Dissolve;
import com.ddm.common.server.common.utils.CommTime;

import java.util.ArrayList;
import java.util.List;
/*
 * 解散房间
 * @author whx
 * **/
public class DissolveRoom {
	public static final int WaitSec = 120;
	public int startSec = 0;
	public int createPos = 0;
	protected List<Integer> posAgreeList = new ArrayList<>(); // 0未表态 1支持 2拒绝
	public int playerNum;

	public DissolveRoom(int createPos, int playerNum) {
		this.playerNum = playerNum;
		this.createPos = createPos;
		this.startSec = CommTime.nowSecond();
		for (int i = 0; i < playerNum; i++) {
			posAgreeList.add(0);
		}
		posAgreeList.set(createPos, 1);
	}

	public boolean deal(int pos, boolean agreeD) {
		if (posAgreeList.get(pos) != 0) {
			return false;
		}
		posAgreeList.set(pos, agreeD ? 1 : 2);
		return true;
	}

	// 是否1个人拒绝
	public boolean isRefused() {
		return posAgreeList.contains(2);
	}

	// 是否3个人同意
	public boolean isDelayAllAgree() {
		int agreeCnt = 0;
		boolean agreeDissolve = false;
		for (int i = 0; i < playerNum; i++) {
			if (posAgreeList.get(i) == 1)
				agreeCnt += 1;
		}
		if (playerNum > 2 && agreeCnt >=  Math.ceil((playerNum + 1)/2.0))
			agreeDissolve = true;
		else
			agreeDissolve = agreeCnt >= playerNum;
		return agreeDissolve;
	}
	
	
	// 是否3个人同意
	public boolean isAllAgree() {
		int agreeCnt = 0;
		boolean agreeDissolve = false;
		for (int i = 0; i < playerNum; i++) {
			if (posAgreeList.get(i) == 1)
				agreeCnt += 1;
		}
		agreeDissolve = agreeCnt >= playerNum;
		return agreeDissolve;
	}

	
	//玩的人数一般同意就解散
//	public boolean isAllAgreeEx(int playingCount) {
//		int agreeCnt = 0;
//		boolean agreeDissolve = false;
//		for (int i = 0; i < playerNum; i++) {
//			if (posAgreeList.get(i) == 1)
//				agreeCnt += 1;
//		}
//		if (playingCount > 2 && agreeCnt >=  Math.ceil((playingCount + 1)/2.0))
//			agreeDissolve = true;
//		else
//			agreeDissolve = agreeCnt >= playingCount;
//		return agreeDissolve;
//	}
	

	// 是否已超时
	public boolean isDelay(int curSec) {
		boolean isDelay = curSec >= this.startSec + WaitSec;
		if(isDelay) {
			isDelay = isDelayAllAgree();
		}
		return isDelay;
	}

	
	// 是否已超时
	public boolean isDelay() {
		boolean isDelay = CommTime.nowSecond() >= this.startSec + WaitSec;
		return isDelay;
	}

	
	// 结束时间
	public int getEndSec() {
		return this.startSec + WaitSec;
	}

	// 剩余时间
	public int getLeftSec() {
		return Math.max(0, this.startSec + WaitSec - CommTime.nowSecond());
	}

	public Room_Dissolve getNotify() {
		Room_Dissolve ret = new Room_Dissolve();
		ret.createPos = createPos;
		ret.posAgreeList = posAgreeList;
		ret.endSec = this.getEndSec();
		return ret;
	}

	/**
	 * @return posAgreeList
	 */
	public List<Integer> getPosAgreeList() {
		return posAgreeList;
	}
}
