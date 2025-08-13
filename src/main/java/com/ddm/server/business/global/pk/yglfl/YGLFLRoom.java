package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Set;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFL_define.YGLFL_WANFA;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.pk.SPK_RoomEndResult;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_RoomEnd;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_RoomRecord;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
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

public class YGLFLRoom<T> extends PockerRoom<T> {
	public YGLFLRoom_Cfg cfg; //创建配置
	public List<YGLFLRoomSet > historySet = new ArrayList<>(); // 历史局
	public YGLFLRoomSet curSet = null; // 当前局
	private ArrayList<Long>  m_XiPaiPidList = new ArrayList<Long>(); //洗牌pid 大于0标识洗牌玩家pid
	private YGLFLConfigMgr configMgr = new YGLFLConfigMgr();
	protected int m_lastWinPos = -1;//记录上局赢家
	protected ArrayList<Integer> m_lastOpPosList = new ArrayList<>();		//出牌顺序
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void createInit(long ownerID, String key) {
		
		// TODO 自动生成的方法存根
		this.cfg = (YGLFLRoom_Cfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();
		
		
		this.m_posMgr = new YGLFLRoomPosMgr(this);
		if (this.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
			this.m_posMgr.getPos(0).setReady(true);
		}
		
		//将配置转成JSON
		GameJson<YGLFLRoom_Cfg> gameJson = new GameJson<YGLFLRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(YGLFLRoom_Cfg.class);
			
		
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.getCount());
		m_GameRoomBO.setPlayerNum(this.getPlayerNum());
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
		m_GameRoomBO.setType(ClassType.PK.value());
		m_GameRoomBO.insert_sync();		
		
		for (int i = 0; i < this.getPlayerNum(); i++) {
			m_lastOpPosList.add(i);
		}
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
		// 每个位置，清空准备状态
		getPosMgr().clearReady();
		this.createSet();
	}
	
	//创建set
	public void  createSet(){
		this.curSet = new YGLFLRoomSet(this);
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


	
	@Override
	public void setEndRoom() {
		
		// 房间管理注销
		YGLFLRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (YGLFLRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			PKRoom_Record sRecord = record.getShortInfo();	

						
			sRecord.recordPosInfosList = this.getRecordPosInfoList();

			String playerList = new Gson().toJson(this.getPosMgr().getShortPlayerList());
			m_GameRoomBO.savePlayerList(playerList);
		
			sRecord.setCnt = this.getHistorySet();
			notify2All(SYGLFL_RoomEnd.make(sRecord/*, records*/));
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}		
	}
	

	@Override
	public void calcEnd() {
		
		GameRoomPlayerBO roomPlayerBO = null;
		CommLogD.info("roomID="+this.getRoomID()+",size="+getPosMgr().posList.size());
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
		int num = ((YGLFLRoomPosMgr<?>)this.getPosMgr()).getPlayTheGameNum();
		this.m_GameRoomBO.setPlayerNum(num);
		this.m_GameRoomBO.setPlayerList(playerPosList);
		this.m_GameRoomBO.setEndTime(CommTime.nowSecond());
		this.m_GameRoomBO.saveAll();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SYGLFL_GetRoomInfo ret = new SYGLFL_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		ret.cfg = this.cfg; // 开房配置
		
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new YGLFLRoom_Set(); // 当前局的信息
		}
		return (T) ret;
	}

	@SuppressWarnings({ "unchecked" })
	@Override
	public T getRecord() {
		List<YGLFLRoom_SetEnd> records = new ArrayList<>();
		for (YGLFLRoomSet set : historySet)
		{
			records.add(set.getNotify_setEnd());
		}
		return (T) SYGLFL_RoomRecord.make(records);
	}



	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		}else {
			this.curSet = (YGLFLRoomSet) curSet;	
		}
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
		for(int i = 0; i < this.getPlayerNum() ; i++){
			PKRoom_RecordPosInfo posInfo = new PKRoom_RecordPosInfo();
			
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.getPosMgr().getPos(i);
			//六副里特殊处理
			posInfo.flatCount = roomPos.getChongGuan();//roomPos.getFlat();
			posInfo.loseCount = roomPos.getLose();
			posInfo.winCount = roomPos.getWin();
			
			posInfo.point = roomPos.point;
			posInfo.pos = i;
			posInfo.pid = roomPos.pid;
			sRecord.add(posInfo);
		}
		return sRecord;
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

	/**
	 * @return configMgr
	 */
	public YGLFLConfigMgr getConfigMgr() {
		return configMgr;
	}
	
	/**
	 * 玩法
	 * */
	public boolean isWanFaByType(YGLFL_WANFA wanfa){
		return this.cfg.wanfa == wanfa.value();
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
	 * @return m_lastWinPos
	 */
	public int getLastWinPos() {
		return m_lastWinPos;
	}

	/**
	 * @param m_lastWinPos 要设置的 m_lastWinPos
	 */
	public void setLastWinPos(int lastWinPos) {
		this.m_lastWinPos = lastWinPos;
	}

	/**
	 * @return m_lastOpPosList
	 */
	public ArrayList<Integer> getLastOpPosList() {
		return m_lastOpPosList;
	}

	/**
	 * @param m_lastOpPosList 要设置的 m_lastOpPosList
	 */
	public void setLastOpPosList(ArrayList<Integer> m_lastOpPosList) {
		this.m_lastOpPosList = m_lastOpPosList;
	}
	
	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
	}

}
