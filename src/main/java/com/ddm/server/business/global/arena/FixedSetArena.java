package com.ddm.server.business.global.arena;

import com.ddm.common.cenum.ArenaEnum.ArenaCompareEnum;
import com.ddm.common.cenum.ArenaEnum.ArenaStage;
import com.ddm.common.cenum.ArenaEnum.ProStratEnum;
import com.ddm.common.cenum.ArenaEnum.RatioEnum;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.arena.ArenaPlayerItem;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;
import com.ddm.common.proto.c2s.cclass.arena.FixedSetInfo;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Continue;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Ranking;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.player.Player;
import com.google.gson.Gson;



/**
 * 定局赛
 * 
 * 待确认问题：
 * 1、每轮玩家的分数是否进行叠加。
 * 
 * @author Huaxing
 *
 */
public class FixedSetArena extends BaseArenaGame {

	// 定局赛赛制信息
	private FixedSetInfo fSetInfo = null;
	// 当前轮数
	private int curRound = 0;
	// 当前人数
	private int playerSize =0;
	/**
	 * 解析赛制规则配置
	 */
	@Override
	protected void formatInfoCfg(String formatCfg) {
		// JSON 解析
		this.fSetInfo = new Gson().fromJson(formatCfg,FixedSetInfo.class);		
	}
	
	/**
	 * 赛制类型
	 */
	@Override
	public void formatType() {
		this.curRound++;
		// 获取当前人数
		this.playerSize = this.getPlayerLists().size();
		// 当前轮数 >= 设定轮数
		if (this.curRound >= this.fSetInfo.getRound()) {
			// 设置比赛场游戏状态
			this.setArenaStage(ArenaStage.END);
			// 按分数淘汰
			this.eliminate(getArenaStage().value());
			// 添加奖励记录
			this.insertAwardRecordBO();
			// 结束比赛
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
		} else {
			// 通知所有人继续游戏
//			arenaContinueNotice(PUSH_ROUND);
			this.setBaseRoomConfig(getRoomConfigure());
			// 比赛场游戏,人员分配，创建房间，开始游戏
			arenaGame(getRoomConfigure(),RatioEnum.IntoPoint);
		}
	}

	/**
	 * 设置公共房间配置
	 */
	@Override
	protected void setBaseRoomConfig(BaseRoomConfigure roomConfigure) {
		// 设置定局赛，每轮局数
		roomConfigure.setSetCount(this.fSetInfo.getSetCount());
		if (roomConfigure.getaRoomCfg() == null) {
			roomConfigure.setaRoomCfg(new ArenaRoomCfg(this.aBo.getId(),this.aBo.getArenaName(), this.aBo.getFormat_type(),this.fSetInfo.getRound(),this.curRound+1));
		} else {
			roomConfigure.getaRoomCfg().setCurRount(this.curRound+1);
		}
			// 设置公共房间配置
		this.setRoomConfigure(roomConfigure);
	}
	
	/**
	 * 通知的消息体
	 */
	@Override
	protected void arenaPushProto(Player player, int type) {
		if (PUSH_ROUND == type) {
			// 当前轮数通知
			player.pushProto(SArena_Continue.make(this.curRound, this.fSetInfo.getRound()));
		}
	}

	/**
	 * 比赛排位，筛选通知
	 */
	@Override
	protected boolean arenaRanking(Player player, ArenaPlayerItem aPlayerItem, int state) {
		
//		// 检查玩家排名是否符合奖励要求。
//		// 如果符合要求，通过邮件发送奖励
		this.grantReward(aPlayerItem);
		//--------------------------------------
		// 
		ProStratEnum pStratEnum = ProStratEnum.Not;
		if (aPlayerItem.getRanking() <= this.sizeRewardInfo) {
			// 定局积分赛，打立出局赛 
			pStratEnum = ProStratEnum.Reward;
		} 
		player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),this.playerSize,state,pStratEnum.value()));

		return true;
	}

	/**
	 * 初始分数
	 */
	@Override
	public int getPosInitPoint(long pid, int initPoint,RatioEnum ratioEnum) {
		ArenaPlayerItem aPlayerItem = this.getArenaPlayerItem(pid);
		if (null == aPlayerItem) {
			// 初始分
			return initPoint;
		}
		return aPlayerItem.getPoint();
	}
	
	


}
