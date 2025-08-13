package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.LYMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetEnd;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_RoomEnd;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_RoomRecord;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.entity.GameJson;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.base.BaseRoom;
import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 龙岩麻将 房间逻辑
 * 
 * @author Huaxing
 * @param <T>
 *
 */

public class LYMJRoom<T> extends BaseRoom<T> {
	public List<LYMJRoomSet> historySet = new ArrayList<>(); // 历史局
	public LYMJRoomSet curSet = null; // 当前局
	public LYMJRoom_Cfg cfg;// 开房配置
	private List<BaseMJResults> lResultsList = new ArrayList<BaseMJResults>();
	private List<MJCard> leftCards = new LinkedList<>(); // 麻将牌编号

	@Override
	public void createInit(long ownerID, String key) {
		this.cfg = (LYMJRoom_Cfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();
		// 将配置转成JSON
		GameJson<LYMJRoom_Cfg> gameJson = new GameJson<LYMJRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(LYMJRoom_Cfg.class);
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.cfg.setCount);
		m_GameRoomBO.setPlayerNum(this.cfg.playerNum);
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
		m_GameRoomBO.setType(ClassType.MJ.value());
		m_GameRoomBO.insert_sync();
		isPublic = false;
	}

	public boolean getIsAutoZiMo() {
		return this.cfg.wanfa==0?false:true;
	}

	public boolean getQidui() {
		return true;
	}

	/**
	 * 获取游金倍数
	 * 
	 * @return
	 */
	public int getMultiple() {
		if (!getIsAutoZiMo()) {
			int multiple = 4;
			switch (cfg.beishu) {
			case 0:
				multiple = 4;
				break;
			case 1:
				multiple = 5;
				break;
			case 2:
				multiple = 6;
				break;
			}
			return multiple;
		} else {
			return 4;
		}
	}

	public boolean jinBiYou() {
		return this.cfg.kexuanwanfa.contains(LYMJCfg.J_Y.ordinal());
	}
	public boolean isFanBei() {
		return this.cfg.kexuanwanfa.contains(LYMJCfg.F_B.ordinal());
	}
	
	@Override
	public GameType getGameType() {
		return GameType.LYMJ;
	}

	@Override
	public ItemFlow getItemFlow() {
		return ItemFlow.CreateRoom_LYMJ;
	}

	@Override
	public int getHistorySet() {
		return historySet.size();
	}

	@Override
	public long getRoomID() {
		return m_GameRoomBO.getId();
	}

	@Override
	public int getPlayerNum() {
		return cfg.playerNum;
	}

	@Override
	public int getPaymentRoomCardType() {
		return cfg.paymentRoomCardType ;
	}

