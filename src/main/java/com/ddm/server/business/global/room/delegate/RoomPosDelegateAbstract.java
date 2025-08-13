package com.ddm.server.business.global.room.delegate;


import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.RoomPlayerPos;
import com.ddm.common.proto.c2s.iclass.*;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.pk.nn.NNRoom;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.Robot;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.PlayerBO;

/**
 * 房间内每个位置信息
 * 
 * @author zaf
 *
 */
public abstract class RoomPosDelegateAbstract<T> {

	public 		int 					posID = 0; // 0-3->1-4号位置
	public 		long 					pid = 0;// 玩家ID
	public 		RoomDelegateAbstract<?> room = null; // 父节点

	public 		boolean 				isReady = false; // 是否已经准备好，全部准备好，才能开始进行第一轮游戏
	protected 	boolean 				isGameReady = false; // 是否已经准备好，继续游戏
	public 		boolean 				isLostConnect = false;// 是否掉线
	private 	long 					latelyOutCardTime = 0;// 最近出手的时间
	public 		int 					point = 0; // 积分
	protected 	boolean 				isTrusteeship = false;// 是否托管
	private 	boolean 				isDissolveRoom = false;// 是否接受
	protected 	boolean 				isRobot = false;// 是否机器人
	
	private 	boolean 				m_bPlayTheGame = false;//是否玩过这个游戏
	
	private T Results;

	
	public T getResults() {
		return Results;
	}

	public void setResults(T results) {
		Results = results;
	}

	public RoomPosDelegateAbstract(int posID, RoomDelegateAbstract<?> room) {
		this.posID = posID;
		this.room = room;
	}

	public boolean seat(long pid) {
		return this.seat(pid,0);
	}
	
	public boolean seat(long pid,int initPoint) {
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
		this.point =initPoint;
		ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
		
		// notify
		this.room.notify2All(SBase_PosUpdate.make(this.room.getRoomID(), posID, getNotify_PosInfo(), this.room.getGameType(), custom));
		return true;
	}

	public boolean leave(boolean isKick,long oID) {
		if (this.pid == 0)
			return false;
		this.room.notify2All(SBase_PosLeave.make(this.room.getRoomID(), posID, isKick, this.room.getGameType(),oID));

		Player player = PlayerMgr.getInstance().getPlayer(pid);
		if (null != player) {
			
			this.roomCardGiveBack(player);
			
			if (isLostConnect) {
				isLostConnect = false;
				room.notify2All(SBase_LostConnect.make(room.getRoomID(), pid, isLostConnect, this.room.getGameType()));
			}
			player.getFeature(PlayerRoom.class).onExitRoom(this.room.getRoomID(), player);
			setTrusteeship(false, false);
		}
		
		this.clear();
		ClubMgr.getInstance().onClubRoomPlayerChange(this.room, this.posID);
		return true;
	}

	/**
	 * 房卡回退
	 * @param player
	 */
	private void roomCardGiveBack (Player player) {
		if (this.room.getRoomConfigure().getCreateType() == CreateType.HELP.value()) {
			if (this.room.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value() && this.room.getHistorySet() <= 0) {
				player.getFeature(PlayerRoom.class).giveBack(this.room.getRoomConfigure());
			} 
		} else {
			if (this.room.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_HomeOwerPay.value() && pid != this.room.getOwnerID() && this.room.getHistorySet() <= 0) {
				player.getFeature(PlayerRoom.class).giveBack(this.room.getRoomConfigure());
			}
		}
	}
	
	
	
	public void clear() {
		this.pid = 0;
		this.isReady = false;
		this.isGameReady = false;
		this.isDissolveRoom = false;
		this.point = 0;
		this.latelyOutCardTime = 0;
	}

	public void playerReady(WebSocketRequest request, boolean isReady, long pid) {
		if (this.room.getState() != RoomState.Init) {
			request.error(ErrorCode.NotAllow, "cur state：" + this.room.getState().toString());
			return;
		}

		if (this.pid != pid) {
			request.error(ErrorCode.NotAllow, "cur pid:" + this.pid);
			return;
		}

		setReady(isReady);
		request.response();
	}

	public void setReady(boolean isReady) {
		this.isReady = isReady;
		this.room.notify2All(SBase_PosReadyChg.make(this.room.getRoomID(), posID, isReady, this.room.getGameType()));
	}

	public void clearGameReady() {
		this.isGameReady = false;
	}

	public void setContinue() {
		clearLatelyOutCardTime();
		this.isGameReady = true;
		this.room.notify2All(SBase_PosContinueGame.make(this.room.getRoomID(), posID, this.room.getGameType()));
	}

	/**
	 * 清除最近出手的时间
	 */
	public void clearLatelyOutCardTime() {
		this.latelyOutCardTime = 0L;
	}

	/**
	 * 设置最近出手的时间
	 * 
	 * @param latelyOutCardTime
	 */
	public void setLatelyOutCardTime(long latelyOutCardTime) {
		this.latelyOutCardTime = latelyOutCardTime;
	}

