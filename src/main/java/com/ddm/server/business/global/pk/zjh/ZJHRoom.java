package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Record;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Set;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_SetEnd;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.pk.SPK_RoomEndResult;
import com.ddm.common.proto.c2s.iclass.zjh.SZJH_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.zjh.SZJH_RoomEnd;
import com.ddm.common.proto.c2s.iclass.zjh.SZJH_RoomRecord;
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

public class ZJHRoom<T> extends PockerRoom<T> {
	public ZJHRoom_Cfg cfg; //创建配置
	public List<ZJHRoomSet> historySet = new ArrayList<ZJHRoomSet>(); // 历史局
	public ZJHRoomSet curSet = null; // 当前局
	public final int maxCardCount = 3;
	private int callbacker = -1; //庄家备份 -1:标识没有庄家
	private ZJHConfigMgr configMgr = new ZJHConfigMgr();
	private ArrayList<Long>  m_XiPaiPidList = new ArrayList<Long>(); //洗牌pid 大于0标识洗牌玩家pid

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void createInit(long ownerID, String key) {
		
		// TODO 自动生成的方法存根
		this.cfg = (ZJHRoom_Cfg) this.bRoomConfigure.getRoomCfg();
			
		this.m_createSec = CommTime.nowSecond();
		
		
		this.m_posMgr = new ZJHRoomPosMgr(this);
		if (this.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
			this.m_posMgr.getPos(0).setReady(true);
		}
		
	
//		((ZJHRoomPosMgr<?>)this.m_posMgr).addEndPoint();
		((ZJHRoomPosMgr<?>)this.m_posMgr).addGold();
		
		//将配置转成JSON
		GameJson<ZJHRoom_Cfg> gameJson = new GameJson<ZJHRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(ZJHRoom_Cfg.class);
			
		
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.getCount());
		m_GameRoomBO.setPlayerNum(this.getMaxPlayerNum());
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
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
		this.curSet = null;
		this.curSet = new ZJHRoomSet(this);
		
