package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayBackData;
import com.ddm.common.proto.c2s.cclass.PlayBackList;
import com.ddm.common.proto.c2s.cclass.PlayBackMsg;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.room.base.PlayBackMgr;
import com.ddm.server.business.global.room.delegate.RoomPlayBack;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.PlayerPlayBackBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;


/**
 * 回放的房间管理
 * @author Huaxing
 */
public class MJRoomPlayBackImpl implements RoomPlayBack {
	private final static  String PosGetCard = "PosGetCard";
	private final static  String PosOpCard  = "PosOpCard";
	private final static  String SetStart	= "SetStart";
	
	//每局回放记录-临时存储
	@SuppressWarnings("rawtypes")
	private List<PlayBackMsg> playBackMsgs = new ArrayList<>();
	private PlayerPlayBackBO playBackBO = null;
	private Gson gson = null;
	private RoomPosMgrDelegateAbstract<?> roomPosMgr;
	public MJRoomPlayBackImpl(RoomPosMgrDelegateAbstract<?> roomPosMgrDelegateAbstract) {
		this.roomPosMgr = roomPosMgrDelegateAbstract;
		this.playBackBO = new PlayerPlayBackBO();
		this.gson = new Gson();
	}
	
	
	@Override
	public void addPlayBack (PlayBackData playBackData){
		if (!isRoomCard())
			return;
		playBackBO.setEndTime(CommTime.nowSecond());
		PlayBackList pBackList = new PlayBackList(getPlaybackList()); 
		playBackBO.setPlayBackRes(new StringBuilder(this.gson.toJson(pBackList)));
		playBackBO.setPlayerList(this.gson.toJson(this.roomPosMgr.getRoomPlayerPosList()));
		playBackBO.setRoomID(playBackData.getRoomID());
		playBackBO.setRoomKey(playBackData.getRoomKey());
		playBackBO.setSetCount(playBackData.getCount());
		playBackBO.setSetID(playBackData.getSetID());
		playBackBO.setdPos(playBackData.getdPos());
		playBackBO.setPlayBackCode(playBackData.getPlayBackCode());
		playBackBO.setGameType(playBackData.getGameType());
		playBackBO.insert();	
		this.playBackMsgs.clear();
	}

	
	/**
	 * 通知所有人
	 * @param <T>
	 * 
	 * @param msg
	 */
	public <T> void playBack2All(BaseSendMsg msg) {
		ArrayList<Long> pidList = roomPosMgr.getAllPlayer();
		for (long pid : pidList) {
			if (0 == pid)
				continue;

			Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
			if (null != player) {
				player.pushProto(msg.getOpName(), msg);
			}
		}
		addPlaybackList(msg,null);

	}

	/**
	 * 通知指定位置的人
	 * @param <T>
	 * 
	 * @param pos
	 * @param msg
	 */
	public <T> void playBack2Pos(int pos, BaseSendMsg msg,List<T> setPosCard) {

		long pid = this.roomPosMgr.getPos(pos).pid;
		if (0 == pid)
			return;
		Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
		if (null != player) {
			player.pushProto(msg.getOpName(), msg);
			
		}
		addPlaybackList(msg,setPosCard);
	}

	
	private boolean isRoomCard() {
		if (PrizeType.Gold.equals(roomPosMgr.room.getPrizeType()))
			return false;
		return true;
	}


	@SuppressWarnings("rawtypes")
	private List<PlayBackMsg> getPlaybackList() {
		return playBackMsgs;
	}


	
	public <T> void addPlaybackList (BaseSendMsg msg,List<T> setPosCard) {
		if (!isRoomCard())
			return;
		if (null != this.playBackMsgs) {
			if (msg.getOpName().indexOf(PosGetCard) > 0 || msg.getOpName().indexOf(PosOpCard) > 0 || msg.getOpName().indexOf(SetStart) > 0) {
				this.playBackMsgs.add(new PlayBackMsg<T>(msg.getOpName(), msg,setPosCard));
			} else {
				this.playBackMsgs.add(new PlayBackMsg<T>(msg.getOpName(), msg,null));
			}
		}
	}

	@Override
	public int playBackCode() {
		return PlayBackMgr.getInstance().getNewKey();
	}
}
