package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Set;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_GameType;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;
import com.ddm.common.proto.c2s.iclass.S1102_EnterRoom;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.pdk.SPDK_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.pdk.SPDK_RoomEnd;
import com.ddm.common.proto.c2s.iclass.pdk.SPDK_RoomRecord;
import com.ddm.common.proto.c2s.iclass.pk.SPK_RoomEndResult;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.entity.GameJson;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.delegate.PockerRoom;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.Robot;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class PDKRoom<T> extends PockerRoom<T> {
	public PDKRoom_Cfg cfg; //创建配置
	public List<PDKRoomSet > historySet = new ArrayList<>(); // 历史局
	public PDKRoomSet curSet = null; // 当前局
	private ArrayList<Long>  m_XiPaiPidList = new ArrayList<Long>(); //洗牌pid 大于0标识洗牌玩家pid
	private PDKConfigMgr configMgr = new PDKConfigMgr();
	protected int m_lastWinPos = -1;//记录上局赢家
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void createInit(long ownerID, String key) {
		
		// TODO 自动生成的方法存根
		this.cfg = (PDKRoom_Cfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();
		
		
		this.m_posMgr = new PDKRoomPosMgr(this);
		if (this.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
			this.m_posMgr.getPos(0).setReady(true);
			if(PrizeType.RoomCard ==  this.getPrizeType() && this.cfg.sign == PDK_GameType.PDK_ZSY.value() && this.cfg.score > 0)
				this.m_posMgr.getPos(0).point = this.getConfigMgr().getBackerPointList().get( this.cfg.score);
		}
		
		//将配置转成JSON
		GameJson<PDKRoom_Cfg> gameJson = new GameJson<PDKRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(PDKRoom_Cfg.class);
			
		
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.getCount());
		m_GameRoomBO.setPlayerNum(this.getPlayerNum());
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
		// 每个位置，清空准备状态
		getPosMgr().clearReady();
		this.createSet();
	}
	
	//创建set
	public void  createSet(){
		this.curSet = null;
		if (PrizeType.RoomCard ==  this.getPrizeType()) {
			if(this.cfg.sign == PDK_GameType.PDK_PDK.value()){
				this.curSet  = new PDKRoomSet_PDK( this);		
			}else if (this.cfg.sign == PDK_GameType.PDK_FJ.value()){
				this.curSet  = new PDKRoomSet_FJ( this);
			}else if (this.cfg.sign == PDK_GameType.PDK_ZSY.value()){
				this.curSet  = new PDKRoomSet_ZSY( this);
			}
		} else if(PrizeType.Gold == this.getPrizeType()) {
			this.curSet = new PDKRoomSet_Gold( this);
		}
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

	/**
	 * 主动进入房间
	 * 
	 * @param pid
	 *            用户ID
	 * @return
	 */
	@Override
	public boolean enterRoom( long pid, int posID) {
		boolean ret = true;
		lock();
		do {
			if (!this.enterRoomOtherCondition(pid)) {
				ret = false;
				break;
			}

			RoomPosDelegateAbstract<?> posPre = this.m_posMgr.getPosByPid(pid);
			if (null != posPre){
				ret = false;
				break;
			}

			RoomPosDelegateAbstract<?> pos;
			if (posID >= 0) {
				pos = this.m_posMgr.getPos(posID);
				if (pos.pid != 0) {
					ret = false;
					break;
				}
			} else {
				pos = this.m_posMgr.getEmptyPos();
				if (null == pos) {
					ret = false;
					break;
				}
			}
			
			pos.seat(pid);
			if (pid < RobotMgr.getInstance().limitID && pid != 0) {
				Robot rb = RobotMgr.getInstance().getRobot((int) pid);
				if (null != rb) {
					goldReady(pos);
				}

			} else {
				Player player = PlayerMgr.getInstance().getPlayer(pid);
				if (null != player) {
					player.setCurrentGameType(getGameType().value());

					player.getFeature(PlayerRoom.class).onEnterRoom(getRoomID());
					
					goldReady(pos);					
					//检查是否代开房的房间
					if (this.getRoomConfigure().getCreateType() != CreateType.NORMAL.value()) {
						//改变一下玩家状态
						this.setHelpRoom();
						//如果房间控制者ID == 0 ，获取第0位 用户列表
						if (this.helpRoomPid == 0L) {
							this.helpRoomPid = pid;
							pos.setReady(true);
							if(PrizeType.RoomCard ==  this.getPrizeType() && this.cfg.sign == PDK_GameType.PDK_ZSY.value() && this.cfg.score > 0) {
								pos.point = this.getConfigMgr().getBackerPointList().get( this.cfg.score);

							}		
						}
					}
				}
			}

		} while (false);
		unlock();
		return ret;
	}

	/**
	 * 代开房踢出房间
	 * @param pid
	 */
	public long exitHelpRoom (long pid) {
		// 检查是否代开房的房间
		if (this.getRoomConfigure().getCreateType() != CreateType.NORMAL.value()) {
			// 代开房控制者ID
 			if (this.helpRoomPid == pid) {
				List<Long> pids =this.getPosMgr().getAllPlayer();
				if (pids.size() <= 1) {
					this.helpRoomPid = 0L;
					return 0L;
				} else {
					pids.remove(pid);
					this.helpRoomPid = pids.get(0);
					RoomPosDelegateAbstract<?> rAbstract = this.getPosMgr().getPosByPid(this.helpRoomPid);
					rAbstract.setReady(true);
					if(PrizeType.RoomCard ==  this.getPrizeType() && this.cfg.sign == PDK_GameType.PDK_ZSY.value() && this.cfg.score > 0) {
						rAbstract.point = this.getConfigMgr().getBackerPointList().get( this.cfg.score);
					}	
					return this.helpRoomPid;
				}
			}
		}
		return 0L;
	}

	
	
	@Override
	public void setEndRoom() {
		
		// 房间管理注销
		PDKRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (PDKRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			PKRoom_Record sRecord = record.getShortInfo();	

						
			sRecord.recordPosInfosList = this.getRecordPosInfoList();

			String playerList = new Gson().toJson(this.getPosMgr().getShortPlayerList());
			m_GameRoomBO.savePlayerList(playerList);
		
			sRecord.setCnt = this.getHistorySet();
			notify2All(SPDK_RoomEnd.make(sRecord/*, records*/));
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}		
	}
	

	@Override
	public void calcEnd() {
		
		if(PrizeType.RoomCard ==  this.getPrizeType() && this.cfg.sign == PDK_GameType.PDK_ZSY.value() && this.cfg.score > 0)
			this.m_posMgr.getPos(0).point -= this.getConfigMgr().getBackerPointList().get( this.cfg.score);
	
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
		int num = ((PDKRoomPosMgr<?>)this.getPosMgr()).getPlayTheGameNum();
		this.m_GameRoomBO.setPlayerNum(num);
		this.m_GameRoomBO.setPlayerList(playerPosList);
		this.m_GameRoomBO.setEndTime(CommTime.nowSecond());
		this.m_GameRoomBO.saveAll();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SPDK_GetRoomInfo ret = new SPDK_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		ret.cfg = this.cfg; // 开房配置
		
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new PDKRoom_Set(); // 当前局的信息
		}
		return (T) ret;
	}

	@SuppressWarnings({ "unchecked" })
	@Override
	public T getRecord() {
		List<PDKRoom_SetEnd> records = new ArrayList<>();
		for (PDKRoomSet set : historySet)
		{
			records.add(set.getNotify_setEnd());
		}
		return (T) SPDK_RoomRecord.make(records);
	}



	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		}else {
			this.curSet = (PDKRoomSet) curSet;	
		}
	}

	@Override
	public S1102_EnterRoom getEnterRoomInfo() {
		// TODO 自动生成的方法存根
		return S1102_EnterRoom.make(this.getRoomID(), 0, this.getGameType(), this.cfg.sign);
	}
	
	//解散房间
	@Override
	public  boolean isAllAgree(){
		return this.m_posMgr.isAllAgreeEx(this.getPlayerNum());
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
			
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.getPosMgr().getPos(i);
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
	public PDKConfigMgr getConfigMgr() {
		return configMgr;
	}
	
	/*
	 * 玩法
	 * */
	public boolean isWanFaByType(PDK_WANFA wanfa){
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
	
	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
	}

}