		// 每个位置，清空准备状态
		getPosMgr().clearReady();	
	}
	

	@Override
	public void addHistorySet() {
		if (!historySet.contains(curSet)){
			historySet.add(curSet);
			m_GameRoomBO.saveEndTime(CommTime.nowSecond());
		}
	}

	@Override
	public void startGameBase(WebSocketRequest request, long pid, RoomPosMgrDelegateAbstract<?> posMgr) {

		
	}

	@Override
	public void cancelTrusteeship(RoomPosDelegateAbstract<?> pos) {
		this.curSet.roomTrusteeship(pos.posID);
	}

	@Override
	public void roomTrusteeship(int pos) {
		this.curSet.roomTrusteeship(pos);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void setEndRoom() {
		//如果没有玩过游戏的玩家退房卡
		this.giveBackOnMidWay();
		
		
	
		
		// 房间管理注销
		ZJHRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (ZJHRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			ZJHRoom_Record sRecord = record.getShortInfo();	
						
			sRecord.recordPosInfosList = this.getRecordPosInfoList();
			
			sRecord.players = (List<ShortPlayer>) ((ArrayList<ShortPlayer>) this.getPosMgr().getShortPlayerList()).clone();
			if (null != sRecord) {
				String playerList = new Gson().toJson(this.getPosMgr().getShortPlayerList());
				m_GameRoomBO.savePlayerList(playerList);
			}
			
			sRecord.setCnt = this.getHistorySet();
			notify2All(SZJH_RoomEnd.make(sRecord/*, records*/));
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}		
	}
	
	
	/*
	 * 满足条件时结束掉房间
	 * **/
	@Override
	public boolean endRoomConditon(){
		if(this.cfg.difen > 0){
			for (int i = 0; i < this.getPlayerNum(); i++) {
				if(!this.curSet.playingList.get(i)) continue;
				ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.getPosMgr().getPos(i);
				if(roomPos.point < 0) 
					return true;
			}
		}
		return false;
	}
	
	/*
	 * 加入房间的其他条件 条件不满足不进入
	 * */
	@Override
	public boolean enterRoomOtherCondition(long pid){
		if(this.cfg.gaojixuanxiang && this.getState() != RoomState.Init) {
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
		ZJHRoomPos<?> pos = (ZJHRoomPos<?>) this.m_posMgr.getPos(posIndex);
		if (pos != null && pos.isPlayTheGame()) {
			request.error(ErrorCode.ExitROOM_ERROR, "pos.isPlayTheGame():" + pos.isPlayTheGame());
			return false;
		}
		return true;
	}
	
	@Override
	public void calcEnd() {
		
		((ZJHRoomPosMgr<?>)this.m_posMgr).subEndPoint();
		((ZJHRoomPosMgr<?>)this.m_posMgr).subGold();
		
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
			SPK_RoomEndResult sEndResult =  getRoomEndResult();
			if (null != sEndResult) {
				String gsonEndResult = new Gson().toJson(sEndResult);
				this.m_GameRoomBO.setDataJsonRes(gsonEndResult);
			}
		}
		String playerPosList = new Gson().toJson(getPosMgr().getRoomPlayerPosList());
		int num = ((ZJHRoomPosMgr<?>)this.getPosMgr()).getPlayTheGameNum();
		this.m_GameRoomBO.setPlayerNum(num);
		this.m_GameRoomBO.setPlayerList(playerPosList);
		this.m_GameRoomBO.setEndTime(CommTime.nowSecond());
		this.m_GameRoomBO.saveAll();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SZJH_GetRoomInfo ret = new SZJH_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		
		ret.cfg = this.cfg; // 开房配置
		
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new ZJHRoom_Set(); // 当前局的信息
		}
		
		return (T) ret;
	}

	@SuppressWarnings({ "unchecked" })
	@Override
	public T getRecord() {
		List<ZJHRoom_SetEnd> records = new ArrayList<>();
		for (ZJHRoomSet set : historySet)
		{
			records.add(set.getNotify_setEnd());
		}
		return (T) SZJH_RoomRecord.make(records);
	}



	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		}else {
			this.curSet = (ZJHRoomSet) curSet;	
		}
	}
	
	//获取最大玩家数
	public int getMaxPlayerNum(){
		return ShareDefine.MAXPLAYERNUM_ZJH;
	}
	
	/*
	 * 开始游戏的其他条件 条件不满足不进入
	 * */
	public boolean startGameOtherCondition(WebSocketRequest request, long pid) {
		int count = 0;
		for(RoomPosDelegateAbstract<?> pos : this.getPosMgr().posList){
			if(pos.isReady){
				count++;
			}
		}
		
		if(count < 2){
			request.error(ErrorCode.NotAllow, "ready player is last two!");
			return false;
		}
		return true;
	}
	
	//获取庄家
	public int getCallBacker(){
		return this.callbacker;
	}
	
	//设置庄家
	public void setCallBacker(int callBacker){
		this.callbacker = callBacker;
	}

	
	//解散房间
	@Override
	public  boolean isAllAgree(){
		return this.m_posMgr.isAllAgreeEx(this.getPlayingCount());
	}
	

	public SPK_RoomEndResult getRoomEndResult() {
		SPK_RoomEndResult sRoomEndResult = new SPK_RoomEndResult();
		sRoomEndResult.key = this.getRoomKey();
		sRoomEndResult.roomId = this.getRoomID();
		sRoomEndResult.setId = this.getHistorySet();
		sRoomEndResult.endTime = CommTime.nowSecond();
		sRoomEndResult.countRecords = this.getRecordPosInfoList();
		sRoomEndResult.ownerID = this.getOwnerID();
		return sRoomEndResult;
	}
	
	protected List<PKRoom_RecordPosInfo> getRecordPosInfoList() {
		List<PKRoom_RecordPosInfo> sRecord = new ArrayList<PKRoom_RecordPosInfo>();
		for(int i = 0; i < this.getMaxPlayerNum() ; i++){
			PKRoom_RecordPosInfo posInfo = new PKRoom_RecordPosInfo();
			
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.getPosMgr().getPos(i);
			posInfo.flatCount = roomPos.getFlat();
			posInfo.loseCount = roomPos.getLose();
			posInfo.winCount = roomPos.getWin();
			
			posInfo.point = roomPos.point;
			posInfo.pos = i;
			posInfo.pid = roomPos.pid;
			sRecord.add(posInfo);
		}
		return sRecord;
	}
	
	//当前几个人在玩
	public int getPlayingCount(){
		int count = 0;
		if (this.curSet != null) {
			count = this.curSet.getPlayingCount();
		} else {
			count = this.getMaxPlayerNum();
		}
		return count;
	}


	/**
	 * @return configMgr
	 */
	public ZJHConfigMgr getConfigMgr() {
		return configMgr;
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
		m_XiPaiPidList.clear();;
	}
	
	/*
	 * 获取顶注
	 * **/
	public int getDingZhu(){
		int point =  this.getConfigMgr().getTopPointList().get(this.cfg.dingzhu)*this.getConfigMgr().getBottomPointList().get(this.cfg.dizhu);
		if(PrizeType.Gold == this.getPrizeType()){
			point *= this.getBaseMark();
		}
		return point;
	}
	
	/*
	 * 获取轮数上限
	 * */
	public int getLunShuShangXian(){
		return this.getConfigMgr().getLunShuShangXian().get(this.cfg.lunshushangxian);
	}
	
	@Override
	public int getTimerTime() {
		return 500;
	}
	
	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
	}


}
