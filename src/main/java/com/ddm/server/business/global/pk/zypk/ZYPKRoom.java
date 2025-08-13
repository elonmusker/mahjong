package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Record;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Set;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.*;
import com.ddm.common.proto.c2s.iclass.S1102_EnterRoom;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.zypk.CZYPK_Zhuang;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_Cfg;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_RoomEnd;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.entity.GameJson;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.delegate.PockerRoom;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class ZYPKRoom<T> extends PockerRoom<T> {
	public ZYPKRoom_Cfg cfg; //创建配置
	public List<ZYPKRoomSet > historySet = new ArrayList<>(); // 历史局
	public ZYPKRoomSet curSet = null; // 当前局
	private ArrayList<Long>  m_XiPaiPidList = new ArrayList<Long>(); //洗牌pid 大于0标识洗牌玩家pid
	private ZYPKConfigMgr configMgr = new ZYPKConfigMgr();
	private ZYPK_Zhuang zhuangZYPK = ZYPK_Zhuang.Luan;
	//时间的检测
	private int m_createSecTime = 0;
	private int setNum = 0;
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void createInit(long ownerID, String key) {
		
		// TODO 自动生成的方法存根
		this.cfg = (ZYPKRoom_Cfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();
		this.m_createSecTime = CommTime.nowSecond();
		this.m_posMgr = new ZYPKRoomPosMgr(this);
		
		ZYPKRoomPos<?> pos = (ZYPKRoomPos<?>) this.m_posMgr.getPos(0);
		pos.setReady(true);
		pos.setPosGameTime();
		//将配置转成JSON
		GameJson<ZYPKRoom_Cfg> gameJson = new GameJson<ZYPKRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(ZYPKRoom_Cfg.class);
			
		
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setOwnner(getOwnerID());
		m_GameRoomBO.setSetCount(this.getCount());
		m_GameRoomBO.setPlayerNum(this.getPlayerNum());
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
		m_GameRoomBO.setGameType(getGameType().value());
		m_GameRoomBO.setRoomType(this.bRoomConfigure.getPrizeType().value());
		m_GameRoomBO.setRoomKey(key);
		m_GameRoomBO.setType(ClassType.PK.value());
		m_GameRoomBO.insert_sync();		
	}

	@Override
	public int getHistorySet() {
		return historySet.size();
	}

	@Override
	public long getRoomID() {
		return m_GameRoomBO.getId();
	}

	@SuppressWarnings("unchecked")
	@Override
	public T getCurSet() {
		return (T) this.curSet;
	}

	@Override
	public boolean getCurSetUpdate(int sec) {
		return curSet.update(sec);
	}

	@Override
	public void startNewSet() {
		this.curSetID++;
			
		this.curSet = this.createSet();
		
		// 每个位置，清空准备状态
		getPosMgr().clearReady();
	}
	
	//创建set
	public ZYPKRoomSet createSet(){
		ZYPKRoomSet set = new ZYPKRoomSet( this);
		return set;
	}

	@Override
	public void addHistorySet() {
		if (!historySet.contains(curSet))
			historySet.add(curSet);
	}

	@Override
	public void startGameBase(WebSocketRequest request, long pid, RoomPosMgrDelegateAbstract<?> posMgr) {
		
	}

	@Override
	public void cancelTrusteeship(RoomPosDelegateAbstract<?> pos) {
		
	}

	@Override
	public void roomTrusteeship(int pos) {
	}
	
	// 每200ms更新1次
	public synchronized boolean update() {
		lock();

		boolean isClosed = false;
		int curSec = CommTime.nowSecond();

		//检查所有玩家的房卡
		if (CommTime.secondTimeDifference(this.m_createSecTime, curSec) >= 30) {
			this.m_createSecTime = CommTime.nowSecond();
			//检查时间和房卡并且扣除
			checkTimeRoomCard();
			
		}
		
		// 检测房间是否过期
		switch (this.getState()) {
		case Init:
			// 房间超时
//			if (curSec - this.m_createSec >= m_RoomSurvivalTime) {
//				doDissolveRoom(false);
//			}
			break;
		case Playing:

			// 正在解散中
			if (null != this.m_dissolveRoom) {

				// 设置托管状态，发起解散
//				this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Dissolve);
				boolean needDissolve = this.m_dissolveRoom.isDelay(curSec) || this.isAllAgree() ;
				if (needDissolve) {					
//					this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Wait);
					doDissolveRoom(false);
					break;
				}
			}
			// 第一局
			if (null == this.getCurSet()) {
				this.startNewSet();
				break;
			}
			// 检查用户超时
//			getPosMgr().checkOverTime(this.m_trusteeship.getServerTrusteeshipTime());
			
			// 当前局
			boolean isSetClosed = this.getCurSetUpdate(curSec);
			if (isSetClosed) {
				// 添加历史局
				addHistorySet();

				// room超时，不进行下一局
				if(this.CheckRoomLifeTime()) break;
				
				//满足其他条件时结束掉
				if(this.endRoomConditon()){
					this.endRoom();
					break;
				}
				
				// 房间满局
				if (this.getCurSetID() >= getCount()) {
					this.endRoom();
					break;
				}

				// 设置托管状态，继续游戏
//				this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Continue);

				// 新一局大家都准备好了
				if (this.isContinueGame()) {
//					this.m_trusteeship.setTrusteeshipState(TrusteeshipState.Wait);
					this.startNewSet();
					break;
				}
			}
			break;
		case End:
			boolean needClose = curSec - this.getCreateSec() >= m_RoomCloseTime;
			if (needClose) {
				isClosed = true;
			}
//			this.m_trusteeship.setTrusteeshipState(TrusteeshipState.End);
			break;
		default:
			isClosed = true;
			break;
		}

		unlock();
		return isClosed;
	}

	

	@SuppressWarnings("unchecked")
	@Override
	public void setEndRoom() {
		// 房间管理注销
		ZYPKRoomRecord record = null;
		
		if (this.setNum > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (ZYPKRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			ZYPKRoom_Record sRecord = record.getShortInfo();	
			sRecord.recordPosInfosList = this.getRecordPosInfoList();
			sRecord.players = (List<ShortPlayer>) ((ArrayList<ShortPlayer>) this.getPosMgr().getShortPlayerList()).clone();
			if (null != sRecord) {
				String playerList = new Gson().toJson(this.getPosMgr().getShortPlayerList());
				m_GameRoomBO.savePlayerList(playerList);
			}
			
			sRecord.setCnt = this.getHistorySet();
			notify2All(SZYPK_RoomEnd.make(sRecord/*, records*/));
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}		

		
		
	}
	

	@Override
	public void calcEnd() {
		
	
		GameRoomPlayerBO roomPlayerBO = null;
		for (RoomPosDelegateAbstract<?> pos: getPosMgr().posList){
			roomPlayerBO = new GameRoomPlayerBO();
			roomPlayerBO.setPointChg(pos.point);
			roomPlayerBO.setPid(pos.pid);
			roomPlayerBO.setRoomID(getRoomID());
			roomPlayerBO.setRoomType(getPrizeType().value());
			roomPlayerBO.setType(ClassType.PK.value());
			roomPlayerBO.insert();
		}
		
		if (null != this.m_GameRoomBO) {
//			SPDK_RoomEndResult sEndResult =  getRoomEndResult();
//			if (null != sEndResult) {
//				String gsonEndResult = new Gson().toJson(sEndResult);
//				this.m_GameRoomBO.setDataJsonRes(gsonEndResult);
//			}
		}
		String playerPosList = new Gson().toJson(getPosMgr().getRoomPlayerPosList());
		int num = ((ZYPKRoomPosMgr<?>)this.getPosMgr()).getPlayTheGameNum();
		this.m_GameRoomBO.setPlayerNum(num);
		this.m_GameRoomBO.setPlayerList(playerPosList);
		this.m_GameRoomBO.setEndTime(CommTime.nowSecond());
		this.m_GameRoomBO.saveAll();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SZYPK_GetRoomInfo ret = new SZYPK_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		ret.cfg = this.cfg; // 开房配置
		
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new ZYPKRoom_Set<Object>(); // 当前局的信息
		}
		
		return (T) ret;
	}

	@SuppressWarnings({"unused" })
	@Override
	public T getRecord() {
//		List<PDKRoom_SetEnd> records = new ArrayList<>();
		for (ZYPKRoomSet set : historySet)
		{
//			records.add(set.getNotify_setEnd());
		}
		return null;
	}



	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		}else {
			this.curSet = (ZYPKRoomSet) curSet;	
		}
	}

	@Override
	public S1102_EnterRoom getEnterRoomInfo() {
		// TODO 自动生成的方法存根
		return S1102_EnterRoom.make(this.getRoomID(), 0, this.getGameType(), 0);
	}
	

	
	/*
	 * 加入房间的其他条件 条件不满足不进入
	 * */
	@Override
	public boolean enterRoomOtherCondition(long pid){
		if (this.cfg.playerNum >= 8) {
			this.cfg.isKeptOutAfterStartGame = false;
		} else {
			this.cfg.isKeptOutAfterStartGame = true;
		}
		
		if(this.cfg.isKeptOutAfterStartGame && this.getState() != RoomState.Init) {
			return false;
		}
		return true;
	}
	
	
	/*
	 * 主动离开房间的其他条件 条件不满足不退出
	 * */
	@Override
	public boolean exitRoomOtherCondition(WebSocketRequest request, long pid, int posIndex){
//		if(PrizeType.Gold == this.getPrizeType())  return true;
		// 玩家玩过游戏就不能离开
		ZYPKRoomPos<?> pos = (ZYPKRoomPos<?>) this.m_posMgr.getPos(posIndex);
		if (pos != null && pos.isPlayTheGame()) {
			request.error(ErrorCode.ExitROOM_ERROR, "pos.isPlayTheGame():" + pos.isPlayTheGame());
			return false;
		}
		return true;
	}

	/**
	 * 开始游戏的其他条件 条件不满足不进入
	 * */
	public boolean startGameOtherCondition(WebSocketRequest request, long pid) {
		int count = 0;
		boolean isQ = false;
		List<Integer> posList = new ArrayList<Integer>();
		for(RoomPosDelegateAbstract<?> pos : this.getPosMgr().posList){
			if (pos.posID == this.getDPos()) {
				isQ = true;
			}
			if(pos.isReady){
				count++;
			}
			
			ZYPKRoomPos<?> zRoomPos = (ZYPKRoomPos<?>) pos;
			if (zRoomPos.pid <= 0L) 
				continue;
			// 检查玩家是否房卡不足
			if (!zRoomPos.checkEnoughRoomCard()) {
				posList.add(zRoomPos.posID);
			}
			
		}
		
		if (!isQ) {
			request.error(ErrorCode.NotFind_Pos, "ready player is last two!");
			return false;
		}
		if(count < 2){
			request.error(ErrorCode.NotAllow, "ready player is last two!");
			return false;
		}
		
		if (posList.size() > 0) {
			request.error(ErrorCode.NotEnough_CheckRoomCard, posList.toString());
			return false;
		}
		
		return true;
	}

	//解散房间
	@Override
	public  boolean isAllAgree(){
		return this.m_posMgr.isAllAgreeEx(this.getPlayingCount());
	}

	
	//当前几个人在玩
	public int getPlayingCount(){
		int count = 0;
		if (this.curSet != null) {
			count = this.curSet.getPlayingCount();
		} else {
			count = this.getPlayerNum();
		}
		return count;
	}


	


	@Override
	public boolean onXiPai(long pid) {
		// TODO 自动生成的方法存根
		if(!m_XiPaiPidList.contains(pid)){
			m_XiPaiPidList.add(pid);
		}
		notify2All(SPlayer_XiPai.make(getRoomID(), pid, ClassType.PK));
		return true;
	}
	
	/**
	 * @param m_isXiPai 要设置的 m_isXiPai
	 */
	public boolean isXiPaiPid() {
		return m_XiPaiPidList.size() > 0;
	}

	/**
	 * @return m_XiPaiPidList
	 */
	public ArrayList<Long> geXiPaiPidList() {
		return m_XiPaiPidList;
	}
	
	/**
	 * @return m_XiPaiPidList
	 */
	public void clearXiPaiPidList() {
		m_XiPaiPidList.clear();
	}

	/**
	 * @return configMgr
	 */
	public ZYPKConfigMgr getConfigMgr() {
		return configMgr;
	}
	
	/*
	 * 玩法
	 * */
	public boolean isWanFaByType(ZYPK_AnNiu wanfa){
		return this.cfg.kexuanwanfa.contains(wanfa.value());
	}
	

	
	/**
	 * 获取房间人数
	 */
	@Override
	public int getPlayerNum() {
		return this.cfg.playerNum;
	}
	
	@Override
	public int getTimerTime() {
		return 500;
	}
	
	
	/**
	 * 是否选择该按钮
	 * @param anNiu
	 * @return
	 */
	public boolean isAnNiu (ZYPK_AnNiu anNiu) {
		return this.cfg.anNius.contains(anNiu.value());
	}
		
	/**
	 * 是否设置庄家
	 * @return
	 */
	public boolean isZhunag () {
		return this.cfg.zhuangJia == ZYPK_ZhuangSet.Zhuang.value();
	}
	
	/**
	 * 选庄
	 * @return
	 */
	public ZYPK_XuanZhuang xuanZhunag () {
		return ZYPK_XuanZhuang.valueOf(this.cfg.xuanZhuang);
	}

	/**
	 * 是否庄家控牌
	 * @return
	 */
	public boolean isZhuangkongPai () {
		return this.cfg.kongPai == ZYPK_KongPai.ZhuangJia.value();
	}

	/**
	 * 是否轮流操作
	 * @return
	 */
	public boolean isLunLiu () {
		return this.cfg.moShi == ZYPK_MoShi.Luan.value();
	}
	
	/**
	 * 获取理牌数
	 * @return
	 */
	public int getLiPaiNum() {
		return this.cfg.liPai;
	}
	
	/**
	 * 获取留牌数
	 * @return
	 */
	public int getLiuPaiNum() {
		return this.cfg.liuPai;
	}
	
	/**
	 * 获取筹码数
	 * @return
	 */
	public int getChouMaNum() {
		return this.cfg.chouMa;
	}
	
	/**
	 * 获取除牌列表
	 * @return
	 */
	public ArrayList<Byte> getChuPais() {
		return this.cfg.chuPais;
	}
	
	
	
	public ZYPK_Zhuang getZhuangZYPK() {
		return zhuangZYPK;
	}

	/**
	 * 庄家设置
	 * @param request
	 * @param onZhuang
	 */
	public void onZhuang(WebSocketRequest request, CZYPK_Zhuang onZhuang) {
		if (!this.isZhunag()) {
			request.error(ErrorCode.NotAllow, "!this.room.isZhunag() not null");
			return;
		}
		if (null == onZhuang) {
			request.error(ErrorCode.NotAllow, "CZYPK_Zhuang not null");
			return; 			
		}
		
		this.zhuangZYPK  = ZYPK_Zhuang.valueOf(onZhuang.opType);
		if (ZYPK_Zhuang.GuDing.equals(this.zhuangZYPK)) {
			this.setDPos(onZhuang.targetPos);
		} else if (ZYPK_Zhuang.Luan.equals(this.zhuangZYPK)) {
			this.setDPos(0);
		}
		
		if (null != this.curSet) {
			//如果有游戏，则进行棋牌。
			if (!this.curSet.xiPai(request)) 
				return;
		}
		
		
		request.response();
	}

	/**
	 * 检查时间和房卡并且扣除
	 */
	public void checkTimeRoomCard () {
		RoomPosMgrDelegateAbstract<?> roomPosMgrDelegateAbstract = this.getPosMgr();
		if (null == roomPosMgrDelegateAbstract)
			return;
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : roomPosMgrDelegateAbstract.posList) {
			if (null == roomPosDelegateAbstract)
				continue;
			if (roomPosDelegateAbstract.pid <= 0L)
				continue;
			ZYPKRoomPos<?> zRoomPos = (ZYPKRoomPos<?>) roomPosDelegateAbstract;
			zRoomPos.roomCard();
		}	
	}
	
	/**
	 * 检查是否有房卡不足的玩家
	 * @return
	 */
	public List<Integer> lackRoomCard () {
		List<Integer> posList = new ArrayList<Integer>();
		RoomPosMgrDelegateAbstract<?> roomPosMgrDelegateAbstract = this.getPosMgr();
		if (null == roomPosMgrDelegateAbstract) {
			return null;
		}
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : roomPosMgrDelegateAbstract.posList) {
			if (null == roomPosDelegateAbstract)
				continue;
			if (roomPosDelegateAbstract.pid <= 0L)
				continue;
			ZYPKRoomPos<?> zRoomPos = (ZYPKRoomPos<?>) roomPosDelegateAbstract;
			// 检查玩家是否房卡不足
			if (!zRoomPos.checkEnoughRoomCard()) {
				posList.add(zRoomPos.posID);
			}
		}
		return posList;
	}
	
	/**
	 * 设置配置
	 * @param cfg
	 */
	public void setCfg (ZYPKRoom_Cfg cfg) {
		this.cfg = cfg;
		this.getRoomConfigure().setRoomCfg(cfg);
		this.notify2All(SZYPK_Cfg.make(this.getRoomID(), cfg));
	}
	
	/**
	 * 获取玩家的分数信息
	 * @return
	 */
	protected List<ZYPKRoom_RecordPosInfo> getRecordPosInfoList() {
		List<ZYPKRoom_RecordPosInfo> sRecord = new ArrayList<ZYPKRoom_RecordPosInfo>();
		for(int i = 0; i < this.getPlayerNum() ; i++){
			ZYPKRoom_RecordPosInfo posInfo = new ZYPKRoom_RecordPosInfo();
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) this.getPosMgr().getPos(i);
			if (null == roomPos)
				continue;
			if (roomPos.pid <= 0)
				continue;
			if (roomPos.isPlayTheGame()) {
				posInfo.point = (roomPos.point - this.getChouMaNum());
			} else {
				posInfo.point = roomPos.point;
			}
			posInfo.pos = i;
			posInfo.pid = roomPos.pid;
			sRecord.add(posInfo);
		}
		return sRecord;
	}

	public void addCurSetID () {
		this.setNum++;
	}
	
	/**
	 * 获取局数
	 * @return
	 */
	public int getSetNum () {
		return this.setNum;
	}

	@Override
	public Object getRoomEndResult() {
		// TODO 自动生成的方法存根
		return null;
	}
	
	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
	}

	
}
