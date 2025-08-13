package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoomSet_Pos;
import com.ddm.common.proto.c2s.iclass.SBase_PosUpdate;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.pk.nn.NNRoom;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.Robot;
import com.ddm.server.business.player.Robot.RobotMgr;

import java.util.ArrayList;
import java.util.List;

public class ZJHRoomPos<T> extends RoomPosDelegateAbstract<T>{

	public 		ArrayList<Byte>  	privateCards = new ArrayList<>(); // 手牌
	private  	int  				m_nWin  = 0 ; // 赢场数
	private  	int    				m_nLose = 0; // 输场数
	private  	int 				m_nFlat = 0; // 平场数
	public 		int 				m_gold = 0;//金币
	
	public ZJHRoomPos(int posID, RoomDelegateAbstract<?> room){ 
		super(posID, room);
	}

	public boolean seat(long pid) {
		if (this.pid != 0)
			return false;
		this.pid = pid;

		if (pid < RobotMgr.getInstance().limitID && RobotMgr.getInstance().isRobot((int) pid)) {
			this.isRobot = true;
		}
		int custom = 0;
		if(this.room.getGameType() == GameType.NN){
			NNRoom<?> nnRoom = (NNRoom<?>) this.room;
			custom = nnRoom.cfg.sign;
		}
		
		
		ZJHRoom<?> zjhRoom = (ZJHRoom<?>) this.room;
		if(PrizeType.Gold == this.room.getPrizeType()){
			this.setGold();
			ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
			this.room.notify2All(SBase_PosUpdate.make(this.room.getRoomID(), posID, getNotify_PosInfo(), this.room.getGameType(), custom));
			return true;
		}
		if(PrizeType.Gold != this.room.getPrizeType() && zjhRoom.cfg.difen <= 0){ 
			this.room.notify2All(SBase_PosUpdate.make(this.room.getRoomID(), posID, getNotify_PosInfo(), this.room.getGameType(), custom));
			ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
			return true;
		}
		ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
		this.point = zjhRoom.getConfigMgr().getEndPointList().get( zjhRoom.cfg.difen);
		this.room.notify2All(SBase_PosUpdate.make(this.room.getRoomID(), posID, getNotify_PosInfo(), this.room.getGameType(), custom));		
		return true;
	}
	
	/*
	 * 设置默认值 - 金币
	 * */
	public void setGold(){
		if(PrizeType.Gold != this.room.getPrizeType()) return;
		if (this.pid < RobotMgr.getInstance().limitID && this.pid != 0) {
			Robot rb = RobotMgr.getInstance().getRobot((int) pid);
			if (null != rb) {
				this.m_gold = rb.getGold();
			}
		} else {
			Player player = PlayerMgr.getInstance().getPlayer(this.pid);
			if (null != player) {
				this.m_gold = player.getPlayerBO().getGold();
			}
		}
		this.point = this.m_gold;
	}
	
	/*
	 * 设置默认值 - 金币
	 * */
	public void subGold(){
		if(PrizeType.Gold != this.room.getPrizeType()) return;
		this.point -= this.m_gold;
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
		this.privateCards = new ArrayList<Byte>(cards);
	}
	
	
	/**
	 * 获取牌组信息
	 * @return
	 */
	public ArrayList<Byte> getNotifyCard(long pid) {
		boolean isSelf = pid == this.pid;
		
		ZJHRoomSet roomSet = (ZJHRoomSet) this.room.getCurSet();
		if (null != roomSet && roomSet.state == SetState.End) {
			isSelf = true;
		}
		
		ArrayList<Byte> sArrayList = new ArrayList<Byte>();
		// 是自己
		int length = privateCards.size();
		for (int i = 0; i < length; i++) {
//			sArrayList.add(isSelf ? privateCards.get(i) : 0x00);
			sArrayList.add(isSelf ? privateCards.get(i) : (byte)0x00);
		}
		return sArrayList;
	}
	
	
	
	//结算
	public ZJHRoomSet_Pos calcPosEnd(){
		ZJHRoomSet set = (ZJHRoomSet) this.room.getCurSet();
		this.point += (int) set.addScoreList.get(this.posID);
		return set.getPosInfo(this.posID, this.pid);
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
//		ZJHCard_Recoed sRecoed = new ZJHCard_Recoed();
//		
//		ZJHRoomSet set  = (ZJHRoomSet) this.room.getCurSet();
//		
//		int point = (int)set.addScoreList.get(posID);
//
//		sRecoed.setCardList(privateCards);
//		sRecoed.setCardType((int)set.cardTypeList.get(posID));
//		sRecoed.setPoint(point);
//		
//		ret.gameType = GameType.ZJH.value();
//		ret.setEnd = TimeUtil.getStringDate();
//		ret.point = point;
//
//		
//		GameJson<ZJHCard_Recoed> gameJson = new GameJson<ZJHCard_Recoed>(sRecoed);
//		ret.gameJson = gameJson.toJson(ZJHCard_Recoed.class);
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
}