	/**
	 * 获取最近出手的时间
	 * 
	 * @return
	 */
	public long getLatelyOutCardTime() {
		return this.latelyOutCardTime;
	}


	/**
	 * 设置托管状态
	 * 
	 * @param isTrusteeship
	 *            托管状态
	 * @param isOwn
	 *            是否屏蔽自己
	 */
	public void setTrusteeship(boolean isTrusteeship, boolean isOwn) {
		if (this.isTrusteeship == isTrusteeship)
			return;
		this.isTrusteeship = isTrusteeship;
		if (isOwn) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (i == posID)
					continue;
				this.room.notify2Pos(i, SPlayer_Trusteeship.make(this.room.getRoomID(), pid, posID, this.isTrusteeship));
			}
		} else {
			this.room.notify2All(SPlayer_Trusteeship.make(this.room.getRoomID(), pid, posID, this.isTrusteeship));
		}
	}

	/**
	 * 获取托管状态
	 * 
	 * @return
	 */
	public boolean isTrusteeship() {
		return this.isTrusteeship;
	}

	/**
	 * 是否机器人
	 * 
	 * @return
	 */
	public boolean isRobot() {
		return this.isRobot;
	}


	/**
	 * 获取解散房间状态
	 * 
	 * @return
	 */
	public boolean isDissolveRoom() {
		return isDissolveRoom;
	}

	/**
	 * 设置房间解散状态
	 * 
	 * @param isDissolveRoom
	 */
	public void setDissolveRoom(boolean isDissolveRoom) {
		this.isDissolveRoom = isDissolveRoom;
	}



	public RoomPlayerPos roomPlayerPos() {
		Player player = PlayerMgr.getInstance().getPlayer(this.pid);
		if (null != player) {
			RoomPlayerPos rPlayerPos = new RoomPlayerPos();
			rPlayerPos.setPid(pid);
			rPlayerPos.setPos(posID);
			rPlayerPos.setIconUrl(player.getHeadImageUrl());
			rPlayerPos.setName(player.getName());
			return rPlayerPos;
		}
		return null;
	}

	public ShortPlayer getShortPlayer () {
		Player player = PlayerMgr.getInstance().getPlayer(this.pid);
		if (null != player) {
			return player.getShortPlayer();
		}
		return null;
	}
	
	
	public BaseRoom_Pos getNotify_PosInfo() {
		BaseRoom_Pos tmPos = new BaseRoom_Pos();
		tmPos.pos = this.posID;
		tmPos.pid = this.pid;
		tmPos.isLostConnect = this.isLostConnect;
		String name = "";
		String headImageUrl = "";
		int sex = 0;
		String playerIP = null;
		long accountID = 0;

		if (this.pid < RobotMgr.getInstance().limitID && this.pid != 0) {
			Robot rb = RobotMgr.getInstance().getRobot((int) pid);
			if (null != rb) {
				name = rb.getName();
				headImageUrl = rb.getUrl();
				sex = rb.getSex();
				accountID = rb.getPid();
			}
		} else {
			Player player = PlayerMgr.getInstance().getPlayer(this.pid);
			if (null != player) {
				name = player.getName();
				PlayerBO playerBO = player.getPlayerBO();
				headImageUrl = playerBO.getHeadImageUrl();
				accountID = playerBO.getAccountID();
				sex = playerBO.getSex();
				// 获取玩家ip
				if (null != player.getClientSession())
					if (null != player.getClientSession().getRemoteAddress())
						playerIP = player.getClientSession().getRemoteAddress().substring(1).split(":")[0];// IP
			}
		}
		tmPos.accountID = accountID;
		tmPos.name = name;
		tmPos.headImageUrl = headImageUrl;
		tmPos.sex = sex;
		tmPos.roomReady = isReady; // 房间准备开始游戏
		tmPos.gameReady = isGameReady; // 继续游戏准备
		tmPos.trusteeship = isTrusteeship;// 托管状态
		tmPos.point = this.point; // 积分
		if (playerIP != null)
			tmPos.playerIP = playerIP;// 玩家IP
		else
			tmPos.playerIP = null;

		return tmPos;
	}

	/**
	 * @return isGameReady
	 */
	public boolean isGameReady() {
		return isGameReady;
	}

	/**
	 * @param isGameReady 要设置的 isGameReady
	 */
	public void setGameReady(boolean isGameReady) {
		this.isGameReady = isGameReady;
	}

	/**
	 * @return m_bPlayTheGame
	 */
	public boolean isPlayTheGame() {
		return m_bPlayTheGame;
	}

	/**
	 * @param m_bPlayTheGame 要设置的 m_bPlayTheGame
	 */
	public void setPlayTheGame(boolean m_bPlayTheGame) {
		this.m_bPlayTheGame = m_bPlayTheGame;
	}
}
