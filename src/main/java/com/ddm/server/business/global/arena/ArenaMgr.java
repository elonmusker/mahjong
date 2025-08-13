package com.ddm.server.business.global.arena;

import BaseTask.SyncTask.SyncTask;
import BaseTask.SyncTask.SyncTaskManager;
import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.ArenaEnum.*;
import com.ddm.common.proto.c2s.iclass.arena.SArena_End;
import com.ddm.common.proto.c2s.iclass.arena.SArena_TimeNotice;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.arena.abs.ArenaGameClass;
import com.ddm.server.business.global.arena.abs.BaseArenaGame;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.ArenaBO;
import com.ddm.server.core.database.game.bo.ArenaPlayerBO;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 竞技场管理器
 * 一、时间开赛
 * 1、比赛场按时间分组，每10分钟检测一次是否30、20、10分钟内通知开始
 *    最后30秒再次通知，确认最后参加玩家。（途中如果玩家状态不符合，则取消资格，并且回退报名费。）
 * 2、时间到开赛，比赛场状态为开始状态，如果开赛时，玩家人数不足，结束比赛并且回退报名费。
 * 
 * 
 * 
 * 
 * 
 * 
 * @author Huaxing
 */
public class ArenaMgr {
    public static int INTERVAL = 3 * 1000;
    public final static int MIN_TEN = 10;//10 分钟
    public final static int MIN_TWENTY = 20;//20 分钟
    public final static int MIN_THIRTY = 30;//30分钟
    public final static int SECOND_THIRTY = 30;//30秒
    
	private static ArenaMgr instance = new ArenaMgr();
	
	// key: PlayerId,value: ArenaId 玩家的比赛场ID
	private Hashtable<Long, Long> arenaPalyerMap = new Hashtable<Long, Long>();
	// 比赛信息列表 比赛场信息
	private Hashtable<Long, ArenaBO> arenaMap = new Hashtable<Long, ArenaBO>();	
	// key: 比赛场ID ,value: 玩家列表 每个比赛场参赛成员列表
	private Hashtable<Long, List<Long>> arenaListMap = new Hashtable<Long, List<Long>>();
	// key: 秒级时间戳,value: 比赛场列表 按时间分组
	private Hashtable<Integer, List<ArenaBO>> minArenaMap = new Hashtable<Integer, List<ArenaBO>>();
	// 玩家的参数信息表 key : pid ,value : 信息
	private Hashtable<Long, ArenaPlayerBO> arenaPlayerMap = new Hashtable<Long, ArenaPlayerBO>();
	// key：比赛场ID，value：竞技场游戏管理配置
	private Hashtable<Long, BaseArenaGame>  arenaGameMap = new Hashtable<>();

	public static ArenaMgr getInstance() {
		return instance;
	}

