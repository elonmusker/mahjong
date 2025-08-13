package com.ddm.server.business.global.room.base;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.rank.RankItem;
import com.ddm.common.proto.c2s.iclass.pk.SPK_RoomEndResult;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameRoomBO;
import com.ddm.server.core.logger.flow.FlowLogger;

import java.util.List;

/**
 * 房间记录
 * 
 * @author Huaxing
 *
 */
public abstract class RoomRecord {
	public GameRoomBO bo;
	// private List<BaseRoom_RecordSet> setList = new ArrayList<>();
	public int playerNum;
	public RoomDelegateAbstract<?> room;
	// 玩家头像
	private List<ShortPlayer> shortPlayers = null;
	// 结算数据
	private Object roomEndResultObject = null;
	// 排行榜项
	private RankItem rankItem = null;
	// 麻将结算
	private MJRoomEndResult mEndResult = null;
	// 扑克结算
	private SPK_RoomEndResult sEndResult = null;
	// 扑克位置结算
	private List<PKRoom_RecordPosInfo> resultsListPK = null;
	// 麻将位置结算
	private List<BaseMJResults> resultsListMJ = null;
	

	public RoomRecord(RoomDelegateAbstract<?> room) {
		this.playerNum = room.getPlayerNum();
		this.bo = room.getGameRoomBo();
		this.room = room;
		this.initSetRecord();
	}

	public abstract void initRecord();

	private void initSetRecord() {
		// 检查房间是否存在
		if (null == room) {
			return;
		}
		// 检查玩家管理列表是否存在
		if (null == this.room.getPosMgr()) {
			return;
		}
		// 检查如果是金币场则不记录
		if (PrizeType.Gold.equals(this.room.getPrizeType()))
			return;
		// 获取当前房间玩家的 名称、头像等信息
		this.shortPlayers = this.room.getPosMgr().getShortPlayerList();
		if (null == this.shortPlayers || this.shortPlayers.size() <= 0)
			return;
		// 麻将排行榜
		this.addMJRank(this.shortPlayers);
		// 扑克排行榜
		this.addPKRank(this.shortPlayers);
		// 添加日志
		FlowLogger.playerRoomLog(this.room.getOwnerID(), this.room.getRoomID(), this.room.getCurSetID());
		// 清空用完对象
		this.cleanRank();
	}

	/**
	 * 麻将排行榜
	 * @param shortPlayers
	 */
	private void addMJRank (List<ShortPlayer> shortPlayers) {
		// 检查是否麻将
		if (ClassType.MJ.equals(this.room.getClassType())) {
			// 获取当前局数
			int curSetID = this.room.getCurSetID();
			// 获取房间结束信息
			this.roomEndResultObject = this.room.getRoomEndResult();
			if (null == this.roomEndResultObject)
				return;
			// 强转为麻将统一的结算信息
			this.mEndResult = (MJRoomEndResult) this.roomEndResultObject;
			// 获取房间内每个玩家的结算
			this.resultsListMJ = this.mEndResult.getResultsList();
			if (null == this.resultsListMJ || this.resultsListMJ.size() <= 0)
				return;
			// 遍历出结算信息和玩家信息并且一一对应
			for (BaseMJResults results : this.resultsListMJ) {
				if (null == results)
					continue;
				for (ShortPlayer shortPlayer : shortPlayers) {
					if (null == shortPlayer)
						continue;
					if (results.getPid() == shortPlayer.pid) {
						// 添加并计算玩家的总局数,胜榜排行（周）
						RankMgr.getInstance().addSetRank(shortPlayer,curSetID,results.getHuCnt());
					}
				}
			}
		}
	}
	
	/**
	 * 扑克排行榜
	 * @param shortPlayers
	 */
	private void addPKRank (List<ShortPlayer> shortPlayers) {
		// 检查是否扑克
		if (ClassType.PK.equals(this.room.getClassType())) {
			// 获取当前局数
			int curSetID = this.room.getCurSetID();
			// 获取房间结束信息
			this.roomEndResultObject = this.room.getRoomEndResult();
			if (null == this.roomEndResultObject)
				return;
			// 强转为扑克统一的结算信息
			this.sEndResult = (SPK_RoomEndResult) this.roomEndResultObject;
			// 获取房间内每个玩家的结算
			this.resultsListPK = this.sEndResult.countRecords;
			if (null == this.resultsListPK || this.resultsListPK.size() <= 0) 
				return;
			// 遍历出结算信息和玩家信息并且一一对应
			for (PKRoom_RecordPosInfo countRecords : this.resultsListPK) {
				if (null == countRecords)
					continue;
				for (ShortPlayer shortPlayer : shortPlayers) {
					if (null == shortPlayer)
						continue;
					if (countRecords.pid == shortPlayer.pid) {
						// 添加并计算玩家的总局数,胜榜排行（周）
						RankMgr.getInstance().addSetRank(shortPlayer,curSetID,countRecords.winCount);
					}
				}
			}
		}
	}
		
	/**
	 * 添加排行榜项
	 * @param shortPlayer
	 * @param setCount
	 * @param winCount
	 * @return
	 */
	public RankItem newRankItem (ShortPlayer shortPlayer,int setCount,int winCount) {
		this.rankItem = new RankItem();
		this.rankItem.setIconUrl(shortPlayer.iconUrl);
		this.rankItem.setName(shortPlayer.name);
		this.rankItem.setPid(shortPlayer.pid);
		this.rankItem.setSetCount(setCount);
		this.rankItem.setWinCount(winCount);
		return rankItem;
	}
	
	/**
	 * 清空用完的对象
	 */
	private void cleanRank () {
		// 房间
		this.room = null;
		// 玩家头像
		this.shortPlayers = null;
		// 结算数据
		this.roomEndResultObject = null;
		// 排行榜项
		this.rankItem = null;
		// 麻将结算
		this.mEndResult = null;
		// 扑克结算
		this.sEndResult = null;
		// 扑克位置结算
		this.resultsListPK = null;
		// 麻将位置结算
		this.resultsListMJ = null;

	}
	public abstract <T> T getShortInfo();
}
