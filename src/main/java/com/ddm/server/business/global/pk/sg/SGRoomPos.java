package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.sg.SGRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.sg.SG_define.SG_GameStatus;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SGRoomPos<T> extends RoomPosDelegateAbstract<T>{

	public 		ArrayList<Byte>  	privateCards = new ArrayList<>(); // 手牌
	private  	int  				m_nWin  = 0 ; // 赢场数
	private  	int    				m_nLose = 0; // 输场数
	private  	int 				m_nFlat = 0; // 平场数
	private  	ArrayList<Boolean> 	m_TuiZhuList;//上一句是否推注
	
	public SGRoomPos(int posID, RoomDelegateAbstract<?> room){ 
		super(posID, room);
		m_TuiZhuList = new ArrayList<Boolean>(Collections.nCopies(room.getCount(), false));
	}

	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void init(List<Byte> cards) {
		this.privateCards = new ArrayList<>(cards);
	}

	/**
	 * 作弊初始化
	 * 暂时没用到。。。先留着
	 * @param privateCards
	 * @param publicCards
	 * @param handCard
	 */
	public void init(List<Byte> cards, List<List<Integer>> publicCards, int handCard) {
		this.privateCards = new ArrayList<>(cards);
	}
	
	
	/**
	 * 获取牌组信息
	 * @return
	 */
	public ArrayList<Byte> getNotifyCard(long pid) {
		boolean isSelf = pid == this.pid;
		
		SGRoomSet<?> roomSet = (SGRoomSet<?>) this.room.getCurSet();
		if (null != roomSet && roomSet.getStatus() == SG_GameStatus.SG_GAME_STATUS_RESULT) {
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
	
	
	public SGRoom_PosEnd calcPosEnd(){
		SGRoomSet<?> set = (SGRoomSet<?>) this.room.getCurSet();
		this.point += (int) set.pointList.get(this.posID);
		
		SGRoom_PosEnd posEnd =  new SGRoom_PosEnd();
		posEnd.addBet = (int) set.betList.get(this.posID);
		posEnd.cardList = this.privateCards;
		posEnd.point = (int) set.pointList.get(this.posID);
		posEnd.pos = this.posID;
		posEnd.pid = this.pid;
		posEnd.isPlaying = set.playingList.get(this.posID);
		posEnd.isCallBacker = set.getBackerPos() == this.posID ? true : false;
		if(posEnd.isCallBacker) posEnd.callBackerNum = set.getCallbackerNum(this.posID) ;
		posEnd.crawType = (int) set.crawTypeList.get(this.posID);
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
//		SGCard_Recoed sRecoed = new SGCard_Recoed();
//		
//		SGRoomSet<?> set  = (SGRoomSet<?>) this.room.getCurSet();
//		
//		int point = (int)set.pointList.get(posID);
//
//		sRecoed.setCardList(privateCards);
//		sRecoed.setCardType((int)set.crawTypeList.get(posID));
//		sRecoed.setPoint(point);
//		
//		ret.gameType = GameType.SG.value();
//		ret.setEnd = TimeUtil.getStringDate();
//		ret.point = point;
//
//		
//		GameJson<SGCard_Recoed> gameJson = new GameJson<SGCard_Recoed>(sRecoed);
//		ret.gameJson = gameJson.toJson(SGCard_Recoed.class);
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
	 * @return m_bTuiZhu
	 */
	public boolean isTuiZhu(int curID) {
		boolean flag = false;
		if (curID < this.m_TuiZhuList.size() && curID >= 0) {
			flag = this.m_TuiZhuList.get(curID);
		}
		return flag;
	}

	/**
	 * @param m_bTuiZhu 要设置的 m_bTuiZhu
	 */
	public void setTuiZhu( int pos, boolean bTuiZhu) {
		this.m_TuiZhuList.set(pos, bTuiZhu);
	}

	
}