	@Override
	public int getCount() {
		return cfg.setCount;
	}

	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		} else {
			this.curSet = (LYMJRoomSet) curSet;
		}
	}

	@Override
	public boolean getCurSetUpdate(int sec) {
		return curSet.update(sec);
	}

	/**
	 * 开始新一局
	 */
	@Override
	public void startNewSet() {
		this.curSetID++;
		/// 计算庄位
		if (this.curSetID == 1) {
			setDPos(0);
		} else if (this.curSet != null) {
			// 根据上一局计算下一局庄家
			setDPos(this.curSet.calcNextDPos());
		}

		// 每个位置，清空准备状态
		getPosMgr().clearReady();
		this.curSet = new LYMJRoomSet(this.curSetID, this, getDPos());
	}

	/**
	 * 添加历史局
	 */
	@Override
	public void addHistorySet() {
		if (!historySet.contains(curSet)) {
			historySet.add(curSet);
			m_GameRoomBO.saveEndTime(CommTime.nowSecond());
		}
	}

	/**
	 * 开始游戏
	 */
	@Override
	public void startGameBase(WebSocketRequest request, long pid, RoomPosMgrDelegateAbstract<?> m_posMgr2) {
		if (PrizeType.Gold.equals(getPrizeType()))
			return;
		GameRoomPlayerBO roomPlayerBO = null;
		for (int index = 0; index < this.getPlayerNum(); index++) {
			roomPlayerBO = new GameRoomPlayerBO();
			long playerId = this.getPosMgr().posList.get(index).pid;
			m_GameRoomBO.setPos2pid(index, playerId);
			roomPlayerBO.setPid(playerId);
			roomPlayerBO.setRoomID(getRoomID());
			roomPlayerBO.setRoomType(getPrizeType().value());
			roomPlayerBO.setType(ClassType.MJ.value());
			roomPlayerBO.insert_sync(); 
		}
		String playerList = new Gson().toJson(getPosMgr().getRoomPlayerPosList());
		m_GameRoomBO.setPlayerList(playerList);
		m_GameRoomBO.saveAll();
	}

	@Override
	public void RobotDeal(int pos) {
		if (curSet != null && curSet.curRound != null) {
			curSet.curRound.RobothandCrad(pos);
		}
		return;
	}

	@Override
	public void roomTrusteeship(int pos) {
		if (curSet != null && curSet.curRound != null)
			curSet.curRound.handCrad(pos);

	}

	@Override
	public void setEndRoom() {
		LYMJRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (LYMJRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			MJRoomEndResult sEndResult = getRoomEndResult();
			notify2All(SLYMJ_RoomEnd.make(record.getShortInfo(), sEndResult));
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}
	}

	@Override
	public void calcEnd() {
		
		for (RoomPosDelegateAbstract<?> roomPos : this.getPosMgr().posList) {
			RoomPos<?> pos = (RoomPos<?>) roomPos;
			
			m_GameRoomBO.setFinalPoint(pos.posID, pos.point);
			m_GameRoomBO.setHuCnt(pos.posID, pos.huCnt);
			BaseMJResults results = (BaseMJResults) pos.getResults();
			if (results != null)
				lResultsList.add(results);

		}
		if (null != m_GameRoomBO) {
			MJRoomEndResult sEndResult = getRoomEndResult();
			if (null != sEndResult) {
				String gsonEndResult = new Gson().toJson(sEndResult);
				m_GameRoomBO.setDataJsonRes(gsonEndResult);
			}
		}
		m_GameRoomBO.setEndTime(CommTime.nowSecond());
		m_GameRoomBO.saveAll();
	}

	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SLYMJ_GetRoomInfo ret = new SLYMJ_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		ret.cfg = this.cfg; // 开房配置
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new LYMJRoom_Set(); // 当前局的信息
		}
		return (T) ret;
	}

	/**
	 * 获取当前局
	 */
	@SuppressWarnings("unchecked")
	@Override
	public T getCurSet() {
		return (T) this.curSet;
	}

	/**
	 * 三金倒或抢金操作
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 * @param opType
	 *            打牌类型
	 */
	public void opSQCard(WebSocketRequest request, long pid, OpType opType) {
		lock();
		do {

			RoomPosDelegateAbstract<?> pos = getPosMgr().getPosByPid(pid);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "not find your pos:");
				break;
			}
			pos.clearLatelyOutCardTime();
			curSet.opSQCard(request, pos.posID, opType);
		} while (false);
		unlock();
	}

	/**
	 * 打牌操作
	 * 
	 * @param request
	 * @param pid
	 *            用户ID
	 * @param setID
	 *            局数
	 * @param roundID
	 *            回合
	 * @param opType
	 *            打牌类型
	 * @param cardID
	 *            牌
	 */
	public void opCard(WebSocketRequest request, long pid, int setID, int roundID, OpType opType, int cardID) {
		lock();
		do {
			if (null == curSet || curSet.setID != setID) {
				request.error(ErrorCode.NotAllow, "not current setID:" + (curSet != null ? curSet.setID : 0));
				break;
			}
			if (curSet.curRound == null || curSet.curRound.roundID != roundID) {
				request.error(ErrorCode.NotAllow,
						"not current roundID:" + (curSet.curRound != null ? curSet.curRound.roundID : 0));
				break;
			}
			RoomPosDelegateAbstract<?> pos = this.getPosMgr().getPosByPid(pid);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "not find your pos:");
				break;
			}
			// 重置时间
			pos.clearLatelyOutCardTime();
			curSet.curRound.opCard(request, pos.posID, opType, cardID);
		} while (false);
		unlock();
	}

	public void opSeeSSYCard(WebSocketRequest request, long pid, boolean seeSSY) {
		lock();
		do {
			if (null == curSet || curSet.setID != this.curSetID) {
				request.error(ErrorCode.NotAllow, "not current setID:" + (curSet != null ? curSet.setID : 0));
				break;
			}

			RoomPosDelegateAbstract<?> pos = this.getPosMgr().getPosByPid(pid);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "not find your pos:");
				break;
			}
			curSet.setSsySeeState(pos.posID, seeSSY);
			request.response();
		} while (false);
		unlock();
	}

	/**
	 * 获取每局记录
	 */
	@SuppressWarnings("unchecked")
	public T getRecord() {
		List<LYMJRoom_SetEnd> records = new ArrayList<>();
		for (LYMJRoomSet set : historySet) {
			records.add(set.getNotify_setEnd());
		}
		return (T) SLYMJ_RoomRecord.make(records);
	}

	@Override
	public void cancelTrusteeship(RoomPosDelegateAbstract<?> pos) {
		// TODO Auto-generated method stub

	}

