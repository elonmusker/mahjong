package com.ddm.server.business.global.arena;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.ArenaEnum.*;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.arena.ArenaPlayerItem;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;
import com.ddm.common.proto.c2s.cclass.arena.SetOutInfo;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Continue;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Ranking;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.player.Player;
import com.google.gson.Gson;

import java.util.List;



/**
 * 打立出局
 * 
 * @author Huaxing
 *
 */
public class SetOutArena extends BaseArenaGame {
	// 赛制配置
	private SetOutInfo sOutInfo = null;
	// 打立出局- 默认 淘汰阶段
	private SetOut setOutState = SetOut.OUT;
	// 当前轮数
	private int curRound = 0;
	// 当前人数
	private int playerSize =0;

	/**
	 * 解析赛制规则配置
	 */
	@Override
	protected void formatInfoCfg(String formatCfg) {
		this.sOutInfo = new Gson().fromJson(formatCfg,SetOutInfo.class);		
		
	}
	
	/**
	 * 设置公共房间配置
	 */
	@Override
	protected void setBaseRoomConfig(BaseRoomConfigure roomConfigure) {
		// 局数
		roomConfigure.setSetCount(this.sOutInfo.getOutSet());
		// 初始分数
		roomConfigure.setInitPoint(this.sOutInfo.getInitPoint());
		roomConfigure.setaRoomCfg(new ArenaRoomCfg(this.aBo.getId(),this.aBo.getArenaName(), this.aBo.getFormat_type()));
		// 设置公共房间配置
		this.setRoomConfigure(roomConfigure);

	}

	
	/**
	 * 赛制类型
	 */
	@Override
	public void formatType() {
		if (SetOut.OUT.equals(this.setOutState)) {
			// 打完一局，进入淘汰
			// 进入第一波淘汰阶段。
			// 进入淘汰阶段，进行玩家筛选。
			this.setArenaStage(ArenaStage.OUT);
			this.eliminate(getArenaStage().value());
			// 淘汰完，检查筛选是否符合条件
			// 玩家列表ID人数 <= 淘汰人数
			if (this.getPlayerLists().size()<=this.sOutInfo.getOutNum()) {
				// 到达淘汰人数的要求。
				this.timerTaskPro();
				this.curRound++;
				// 定时器，任务
				this.setOutArena(this.getRoomConfigure());
				this.timerTask();
			} else {
				// 不符合继续淘汰。
//				this.playerItemMap.clear();
				// 进入游戏
			
				this.timerTaskOut();
			}
		} else if (SetOut.PRO.equals(this.setOutState)) {
			
			// 晋级阶段
			// 当前轮数 >= 设定轮数
			if (this.curRound >= this.sOutInfo.getProRound()) {
				// 获取当前人数
				this.playerSize = this.getPlayerLists().size();
				// 进入第一波淘汰阶段。
				this.setArenaStage(ArenaStage.END);
				// 进入淘汰阶段，进行玩家筛选。
				this.eliminate(getArenaStage().value());
				// 添加奖励记录
				this.insertAwardRecordBO();
				// 结束比赛
				ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			} else {
				this.curRound++;
				// 通知所有人继续游戏
//				this.arenaContinueNotice(PUSH_ROUND);
				// 回合
				this.setOutArena(this.getRoomConfigure());
				this.arenaGame(this.getRoomConfigure(),RatioEnum.IntoPoint);
			}
		}
	}
	
	/**
	 * 设置打立出局
	 * @param roomConfigure
	 */
	public void setOutArena (BaseRoomConfigure roomConfigure) {
		roomConfigure.setSetCount(this.sOutInfo.getProSet());
		ArenaRoomCfg aCfg = roomConfigure.getaRoomCfg();
		aCfg.setCountRount(this.sOutInfo.getProRound());
		aCfg.setCurRount(this.curRound);
		roomConfigure.setaRoomCfg(aCfg);
		this.setRoomConfigure(roomConfigure);	
	}

	/**
	 * 通知的消息体
	 */
	@Override
	protected void arenaPushProto(Player player, int type) {
		if (PUSH_ROUND == type) {
			// 当前轮数通知
			player.pushProto(SArena_Continue.make(this.curRound, this.sOutInfo.getProRound()));
		}
	}

