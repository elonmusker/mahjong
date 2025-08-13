package com.ddm.server.business.global.GM;

import BaseThread.BaseMutexManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.MaintainServerBO;

import java.util.List;

/**
 * 维护服务端管理器
 * @author Huaxing
 *
 */
public class MaintainServerMgr {
	//单列
	
	private static MaintainServerMgr instance = new MaintainServerMgr();
	private final BaseMutexManager _lock = new BaseMutexManager();
	public static MaintainServerMgr getInstance() {
		return instance;
	}
	private static final int LIMIT_INT= 0;		//获取列表中第一个数据
	private static final int MEMORY = 1048576;
	private boolean isMaintainServer = false;//检查维护状态 T:维护中，F:维护完毕
	private int maintainTime = 0;//维护结束时间
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}
	
	/**
	 * 初始化服务
	 */
	public void init () {
		try {
			lock();
			// 获取数据库中的数据，进行维护时间的检测
			this.checkMaintainBO();
		} finally {
			unlock();
		}
	} 
	
	
	
	
	/**
	 * 检查服务器 是否 处于维护中。
	 * T 维护中
	 * F 维护完毕
	 * @return 
	 */
	public boolean checkServerMaintain () {
		return this.isMaintainServer;
	}
	
	/**
	 * 重启服务器
	 * 1、解散所有的房间，并且返回房卡
	 * 2、解散预开俱乐部房间，并且预开的房卡
	 */
	private void restartServer () {
		this.isMaintainServer = true;
		// 解散所有的房间，并且返回房卡
		RoomMgr.getInstance().cleanAllRoom();
		// 解散预开俱乐部房间，并且预开的房卡
		ClubMgr.getInstance().onGiveBackOnGameClose();
		// 保存排行榜当前数据
		RankMgr.getInstance().saveAllRankRecord_Sync();
	}
	
	/**
	 * 完成服务器维护
	 */
	public void completeServer () {
		this.isMaintainServer = false;
	}
	
	/**
	 * 检查维护时间是否完毕
	 */
	public void checkCompleteServer () {
		// 是否处于维护中 T: 维护中
		if (this.isMaintainServer) {
			// 获取数据库中的数据，进行维护时间的检测
			this.checkMaintainBO();
		}
	}
	
	
	/**
	 * 获取数据库中的数据，进行维护时间的检测
	 */
	private void checkMaintainBO() {
		List<MaintainServerBO> maintainServerBOs = BM.getBM(MaintainServerBO.class).findAll();
		// 检查是否有维护数据
		if (null == maintainServerBOs || maintainServerBOs.size() <= 0) {
			//设置维护状态为 F：维护完毕
			this.completeServer();
			return;
		}
		
		//获取维护时间列表中，第一个数据项
		MaintainServerBO maintainServerBO = maintainServerBOs.get(LIMIT_INT);
		//检查是否在维护时间内
		if (CommTime.checkTimeIntervale(maintainServerBO.getStartTime(), maintainServerBO.getEndTime())) {
			this.setMaintainTime(maintainServerBO.getEndTime());
			//标记为 T: 维护中
			this.isMaintainServer = true;
		} else {
			//标记为 F: 维护完毕
			this.completeServer();
		}

	}
	
	
	
	/**
	 * 检查服务端重启时间
	 */
	public void checkRestartServerTime () {
		List<MaintainServerBO> maintainServerBOs = BM.getBM(MaintainServerBO.class).findAll();
		// 检查是否有维护数据
		if (null == maintainServerBOs || maintainServerBOs.size() <= 0) {
			this.completeServer();
			CommLogD.error("MaintainServerBO not null");
			return;
		}
		MaintainServerBO maintainServerBO = maintainServerBOs.get(LIMIT_INT);
		//检查服务端重启时间
		if (CommTime.checkTimeIntervale(maintainServerBO.getStartTime(), maintainServerBO.getEndTime())) {
			this.setMaintainTime(maintainServerBO.getEndTime());
			restartServer();
		} else {
			this.completeServer();
			CommLogD.error("MaintainServerBO checkTimeIntervale StartTime :{},EndTime :{}",maintainServerBO.getStartTime(),maintainServerBO.getEndTime());
		}
	}
	
	/**
	 * 获取维护结束时间
	 * @return
	 */
	public int getMaintainTime() {
		return maintainTime;
	}

	/**
	 * 设置维护结束时间
	 * @param maintainTime
	 */
	private void setMaintainTime(int maintainTime) {
		this.maintainTime = maintainTime;
	}
	
	/**
	 * 检查是否维护中
	 * 如果维护中，只有Gm 用户可以进入游戏，进行游戏测试。
	 * @param request 请求
	 * @param player 玩家
	 * @return
	 */
	public boolean checkUnderMaintenance (WebSocketRequest request,Player player) {
		// 检查是否处于维护中
		if (!this.isMaintainServer) 
			return true;
		//检查玩家是否有权限进入游戏
		if (!player.isGmLevel()) {
			request.error(ErrorCode.Server_Maintain, String.valueOf(this.maintainTime));
			return false;
		}
		return true;
	}
	
	
	public void showMemory ( ){
        //显示JVM总内存  
        long totalMem = Runtime.getRuntime().totalMemory();  
        CommLogD.info("totalMem : "+(totalMem/MEMORY));
        //显示JVM尝试使用的最大内存  
        long maxMem = Runtime.getRuntime().maxMemory();  
        CommLogD.info("maxMem : "+(maxMem/MEMORY));

        //空闲内存  
        long freeMem = Runtime.getRuntime().freeMemory();  
        CommLogD.info("freeMem : "+(freeMem/MEMORY));

        //使用内存
//        1048576  
	}
//	747634688
//	3791650816
//	289228472

	
}
