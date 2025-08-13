package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_PosEnd;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

import java.util.ArrayList;
import java.util.List;

public class YGLFLRoomPos<T> extends RoomPosDelegateAbstract<T>{

	public 		ArrayList<Byte>  	privateCards = new ArrayList<>(); // 手牌
	private  	int  				m_nWin  = 0 ; // 赢场数
	private  	int    				m_nLose = 0; // 输场数
	private  	int 				m_nFlat = 0; // 平场数
	private 	int 				m_nChongGuan = 0;//冲关次数
	
	public YGLFLRoomPos(int posID, RoomDelegateAbstract<?> room){ 
		super(posID, room);
	}

	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void init(List<Byte> cards) {
		this.privateCards = new ArrayList<>(cards);
	}
	
	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void addCard(Byte card) {
		this.privateCards.add(card);
	}
	

	/**
	 * 获取牌组信息
	 * @return
	 */
	public ArrayList<Byte> getNotifyCard(long pid, boolean isOpenCard) {
		boolean isSelf = pid == this.pid;
		if (isOpenCard) {
			isSelf = true;
		}
		ArrayList<Byte> sArrayList = new ArrayList<Byte>();
		// 是自己
		int length = privateCards.size();
		for (int i = 0; i < length; i++) {
			//sArrayList.add(isSelf ? privateCards.get(i) : 0x00);
			sArrayList.add(isSelf ? privateCards.get(i) : (byte)0x00);
		}
		return sArrayList;
	}
	
	
	/**
	 * 删除牌组信息
	 * @return
	 */
	public boolean deleteCard(ArrayList<Byte> cradList) {
		for (Byte byte1 : cradList) {
			boolean flag =  this.privateCards.remove((Byte)byte1);
			if (!flag) {
				return false;
			}
		}
		return true;
	}
	
	//获取牌的位置
	public boolean checkCard(Byte card){
		return BasePockerLogic.getCardCount(privateCards, card, false) > 0;
	}
	
	//获取牌的位置
	public boolean checkCardHasFocus(Byte card){
		return BasePockerLogic.getCardCount(privateCards, card, false) > 0;
	}
	
	
	public YGLFLRoom_PosEnd calcPosEnd(){
		YGLFLRoomSet set = (YGLFLRoomSet) this.room.getCurSet();
		this.point += (int) set.pointList.get(this.posID);
		
		YGLFLRoom_PosEnd posEnd =  new YGLFLRoom_PosEnd();
		posEnd.baseScore = set.m_basePointList.get(this.posID);
		posEnd.point = (int) set.pointList.get(this.posID);
		posEnd.pos = this.posID;
		posEnd.pid = this.pid;
		posEnd.rootNumber = set.m_rootNumberList.get(this.posID);
		posEnd.rewardScore = set.m_rewardPointList.get(this.posID);
		posEnd.isRed = set.m_redPosList.contains(this.posID);
		
		return posEnd;
	}
	
	/**
	 * @return privateCards
	 */
	public ArrayList<Byte> getPrivateCards() {
		return privateCards;
	}

	/**
	 * @return m_nWin
	 */
	public int getWin() {
		return m_nWin;
	}

	/**
	 * @param m_nWin 要设置的 m_nWin
	 */
	public void addWin(int nWin) {
		this.m_nWin += nWin;
	}

	/**
	 * @return m_nLose
	 */
	public int getLose() {
		return m_nLose;
	}

	/**
	 * @param m_nLose 要设置的 m_nLose
	 */
	public void addLose(int nLose) {
		this.m_nLose += nLose;
	}

	/**
	 * @return m_nFlat
	 */
	public int getFlat() {
		return m_nFlat;
	}

	/**
	 * @param m_nFlat 要设置的 m_nFlat
	 */
	public void addFlat(int nFlat) {
		this.m_nFlat += nFlat;
	}

	public int getChongGuan() {
		return m_nChongGuan;
	}

	public void addChongGuan(int m_nChongGuan) {
		this.m_nChongGuan += m_nChongGuan;
	}
}
