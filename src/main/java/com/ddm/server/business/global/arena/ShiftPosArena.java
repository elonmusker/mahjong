package com.ddm.server.business.global.arena;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.ArenaEnum.*;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.arena.ArenaPlayerItem;
import com.ddm.common.proto.c2s.cclass.arena.ArenaRoomCfg;
import com.ddm.common.proto.c2s.cclass.arena.ProRatio;
import com.ddm.common.proto.c2s.cclass.arena.ShiftPosInfo;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Continue;
import com.ddm.common.proto.c2s.iclass.arena.SArena_Ranking;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.player.Player;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

/**
 * 瑞士移位赛
 * 
 * ** 轮空- 设定初始分。
 * @author Huaxing
 */
public class ShiftPosArena extends BaseArenaGame {
	private ShiftPosInfo sPosInfo = null;
	private ShiftPos shiftPos = ShiftPos.RANKING;
	// 用户列表ID
	private ArrayList<Long> shiftPidList = new ArrayList<>();
	// 当前轮数
	private int curRound = 0;
	// 当前人数
	private int playerSize = 0;
	// 晋级比例
	private int proRatio =0;
	private ArrayList<Long> roundEmptyList  = new ArrayList<>();;
	
	/**
	 * 解析赛制规则配置
	 */
	@Override
	protected void formatInfoCfg(String formatCfg) {
		this.sPosInfo = new Gson().fromJson(formatCfg,ShiftPosInfo.class);		
	}
	
	/**
	 * 赛制类型
	 */
	@Override
	public void formatType() {
		this.shiftPidList.clear();
		
		// 获取当前人数
		this.playerSize = this.getPlayerLists().size();
		
		if (ShiftPos.RANKING.equals(this.shiftPos)) {
			// 初始排名阶段
			this.setArenaStage(ArenaStage.NOT);
			// 进行排名
			this.eliminate(this.getArenaStage().value());
			// 开始进入淘汰阶段
			this.timerTaskStartOut();
		} else {
			
			// 检查 当前轮数 >= 设定轮数
			if (this.curRound >= this.sPosInfo.getRound()) {
				this.setArenaStage(ArenaStage.END);
				// 进行轮数淘汰结束
				this.eliminate(this.getArenaStage().value());
				// 添加奖励记录
				this.insertAwardRecordBO();
				// 结束比赛
				ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			} else {
				this.curRound++;
				// 淘汰阶段
				this.setArenaStage(ArenaStage.OUT);
				this.proRatio = this.proRatio();
				if (this.proRatio <= 0) {
					this.proRatio = this.playerItemMap.size();
				}
				// 进行淘汰
				this.eliminate(this.getArenaStage().value());
				// 进入淘汰阶段
				this.timerTaskOut();
			}
		}
		
	}
	
	/**
	 * 设置瑞士移位赛
	 * @param roomConfigure
	 */
	public void shiftPosArena (BaseRoomConfigure roomConfigure) {		
		ArenaRoomCfg aCfg = roomConfigure.getaRoomCfg();
		aCfg.setCountRount(this.sPosInfo.getRound());
		aCfg.setCurRount(this.curRound);
		roomConfigure.setaRoomCfg(aCfg);
		this.setRoomConfigure(roomConfigure);	

	}

	
	