//	public SLYMJ_RoomEndResult getRoomEndResult() {
//		SLYMJ_RoomEndResult sRoomEndResult = new SLYMJ_RoomEndResult();
//		sRoomEndResult.key = getRoomKey();
//		sRoomEndResult.roomId = getRoomID();
//		sRoomEndResult.setId = this.getHistorySet();
//		sRoomEndResult.endTime = CommTime.nowSecond();
//		sRoomEndResult.resultsList = lResultsList;
//		return sRoomEndResult;
//	}

	public MJRoomEndResult getRoomEndResult() {
		MJRoomEndResult sRoomEndResult = new MJRoomEndResult();
		sRoomEndResult.setKey(getRoomKey());
		sRoomEndResult.setRoomId(getRoomID());
		sRoomEndResult.setSetId(this.getHistorySet());
		sRoomEndResult.setEndTime(CommTime.nowSecond());
		sRoomEndResult.setResultsList(this.lResultsList);
		return sRoomEndResult;
	}

	/**
	 * 通知所有人
	 * 
	 * @param msg
	 */
	public void notify2All(BaseSendMsg msg, boolean isT) {
		for (long pid : getPosMgr().getAllPlayer()) {
			if (0 == pid)
				continue;

			Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
			if (null != player) {
				player.pushProto(msg.getOpName(), msg);
			}
		}
		if (curSet != null && isT) {
			curSet.getlSetPosMgr().addPlaybackList(msg);
		}
	}

	/**
	 * 通知指定位置的人
	 * 
	 * @param pos
	 * @param msg
	 */
	public void notify2Pos(int pos, BaseSendMsg msg, boolean isT) {

		long pid = getPosMgr().getPos(pos).pid;
		if (0 == pid)
			return;
		Player player = PlayerMgr.getInstance().getOnlinePlayerByPid(pid);
		if (null != player) {
			player.pushProto(msg.getOpName(), msg);
			if (curSet != null && isT) {
				curSet.getlSetPosMgr().addPlaybackList(msg);
			}
		}
	}

	@Override
	public int getTimerTime() {
		// TODO 自动生成的方法存根
		return 200;
	}

	
	public List<MJCard> getLeftCards (){
		return this.leftCards;
	}
	
	public void setLeftCards (List<MJCard> tmp) {
		if (this.leftCards.size() > 0)
			this.leftCards.clear();
		this.leftCards = tmp;
	}


	@Override
	public boolean onXiPai(long pid) {
		if(!this.m_XiPaiPidList.contains(pid)){
			this.m_XiPaiPidList.add(pid);
		}
		notify2All(SPlayer_XiPai.make(getRoomID(), pid, ClassType.MJ));
		return true;
	}
	
	public int getXiPaiSize() {
		// TODO Auto-generated method stub
		return this.m_XiPaiPidList.size();
	}

	public void cleanXiPai() {
		this.m_XiPaiPidList.clear();
	}

	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
		// 清空结果
		this.lResultsList.clear();
	}
	
}
