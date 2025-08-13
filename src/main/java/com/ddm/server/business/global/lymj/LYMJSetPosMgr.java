package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.SSYSeeState;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayBackMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJCard;

import java.util.ArrayList;
import java.util.List;

public class LYMJSetPosMgr<T> {
	
	private List<LYMJSetPos> posList = new ArrayList<>(); // 0-3位置
	private LYMJRoomSet lRoomSet;
	
	//每局回放记录-临时存储
	@SuppressWarnings("rawtypes")
	private List<PlayBackMsg> playBackMsgs = new ArrayList<PlayBackMsg>();
	


	public int playerNum;

	public LYMJSetPosMgr (LYMJRoomSet lRoomSet) {
		this.lRoomSet = lRoomSet;
		this.playerNum = lRoomSet.room.getPlayerNum();
		
		
		for (LYMJSetPos lSetPos: this.lRoomSet.posDict.values()) {
			posList.add(lSetPos);
		}
	}
	
	/**
	 * 是否有玩家进入双游状态
	 * @return
	 */
	public boolean isAllShuangYou() {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if (lSetPos.isShuangYou || lSetPos.isSanYou) 
					return true;
			}
		}
		return false;
	}
	
	/**
	 * 是否打出金
	 * @return
	 */
	public boolean isAllPosOutJin () {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if(lSetPos.outCardIDs.size() <= 0)
					continue;				
				if (lSetPos.isYouJin2(lSetPos.outCardIDs))
					return true;
			}
		}
		return false;
	}
		
	public LYMJSetPos getLYMJSetPos (int pos) {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if (lSetPos.posID == pos)
					return lSetPos;
			}
		}
		return null;
	}
	
	
	public void checkPrivateCards() {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				int cardSize = lSetPos.privateCards.size();
				if (cardSize >= 13)
					continue;
				cardSize = 13 - cardSize;
				for (int idx = 0;idx < cardSize;idx++) {
					MJCard card = this.lRoomSet.setCard.pop(true);
					if (null == card)
						continue;
					LYMJSetPos setPos = this.lRoomSet.posDict.get(lSetPos.posID);
					setPos.toShouCardBuhua(card);
				}
			}
		}
	}
	
	
	public void clearPublicList () {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				System.out.println("clearPublicList : "+lSetPos.publicCardList.toString() +", lSetPos :"+lSetPos.posID);
			}
		}
	}
	
	/**
	 * 清除抢金列表
	 */
	public void clearQiangJinList () {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if (null != lSetPos.qiangJinCards)
					lSetPos.qiangJinCards.clear();
			}
		}
	}
	
	/**
	 * 获取头牌
	 * @return
	 */
	public MJCard getHandCard () {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if (null != lSetPos.handCard)
					return lSetPos.handCard;
			}
		}
		return null;
	}
	
	
	/**
	 * 设置所有用户摸牌明牌
	 * @return
	 */
	public List<Integer> setAllSSYSee () {
		List<Integer> ssyList = new ArrayList<Integer>();
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				if (lSetPos.getSsySeeState() == SSYSeeState.See)
					ssyList.add(lSetPos.posID);
			}
		}
		return ssyList;
	}
	
//	public List<Integer> checkTingYouQGH (List<Integer> nextPos) {
//		List<Integer> tings = new ArrayList<Integer>();
//		for (int i = 0;i<nextPos.size();i++) {
//			LYMJSetPos lSetPos= getLYMJSetPos(nextPos.get(i));
//			if (null != lSetPos) {
//				if(lSetPos.checkTingYou()) {
//					if (!tings.contains(nextPos.get(i)))
//						tings.add(nextPos.get(i));
//				}
//			}
//		}
//		return tings;
//	}
	
	
	
	/**
	 * 获取所有玩家的牌
	 */
	public List<LYMJSet_Pos> getAllsetPosCard () {
		List<LYMJSet_Pos> setPosList = new ArrayList<LYMJSet_Pos>();
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				setPosList.add(lSetPos.getNotifyP());	
			}
		}
		return setPosList;
	}
	

	/**
	 * 清空所有牌类型状态
	 */
	public void cleanAllOpCard () {
		for (int i = 0; i<playerNum;i++) {
			LYMJSetPos lSetPos= posList.get(i);
			if (null != lSetPos) {
				lSetPos.opType = OpType.Not;	
			}
		}
	}
	
	
	@SuppressWarnings("rawtypes")
	public List<PlayBackMsg> getPlaybackList() {
		return playBackMsgs;
	}

	@SuppressWarnings("rawtypes")
	public void setPlaybackList(List<PlayBackMsg> playBackMsgs) {
		this.playBackMsgs = playBackMsgs;
	}
	
	public void cleanPlaybackList () {
		this.playBackMsgs.clear();
	}
	
	public void addPlaybackList (BaseSendMsg msg) {
		if (PrizeType.Gold.equals(lRoomSet.room.getPrizeType()))
			return;
		if (null != this.playBackMsgs) {
			switch (msg.getOpName()) {
			
			case "SLYMJ_SetStart":
			case "SLYMJ_PosGetCard":
			case "SLYMJ_PosOpCard":
				this.playBackMsgs.add(new PlayBackMsg<LYMJSet_Pos>(msg.getOpName(), msg,getAllsetPosCard()));
				break;
			default:
				this.playBackMsgs.add(new PlayBackMsg<LYMJSet_Pos>(msg.getOpName(), msg,null));
				break;
			}
		}
	}
}