	/**
	 * 比赛排位
	 */
	@Override
	protected boolean arenaRanking(Player player, ArenaPlayerItem aPlayerItem, int state) {
		
		if (ArenaStage.OUT.value() == state) {
			// 进入淘汰阶段
			// 玩家分数 >= 淘汰分，则跳过。 
			if (aPlayerItem.getPoint() >= this.sOutInfo.getOutPoint()) {
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.POINT.value(), aPlayerItem.getPoint(),this.sOutInfo.getOutPoint(),state,ProStratEnum.Not.value()));
				return false;
			} else {
				// 检查排名是否符合
				if (aPlayerItem.getRanking() <= this.sOutInfo.getOutNum()) {
					player.pushProto(SArena_Ranking.make(ArenaCompareEnum.POINT.value(), aPlayerItem.getPoint(),this.sOutInfo.getOutPoint(),state,ProStratEnum.Not.value()));
					return false;
				}
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.POINT.value(), aPlayerItem.getPoint(),this.sOutInfo.getOutPoint(),state,ProStratEnum.Out.value()));
			}
		} else if (ArenaStage.PRO.value() == state) {
			// 筛选晋级人数
			// 玩家排名 <= 晋级人数，则跳过。 
			if (aPlayerItem.getRanking() <= this.sOutInfo.getProNum()) {
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),this.sOutInfo.getProNum(),state,ProStratEnum.Pro.value()));
				return false;
			} else {
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),this.sOutInfo.getProNum(),state,ProStratEnum.Out.value()));
				
			}
		} else if (ArenaStage.END.value() == state) {
			// 检查玩家排名是否符合奖励要求。
			// 如果符合要求，通过邮件发送奖励
			this.grantReward(aPlayerItem);
			//--------------------------------------
			ProStratEnum pStratEnum = ProStratEnum.Not;
			if (aPlayerItem.getRanking() <= this.sizeRewardInfo) {
				// 定局积分赛，打立出局赛 
				pStratEnum = ProStratEnum.Reward;
			} 
			player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),this.playerSize,state,pStratEnum.value()));
		
		}
		return true;
	}
	
	
	/**
	 * 进入晋级阶段
	 */
	private void proStage() {
		// 当前回合
		if (this.curRound == 1) {
			// 进入晋级阶段
			this.setOutState = SetOut.PRO;
			
			// 晋级开始
			this.arenaGame(this.getRoomConfigure(),RatioEnum.RatioPoin);
		}
	}
	
	
	/**
	 * 定时器，任务
	 */
	private void timerTask() {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				// 进入晋级阶段
				proStage();
			}
		}, 10000);
	}

	/**
	 * 晋级阶段计时器停留
	 */
	private void timerTaskPro() {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				// 筛选晋级人数。
				setArenaStage(ArenaStage.PRO);
				// 筛选晋级人数。
				eliminate(getArenaStage().value());

			}
		}, 5000);
	}

	/**
	 * 淘汰阶段
	 */
	private void timerTaskOut() {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				arenaGame(getRoomConfigure(),RatioEnum.IntoPoint);
			}
		}, 5000);
	}

	/**
	 * 轮空的玩家列表
	 */
	protected void roundEmptyPlayerList(List<Long> pids) {
		if (StartGameEnum.InitSet.equals(this.startGame)) {
			for (Long ePid : pids) {
				// 添加赛事玩家项
				this.addAPlayerItem(ePid, this.sOutInfo.getInitPoint());
			}
		}
	}

	
	/**
	 * 初始分数
	 * @param pid 用户ID
	 * @param initPoint 初始分
	 * @param isRatio 是否带系数
	 * @return
	 */
	@Override
	public int getPosInitPoint (long pid,int initPoint,RatioEnum ratioEnum) {
		if (RatioEnum.InitPoint.equals(ratioEnum)) {
			// 初始分
			return initPoint;
		} else {
			ArenaPlayerItem aPlayerItem = this.getArenaPlayerItem(pid);
			if (null == aPlayerItem) {
				// 初始分
				return initPoint;
			}
			if(RatioEnum.IntoPoint.equals(ratioEnum)) {
				return aPlayerItem.getPoint();
			} else {
				// 更新带分系数
				return this.sOutInfo.getRatioPoint(aPlayerItem.getPoint()) + initPoint;
			}	
		}	
	}
	
	/**
	 * 打立出局 状态
	 * @author Administrator
	 */
	public enum SetOut {
		OUT,//淘汰阶段
		PRO,//晋级阶段
		;		
	}
	
}