	private final BaseMutexObject _lock = new BaseMutexObject();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}
	
	/**
	 * 添加比赛场游戏管理配置
	 * @param aid
	 * @param arenaGameMgr
	 */
	public void addArenaGameMgr(long aid,BaseArenaGame arenaGameMgr) {
		this.arenaGameMap.put(aid, arenaGameMgr);
	}
	
	/**
	 * 初始化数据
	 */
	public void init () {
		//检查所有未开始的比赛场
		List<ArenaBO> arenaBOs = BM.getBM(ArenaBO.class).findAll("arena_state", ArenaStateEnum.WAIT.value());
		if (null == arenaBOs)
			return;
		//检查所有玩家
		List<ArenaPlayerBO> arenaPlayerBOs = null;
		ArenaPlayerBO fBo = null;
		Iterator<ArenaPlayerBO> it = null;
		//遍历出所有未开赛的比赛场
		for (ArenaBO aBo : arenaBOs) {
			if (null == aBo)
				continue;
			//添加到比赛场列表中
			this.arenaMap.put(aBo.getId(), aBo);			
			arenaPlayerBOs = BM.getBM(ArenaPlayerBO.class).findAll("aid",aBo.getId());
			if (null == arenaPlayerBOs)
				continue;
			it = arenaPlayerBOs.iterator(); // 创建迭代器
			while (it.hasNext()) { // 循环遍历迭代器
				fBo = it.next();
				if (fBo.getRound() == aBo.getArena_round()) {
					//加入比赛场
					this.addPlayerArena(fBo.getPid(),aBo.getId(),false);
				}
				
			}	
		}
		initSyncTask();
	}
		
	
    /**
     * 初始化比赛场线程
     * 开启同步线程，检查比赛开始时间
     */
    public void initSyncTask() {
        SyncTaskManager.task(new SyncTask() {

            @Override
            public void run() {
                int wait = INTERVAL;
                try {
                    wait = process();
                } catch (Exception e) {
                    CommLogD.error("ArenaMgr.initSyncTask", e);
                }
                SyncTaskManager.task(this, wait);
            }
        }, INTERVAL);
    }
    
    /**
     * 处理过程
     * @return
     */
    public int process() {
        int curSec = CommTime.nowSecond();
        // 计算分钟数，尾数
    	int minute = CommTime.getTodayMinute() % 10;
    	//秒级时间 检查30秒内开始的比赛 并且通知参加这些赛事的玩家
    	this.secTime(curSec);
    	if (0 == minute) {
    		//10分钟，按比赛场时间分组
    		this.timeGroupingBy(curSec);
    	}
    	
        int wait = 30;
        
        int next = (curSec + 30) % 60;
        // 保证触发每30秒的刷新
        if (next != 0 && next < 30) {
            wait = 30 - next;
        }
        return wait * 1000;
    }
	
	/**
	 * 创建比赛场
	 */
	public void createArena (ArenaBO arenaBO) {
		try {
			lock();
			if (null == arenaBO)
				return;
			this.arenaMap.put(arenaBO.getId(), arenaBO);
		} finally {
			unlock();
		}
	}
	
	/**
	 * 结束比赛场
	 */
	public void removeArena (long aid) {
		try {
			lock();
			if(!this.arenaMap.containsKey(aid))
				return;
			ArenaBO aBo = this.arenaMap.get(aid);
			// 清空所有用户的比赛场状态
			this.cleanAllPlayerArenaState(aBo);
			// 结束赛场
			this.closeArena(aBo);
			
		} finally {
			unlock();
		}	
	}
	
	
	/***
	 * 删除比赛场
	 * @param aid
	 */
	public boolean deleteArena (long aid) {
		ArenaBO aBo = this.arenaMap.get(aid);
		// 检查比赛场是否存在
		if (null == aBo) {
			return false;
		}
		// 检查比赛场状态是否等待状态
		if (aBo.getArenaState() == ArenaStateEnum.START.value()) {
			return false;
		}
		// 获取剩余的玩家列表
		List<Long> pidList = this.queryArenaPlayer(aBo.getId());
		if (pidList != null && pidList.size() > 0) {
			// 玩家列表 存在 并且 > 0
			// 遍历出玩家
			Player player =null;
			for (Long cleanPid : pidList) {
				player = PlayerMgr.getInstance().getPlayer(cleanPid);
				if (player == null)
					continue;
				// 清空玩家状态
				player.getFeature(PlayerArena.class).deleteArenaQuitEnroll(aBo);
				player.getFeature(PlayerArena.class).cleanPlayerArena();
				
			}
		}
		// 移除玩家列表
		this.arenaListMap.remove(aBo.getId());
		// 移除赛场的房间配置
		this.arenaGameMap.remove(aBo.getId());
		// 删除数据库中，所有当前赛事的玩家
		HashMap<String, Object> conditions = new HashMap<>();
		conditions.put("aid", aBo.getId());
		BM.getBM(ArenaPlayerBO.class).delAll(conditions);	
		aBo.del();
		this.arenaMap.remove(aBo.getId());
		return true;
	}
	
	
	/**
	 * 结束赛场
	 * @param aBo
	 */
	public void closeArena (ArenaBO aBo) {
		// 比赛场开赛类型，如果是 人数开赛
		if (aBo.getArenaStartType() == ArenaStartEnum.NUMBER.value()) {
			// 时间开赛，时间类型 每日或者每周。
			aBo.saveArenaState(ArenaStateEnum.WAIT.value());
			aBo.saveArena_round(aBo.getArena_round()+1);
			return ;
		}
		// 如果是时间开赛，时间类型是正常。
		if (aBo.getStart_time_type() == StartTimeTypeEnum.Normal.value()) {
			//通过 竞技场ID,修改竞技场状态
			aBo.saveArenaState(ArenaStateEnum.END.value());
			aBo.saveClose_time(CommTime.nowSecond());
			this.arenaMap.remove(aBo.getId());
			return;
		}
	
		if (aBo.getStart_time_type() == StartTimeTypeEnum.Everyday.value()) {
			// 每日开赛
			aBo.saveStartCondition(CommTime.getDayAfter(aBo.getStartCondition()));
		} else  if (aBo.getStart_time_type() == StartTimeTypeEnum.Weekly.value()) {
			// 每周开赛
			aBo.saveStartCondition(CommTime.getWeekAfter(aBo.getStartCondition()));
		}
		
		// 时间开赛，时间类型 每日或者每周。
		aBo.saveArenaState(ArenaStateEnum.WAIT.value());
		aBo.saveArena_round(aBo.getArena_round()+1);
	}
	
	/**
	 * 清空所有用户的比赛场状态
	 */
	private void cleanAllPlayerArenaState (ArenaBO aBo) {
		// 获取剩余的玩家列表
		List<Long> pidList = this.queryArenaPlayer(aBo.getId());
		if (pidList != null && pidList.size() > 0) {
			// 玩家列表 存在 并且 > 0
			// 遍历出玩家
			Player player = null;
			for (Long cleanPid : pidList) {
				player = PlayerMgr.getInstance().getPlayer(cleanPid);
				if (player == null)
					continue;
				// 清空玩家状态
				player.getFeature(PlayerArena.class).cleanPlayerArena();
				// 移除玩家项
				this.arenaPalyerMap.remove(cleanPid);
				player.pushProto(SArena_End.make(aBo.getId(),aBo.getArenaName()));
			}
		}
		// 移除玩家列表
		this.arenaListMap.remove(aBo.getId());
		// 移除赛场的房间配置
		this.arenaGameMap.remove(aBo.getId());
		// 删除数据库中，所有当前赛事的玩家
		HashMap<String, Object> conditions = new HashMap<>();
		conditions.put("aid", aBo.getId());
		conditions.put("round", aBo.getArena_round());
		BM.getBM(ArenaPlayerBO.class).delAll(conditions);	
	}
	
	
	
	
	/**
	 * 加入比赛场
	 * @param pid 用户ID
	 * @param aid 比赛场ID
	 */
	public boolean addPlayerArena (long pid,long aid,boolean isBO) {
		ArenaBO aBo = null;
		try {
			lock();
			
			Player player = PlayerMgr.getInstance().getPlayer(pid);
			if (player == null)
				return false;
			aBo= this.arenaMap.get(aid);
			if (null == aBo)
				return false;
			if (aBo.getArenaState() != ArenaStateEnum.WAIT.value())
				return false;
			//设置玩家比赛场的状态
			PlayerArena pArena= player.getFeature(PlayerArena.class);
			pArena.setPlayerArena(aid, aBo.getStartCondition(), aBo.getArenaStartType(),aBo.getArena_round(),aBo.getArenaName());
			//-------------------
			//添加到数据库中
			if (isBO) {
				this.insertArenaPlayer(pid,aid,aBo.getArena_round());
			}
			//-------------------
			//key玩家:value比赛场
			this.arenaPalyerMap.put(pid, aid);
			this.addPlayerList(pid,aid);
			return true;
		} finally {
			unlock();
			if (null != aBo) {
			//检查是否人数开赛
				if (ArenaStartEnum.NUMBER.value() == aBo.getArenaStartType()) {
					//检查 参赛人数 == 预定条件
					if (this.queryArenaPlayer(aid).size() == aBo.getStartCondition()) {
						//开始比赛
						this.stratArena(aBo);
					}	
				}
			}
		}


	}
	
	/**
	 * 退出比赛场
	 * @param pid 用户ID
	 */
	public void removePlayerArena  (long pid,boolean isBO) {
		try {
			lock();
			//是否有该玩家
			if (0L == pid)
				return;
			Player player = PlayerMgr.getInstance().getPlayer(pid);
			if (player == null)
				return;
			//检查玩家比赛状态，并获取比赛场ID
			PlayerArena pArena= player.getFeature(PlayerArena.class);
			ArenaBO aBo= arenaMap.get(pArena.getAid());
			if (null == aBo)
				return;
			if (aBo.getArenaState() != ArenaStateEnum.WAIT.value())
				return;
			
			//清除玩家比赛场状态
			if(isBO) {
				this.deleteArenaPlayer(pid,pArena.getAid(),pArena.getRound());
			}
			//-----------------
			this.removePlayerList(pid,pArena.getAid());
			this.arenaPalyerMap.remove(pid);
			pArena.cleanPlayerArena();
			//移除数据库中的数据
		} finally {
			unlock();
		}
	}
	
	/**
	 * 清空玩家参赛信息
	 * @param pid 用户ID
	 */
	public void cleanPlayerArena  (long pid) {
		try {
			lock();
			//是否有该玩家
			if (0L == pid)
				return;
			Player player = PlayerMgr.getInstance().getPlayer(pid);
			if (player == null)
				return;
			//检查玩家比赛状态，并获取比赛场ID
			PlayerArena pArena= player.getFeature(PlayerArena.class);
			//-----------------
//			player.pushProto(SArena_End.make(pArena.getAid(),pArena.getName()));
			this.removePlayerList(pid,pArena.getAid());
			this.arenaPalyerMap.remove(pid);
			pArena.cleanPlayerArena();
			
			//移除数据库中的数据
		} finally {
			unlock();
		}
	}

	
	

	
	/**
	 * 增加用户列表
	 * @param pid 用户ID
	 * @param aid 赛场ID
	 */
	public void addPlayerList (long pid,long aid) {
		if (this.arenaListMap.containsKey(aid)) {
			List<Long> pidList = this.arenaListMap.get(aid);
			pidList.add(pid);
			this.arenaListMap.put(aid, pidList);
		} else {
			List<Long> pidList = new ArrayList<Long>();
			pidList.add(pid);
			this.arenaListMap.put(aid, pidList);
		}
	}
	
	/**
	 * 移除用户列表
	 * @param pid 用户ID
	 * @param aid 赛场ID
	 */
	public void removePlayerList (long pid,long aid) {
		if (this.arenaListMap.containsKey(aid)) {
			List<Long> pidList = this.arenaListMap.get(aid);
			pidList.remove(pid);
			this.arenaListMap.put(aid, pidList);
		}
	}
	
	/**
	 * 查询所有未开赛的比赛场
	 * @return
	 */
	public List<ArenaBO> queryAllArena () {
		return new ArrayList<ArenaBO>(this.arenaMap.values());
	}

	/**
	 * 查询指定比赛场的玩家
	 * @param aid 赛场ID
	 * @return
	 */
	public List<Long> queryArenaPlayer(long aid) {
		List<Long> pidLists = this.arenaListMap.get(aid);
		if(null == pidLists)
			return new ArrayList<>();
		return Collections.unmodifiableList(pidLists);
	}	
	
	/**
	 * 按比赛场游戏类型分组
	 * 
	 * @param courtType 赛场类型 1：大众场，2：专属场
	 * @param gameType 游戏类型 
	 * @return
	 */
	public List<ArenaBO> gameTypeGroupingBy (int courtType,int gameType) {
		List<ArenaBO> courtTypeList = null;
		
		if (courtType == ArenaTypeEnum.Public.value()) {
			courtTypeList = this.queryAllPublicArenaList();
			// 查询所有大众场赛场列表是否存在。
			if (null == courtTypeList)
				return null;
			// 查询所有等待的大众场列表。
			Map<Integer, List<ArenaBO>> collect = courtTypeList.stream().collect(Collectors.groupingBy(ArenaBO::getGameType));
			// 检查通过游戏类型分组，是否存在。
			if (null == collect)
				return null;
			// 通过指定的游戏类型获取赛场列表。
		    return collect.get(gameType);
		} else {
			// 查询所有等待的专属场列表。
			courtTypeList = this.queryAllExclusiveArenaList();
			// 查询所有专属场赛场列表是否存在。
			if (null == courtTypeList)
				return null;
			// 获取专属场列表
			return courtTypeList;
		}
	}

	/**
	 * 查询所有等待的大众场列表
	 * @return
	 */
	private List<ArenaBO> queryAllPublicArenaList () {
		// 获取所有比赛场列表
		List<ArenaBO> queryAllArenas = queryAllArena();
		// 检查比赛场列表是否存在
		if (null == queryAllArenas)
			return null;
		// 筛选出所有等待状态的比赛场
		Map<Boolean, List<ArenaBO>> arenaMap = queryAllArenas
				.stream()
				.collect(
						Collectors.partitioningBy(
								e -> e.getArenaState() == ArenaStateEnum.WAIT.value() && e.getArenaType() == ArenaTypeEnum.Public.value()));
		// 检查是否存在
		if (null == arenaMap)
			return null;
		queryAllArenas = null;
		// 获取所有等待的列表
		return arenaMap.get(true);
	}

	
	/**
	 * 查询所有等待的专属场列表
	 * @return
	 */
	private List<ArenaBO> queryAllExclusiveArenaList () {
		// 获取所有比赛场列表
		List<ArenaBO> queryAllArenas = queryAllArena();
		// 检查比赛场列表是否存在
		if (null == queryAllArenas) {
			return null;
		}
		// 筛选出所有等待状态的比赛场
		Map<Boolean, List<ArenaBO>> arenaMap = queryAllArenas
				.stream()
				.collect(
						Collectors.partitioningBy(
								e -> e.getArenaState() == ArenaStateEnum.WAIT.value() && e.getArenaType() == ArenaTypeEnum.Exclusive.value()));
		// 检查是否存在
		if (null == arenaMap)
			return null;
		queryAllArenas = null;
		// 获取所有等待的列表
		return arenaMap.get(true);
	}

	
	
	
	/**
	 * 通过比赛场Id,获取比赛场
	 * @param aid 赛场ID
	 * @return
	 */
	public ArenaBO getArenaBO (long aid) {
		return this.arenaMap.get(aid);
	}

	/**
	 * 获取玩家的比赛场Id
	 * @param pid 用户ID
	 * @return
	 */
	public long getArenaId (long pid) {
		return this.arenaPalyerMap.get(pid);
	}
	
	/**
	 * 添加 参赛成员
	 * @param aid
	 * @param pid
	 */
	public void insertArenaPlayer(long pid ,long aid,int round) {
		ArenaPlayerBO aPlayerBO = new ArenaPlayerBO();
		aPlayerBO.setAid(aid);
		aPlayerBO.setPid(pid);
		aPlayerBO.setRound(round);
		aPlayerBO.setUpdateTime(CommTime.nowSecond());
		aPlayerBO.insert();
		this.arenaPlayerMap.put(pid, aPlayerBO);
		aPlayerBO = null;
	}
	
	/**
	 * 删除 参赛成员
	 * @param pid
	 * @param aid
	 */
	public void deleteArenaPlayer(long pid ,long aid,int round) {
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("pid", pid);
		conditions.put("aid", aid);
		conditions.put("round", round);
		BM.getBM(ArenaPlayerBO.class).delOne(conditions);
	}
	
	/**
	 * 按比赛场时间分组
	 * @return
	 */
	public void timeGroupingBy (int time) {
		// 查询出所有比赛场
		List<ArenaBO> times = queryAllArena();
		if (null == times || times.size() <= 0)
			return;
		// 分组筛选出,按时间比赛
        Map<Integer, List<ArenaBO>> arenaStartTypeMap= times.stream().collect(Collectors.groupingBy(ArenaBO::getArenaStartType));
		if (null == arenaStartTypeMap)
			return;
		//检查是否有 时间开赛类型的 比赛场
		if (!arenaStartTypeMap.containsKey(ArenaStartEnum.TIME.value()))
			return;
		// 分数按时间筛选
		List<ArenaBO> aBOs = arenaStartTypeMap.get(ArenaStartEnum.TIME.value());
        Map<Integer, List<ArenaBO>> collect = aBOs.stream().collect(Collectors.groupingBy(ArenaBO::getStartCondition));
        // 按照开赛时间分组
        if (null == collect)
        	return;
        // 获取 arenaStartTypeMap 的 keySet 
        // 遍历出所有的 时间列表
        List<ArenaBO> arenaBOs = null;
        for (Integer keyTime : collect.keySet()) {
        	// 计算时间差(分钟) 
        	int minTime = CommTime.minTimeDifference(keyTime);
        	arenaBOs = collect.get(keyTime);
        	// 比赛场列表，并且检查是否为Null
    		if (null == arenaBOs)
    			continue;
    		// 30 分钟，20 分钟，10 分钟 
        	if (minTime == MIN_THIRTY || minTime == MIN_TWENTY || minTime == MIN_TEN) {
        		if (minTime == MIN_TEN) {
        			this.minArenaMap.put(keyTime, arenaBOs);
        		}
        		this.timeNotice(arenaBOs,EnrollEnum.ENROLL,minTime,ArenaTimeEnum.MIN);
        	} else if (minTime == 0) {
        		this.stratArenaList(arenaBOs);
        	} 
        }
        times = null;
        arenaStartTypeMap = null;
        aBOs = null;
        collect = null;
        arenaBOs = null;
	}
	
	/**
	 * 开始比赛
	 * 比赛场-列表
	 */
	public void stratArenaList (List<ArenaBO> arenaBOs) {
		List<Long> aPidList = null;
		
		
		ArenaBO aBo = null;
		for(Iterator<ArenaBO> aBoIt=arenaBOs.iterator();aBoIt.hasNext();){
			aBo = aBoIt.next();
			if (null == aBo) {
				//TODO 通知无法开赛，返回 报名费用
				continue;
			}
			//如果比赛场开始，则无法再次开始
			if (aBo.getArenaState() == ArenaStateEnum.START.value() || aBo.getArenaState() == ArenaStateEnum.END.value()) {
				//TODO 通知无法开赛，返回 报名费用.
				continue;
			}
			
			if (aBo.getArenaState() == ArenaStateEnum.WAIT.value()){
				//获取比赛场中所有参赛人员
				aPidList = queryArenaPlayer(aBo.getId());
				if (null == aPidList || aPidList.size() <= 0) {
					//TODO 通知无法开赛，返回 报名费用
					removeArena(aBo.getId());
					continue;
				}
				//更改比赛场状态为开始状态
				aBo.saveArenaState(ArenaStateEnum.START.value());
				//游戏开始配置
				BaseArenaGame arenaGame = createArenaGame(aBo);
				if (null == arenaGame) {
					//TODO 通知无法开赛，返回 报名费用
					removeArena(aBo.getId());
					continue;
				}
				//游戏开始配置
				this.addArenaGameMgr(aBo.getId(),arenaGame);
			}
		}
		arenaBOs.clear();
		aPidList = null;
	}
	
	
	/**
	 * 开始比赛
	 * 比赛场-单场
	 */
	public void stratArena (ArenaBO aBo) {
		List<Long> aPidList = null;
		//如果比赛场开始，则无法再次开始
		if (aBo.getArenaState() == ArenaStateEnum.START.value() || aBo.getArenaState() == ArenaStateEnum.END.value()) {
			//TODO 通知无法开赛，返回 报名费用
			return;
		}
		
		//打散成员
		if (aBo.getArenaState() == ArenaStateEnum.WAIT.value()){
			//获取比赛场中所有参赛人员
			aPidList = this.queryArenaPlayer(aBo.getId());
			if (null == aPidList || aPidList.size() <= 0) {
				//TODO 通知无法开赛，返回 报名费用
				removeArena(aBo.getId());
				return;
			}
			//更改比赛场状态为开始状态
			aBo.saveArenaState(ArenaStateEnum.START.value());
			BaseArenaGame arenaGame = createArenaGame(aBo);
			if (null == arenaGame) {
				//TODO 通知无法开赛，返回 报名费用
				removeArena(aBo.getId());
				return;
			}
			//游戏开始配置
			this.addArenaGameMgr(aBo.getId(),arenaGame);
			arenaGame = null;
		}
		aBo = null;
		aPidList = null;
	}

	/**
	 * 创建公共赛事
	 * @param aBo
	 * @return
	 */
	private BaseArenaGame createArenaGame (ArenaBO aBo) {
		// 实例化-比赛场创建工程
		ArenaConcreteCreator arenaFactory = new ArenaConcreteCreator();
		// 比赛场-赛制 赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛
		FormatTypeEnum fTypeEnum = FormatTypeEnum.valueOf(aBo.getFormat_type());
		if (FormatTypeEnum.Not.equals(fTypeEnum))
			return null;
		// 创建
		BaseArenaGame bArenaGame = arenaFactory.createProduct(ArenaGameClass.getClassName(fTypeEnum));
		// 初始化
		bArenaGame.init(aBo, this.queryArenaPlayer(aBo.getId()));
		arenaFactory = null;
		return bArenaGame;
		
		
	}
	
	/**
	 * 秒级时间
	 * 检查30秒内开始的比赛
	 * 并且通知参加这些赛事的玩家
	 * @param time
	 */
	public void secTime (int time) {
		//是否有时间分组或者时间分组数量<=0
		if (null == this.minArenaMap || this.minArenaMap.size() <= 0)
			return;		
		// 获取玩家分组的时间列表
		List<Integer> minTimes = new ArrayList<Integer>(this.minArenaMap.keySet());
		// 遍历出所有时间分组
		for (Integer timeSec : minTimes) {
			// 检查出 当前时间和开赛时间差 <= 30 秒的所有比赛场
			if (CommTime.secondTimeDifference(time, timeSec) <= SECOND_THIRTY) {
				// 通知30秒内开赛的玩家
	        	this.timeNotice(this.minArenaMap.get(timeSec),EnrollEnum.ENROLL,SECOND_THIRTY,ArenaTimeEnum.SEC);
	        	// 移除分组
	        	this.minArenaMap.remove(timeSec);
			}
		}
		minTimes.clear();
	}
	
	/**
	 * 时间通知
	 * @param aBos 比赛场列表
	 * @param eEnum 报名状态
	 * @param timeNum 时间 
	 * @param aTimeEnum 时间类型
	 */
	private void timeNotice (List<ArenaBO> aBos,EnrollEnum eEnum,int timeNum,ArenaTimeEnum aTimeEnum) {
		//检查比赛场列表
		if (null == aBos)
			return; 
		List<Long> aPidList = null;
		PlayerArena pArena = null;
		PlayerRoom pRoom = null;
		Player player = null;
		EnrollEnum enrollEnum = null;
		//遍历比赛场列表
		for (ArenaBO aBo : aBos) {			
			//获取比赛场中所有参赛人员
			aPidList = new ArrayList<>(this.queryArenaPlayer(aBo.getId())) ;

			//遍历通知所有人
			for (long pid :aPidList) {
				//通过pid获取在线玩家
				player = PlayerMgr.getInstance().getPlayer(pid);
				if (null == player) {
					continue;
				}
				// 获取玩家参加的比赛场信息
				pArena = player.getFeature(PlayerArena.class);
				// 获取玩家的当前房间信息
				pRoom = player.getFeature(PlayerRoom.class);
				//获取玩家的状态
				enrollEnum = pArena.getEnrollState();
				
			
				if (ArenaTimeEnum.SEC.equals(aTimeEnum)) {
					// 如果开赛前30秒玩家，还处于房间中则自动取消报名
					if (pRoom.getCurRoomID() > 0L) {
						// 取消报名 如果比赛已经开始,你已经加入比赛，则无法取消比赛。
						pArena.quitEnroll(new WebSocketRequestDelegate());
					}
				}else if (enrollEnum.equals(eEnum)) {
					//如果玩家状态符合
					player.pushProto(SArena_TimeNotice.make(aBo.getArenaName(),aTimeEnum, timeNum));
				} else {
					//如果玩家不在报名状态，则移除玩家
					ArenaMgr.getInstance().removePlayerArena(pid, true);	
				}
			}
		}
	}

	/**
	 * 首先，通知所有参赛人员开始游戏。
	 * 1、创建房间，
	 * @return 
	 */
	public BaseArenaGame getArenaGameInfoMgr (long aid) {
		return this.arenaGameMap.get(aid);
	}
	
	/**
	 * 通过 比赛场Key 
	 */
	public ArenaBO getArenaKey(int arenaKey) {
		 List<ArenaBO> arenaList = this.queryAllArena();
		 if (null == arenaList)
			 return null;
		Map<Integer, List<ArenaBO>> exclusiveKeyMap = arenaList.stream().collect(Collectors.groupingBy(ArenaBO::getExclusiveKey));
		// 检查是否有赛事
		if (null== exclusiveKeyMap) {
			arenaList = null;
			return null;
		}
		List<ArenaBO> aBoList = exclusiveKeyMap.get(arenaKey);
		// 检查比赛场是否存在或者是否 <= 0
		if (null == aBoList || aBoList.size() <= 0) {
			exclusiveKeyMap =null;
			arenaList = null;
			return null;
		}
		exclusiveKeyMap =null;
		arenaList = null;
		return aBoList.get(0);
	}

}
