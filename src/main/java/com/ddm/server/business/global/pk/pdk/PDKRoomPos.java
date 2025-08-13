package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_PosEnd;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

import java.util.ArrayList;
import java.util.List;

public class PDKRoomPos<T> extends RoomPosDelegateAbstract<T>{

	public 		ArrayList<Byte>  	privateCards = new ArrayList<>(); // 手牌
	public 		ArrayList<Byte>  	backupsCards = new ArrayList<>(); // 手牌
	private  	int  				m_nWin  = 0 ; // 赢场数
	private  	int    				m_nLose = 0; // 输场数
	private  	int 				m_nFlat = 0; // 平场数
	
	public PDKRoomPos(int posID, RoomDelegateAbstract<?> room){ 
		super(posID, room);
	}

	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void init(List<Byte> cards) {
		this.privateCards = new ArrayList<>(cards);
		this.backupsCards = new ArrayList<>(cards);
	}
	
	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void addCard(Byte card) {
		this.privateCards.add(card);
		this.backupsCards.add(card);
	}
	
//
//	/**
//	 * 作弊初始化
//	 * 暂时没用到。。。先留着
//	 * @param privateCards
//	 * @param publicCards
//	 * @param handCard
//	 */
//	public void init(List<Byte> cards, List<List<Integer>> publicCards, int handCard) {
//		this.privateCards = new ArrayList<>(cards);
//		this.backupsCards = new ArrayList<>(cards);
//	}
	
	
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
	
	
	public PDKRoom_PosEnd calcPosEnd(){
		PDKRoomSet set = (PDKRoomSet) this.room.getCurSet();
		this.point += (int) set.pointList.get(this.posID);
		
		PDKRoom_PosEnd posEnd =  new PDKRoom_PosEnd();
		posEnd.addDouble = (int) set.getAddDoubleNum(this.posID);
		posEnd.point = (int) set.pointList.get(this.posID);
		posEnd.pos = this.posID;
		posEnd.pid = this.pid;
		for (ArrayList<Integer> sizeList : set.surplusCardRecordList) {
			posEnd.surplusCardList.add(sizeList.get(this.posID));
		}
		return posEnd;
	}
	
//	/**
//	 * 房间记录结束
//	 * @return
//	 */
//	public Room_RecordPosEnd getRecordPosEnd() {
//		Room_RecordPosEnd ret = new Room_RecordPosEnd();
//		GameRecordBO sssBO = new GameRecordBO();
//		
//		ret.pid = this.pid; // 玩家ID
//		ret.setID = this.room.getCurSetID();//玩家局数
//		ret.roomID = this.room.getRoomID();//房间ID
//		
//		PDKCard_Recoed sRecoed = new PDKCard_Recoed();
//		
//		PDKRoomSet set  = (PDKRoomSet) this.room.getCurSet();
//		
//		int point = (int)set.pointList.get(posID);
//
//		sRecoed.setCardList(privateCards);
//		sRecoed.setPoint(point);
//		
//		ret.gameType = GameType.PDK.value();
//		ret.setEnd = TimeUtil.getStringDate();
//		ret.point = point;
//
//		
//		GameJson<PDKCard_Recoed> gameJson = new GameJson<PDKCard_Recoed>(sRecoed);
//		ret.gameJson = gameJson.toJson(PDKCard_Recoed.class);
//		sssBO.setRoomRecordPosEnd(ret);
//		sssBO.insert_sync();
//		
//		return ret;
//	}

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

	/**
	 * @return backupsCards
	 */
	public ArrayList<Byte> getBackupsCards() {
		return backupsCards;
	}
}