	/**
	 * 设置公共房间配置
	 */
	@Override
	protected void setBaseRoomConfig(BaseRoomConfigure roomConfigure) {
		roomConfigure.setSetCount(this.sPosInfo.getSetNum());
		roomConfigure.setInitPoint(this.sPosInfo.getInitPoint());
		roomConfigure.setaRoomCfg(new ArenaRoomCfg(this.aBo.getId(),this.aBo.getArenaName(), this.aBo.getFormat_type()));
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
			player.pushProto(SArena_Continue.make(this.curRound, this.sPosInfo.getRound()));
		}
	}

	@Override
	protected boolean arenaRanking(Player player, ArenaPlayerItem aPlayerItem, int state) {
		// 进入排名
		if (ArenaStage.NOT.value() == state) {
			// 根据当前排名进行队列
			this.shiftPidList.add(aPlayerItem.getPid());
			// 通知所有玩家当前排名
			player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),this.playerSize,state,ProStratEnum.Not.value()));			
			return false;
		} else if (ArenaStage.OUT.value() == state){
			// 淘汰数
			// 通知玩家 这轮排名
			
			if (aPlayerItem.getRanking() <= this.proRatio) {
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),proRatio,state,ProStratEnum.Pro.value()));
				// 添加用户PID
				this.shiftPidList.add(aPlayerItem.getPid());
				return false;
			} else {
				this.shiftPidList.remove(aPlayerItem.getPid());
				player.pushProto(SArena_Ranking.make(ArenaCompareEnum.RANKING.value(), aPlayerItem.getRanking(),proRatio,state,ProStratEnum.Out.value()));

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
				return this.sPosInfo.getRatioPoint(aPlayerItem.getPoint()) + initPoint;
			}	
		}	
	}

	/**
	 * 开始瑞士移位比赛
	 * @param aid
	 * @param roomConfigure
	 */
	@SuppressWarnings("unchecked")
	protected void startShiftPosArena (BaseRoomConfigure roomConfigure,RatioEnum ratioEnum) {
		
		// 获取比赛场参赛人员
		// 检查 参赛人数 是否出现问题
		if (null == this.shiftPidList) {
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		List<Long> newRoundEmptyList = (List<Long>) this.roundEmptyList.clone();
		this.shiftPidList.removeAll(newRoundEmptyList);
		this.shiftPidList.addAll(newRoundEmptyList);
		this.roundEmptyList.clear();
		
		// 检查 参赛人数 是否足够
		if (this.shiftPidList.size() < roomConfigure.getPlayerNum()) {
			ArenaMgr.getInstance().removeArena(this.getaBo().getId());
			return;
		}
		// 按照每个房间人员分组
		List<List<Long>> pidList= Lists.averageAssign(this.shiftPidList, roomConfigure.getPlayerNum());
		for (List<Long> longs:pidList) {
			//每组人数和房间人数是否一致
			if (longs.size() == roomConfigure.getPlayerNum()) {
				//加入或创建比赛场赛事
				this.joinArenaGame(longs,roomConfigure,ratioEnum);
			} else {
				// 轮空的玩家列表
				this.roundEmptyPlayerList(longs);
				//本轮轮空
				this.roundEmptyNotice(longs);
			}
			
		}
	}

	
	/**
	 * 开始进入淘汰阶段
	 */
	private void timerTaskStartOut() {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				// 修改模式
				shiftPos = ShiftPos.OUT;
				// 进行分组，创建房间
				startShiftPosArena(getRoomConfigure(), RatioEnum.InitPoint);
			}
			// 定时停留2.5秒
		}, 2500);
	}

	/**
	 * 进入淘汰阶段
	 */
	private void timerTaskOut() {
		SyncTaskManager.task(new SyncTask() {
			@Override
			public void run() {
				// 设置瑞士移位赛
				shiftPosArena(getRoomConfigure());
				// 进行分组，创建房间
				startShiftPosArena(getRoomConfigure(),RatioEnum.RatioPoin);
			}
			// 定时停留3秒
		}, 3000);
	}

	
	/**
	 * 轮空的玩家列表
	 */
	protected void roundEmptyPlayerList(List<Long> pids) {
		if (StartGameEnum.InitSet.equals(this.startGame)) {
			for (Long ePid : pids) {
				// 添加赛事玩家项
				this.addAPlayerItem(ePid, sPosInfo.getInitPoint());
			}
		}
		
		
		this.roundEmptyList.addAll(pids);
	}

	/**
	 * 晋级人数
	 * @return
	 */
	private int proRatio () {
		int ratio =0;
		List<ProRatio> proRatioList = this.sPosInfo.getProRatioList();
		if (null == proRatioList) {
			return ratio;
		}
		for (ProRatio proRatio: proRatioList) {
			if (proRatio.getRoundId() == this.curRound) {
				ratio = proRatio.getNumber();
				break;
			}
		}
		return ratio;
		
	}
	
	
	/**
	 * 瑞士移位赛 状态
	 * @author Administrator
	 */
	public enum ShiftPos {
		RANKING,//排名阶段
		OUT,//淘汰阶段
		PRO,//晋级阶段
		;		
	}

	
	public static void main(String[] args) {
		ShiftPosInfo sPosInfo = new ShiftPosInfo();
		List<ProRatio> proRatioList = new ArrayList<>();
		proRatioList.add(new ProRatio(1, 11));
		proRatioList.add(new ProRatio(2, 11));
		proRatioList.add(new ProRatio(3, 11));
		sPosInfo.setInitPoint(100);
		sPosInfo.setProRatioList(proRatioList);
		
		String sss = new Gson().toJson(sPosInfo);
		System.out.println(sss);
		
	}
	
}
