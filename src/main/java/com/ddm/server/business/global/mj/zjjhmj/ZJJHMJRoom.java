package com.ddm.server.business.global.mj.zjjhmj;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ZJJHMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.ZJJHMJCfg.ZJJHMJDiFen;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.zjjhmj.ZJJHMJRoomCfg;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.mj.SBaseMJ_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.zjjhmj.SZJJHMJ_RoomEnd;
import com.ddm.common.proto.c2s.iclass.zjjhmj.SZJJHMJ_RoomRecord;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.entity.GameJson;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.MJRoomRecord;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.base.BaseRoom;
import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 浙江金华麻将 房间逻辑
 * 
 * @author Huaxing
 * @param <T>
 *
 */

public class ZJJHMJRoom<T> extends BaseRoom<T> implements MJRoom {
	public List<AbsMJSetRoom> historySet = new ArrayList<>(); // 历史局
	public AbsMJSetRoom curSet = null; // 当前局
	public ZJJHMJRoomCfg cfg;// 开房配置
	private List<BaseMJResults> lResultsList = new ArrayList<BaseMJResults>();
	private int evenDpos = 0;
	private int lianZhuangCount = 0;
	public List<Integer> kexuanwanfa = Arrays.asList(0);
	private boolean isYiKao = false;

	@Override
	public void createInit(long ownerID, String key) {

		this.cfg = (ZJJHMJRoomCfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();

		// 将配置转成JSON
		GameJson<ZJJHMJRoomCfg> gameJson = new GameJson<ZJJHMJRoomCfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(ZJJHMJRoomCfg.class);
		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.cfg.setCount);
		m_GameRoomBO.setPlayerNum(this.cfg.playerNum);
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
		m_GameRoomBO.setType(ClassType.MJ.value());
		m_GameRoomBO.insert_sync();
		kexuanwanfa();
	}

	private void kexuanwanfa() {
		if (this.bRoomConfigure.getPrizeType() == PrizeType.RoomCard)
			this.kexuanwanfa = this.cfg.kexuanwanfa;
	}

	@Override
	public <E> boolean RoomCfg(E m) {
		ZJJHMJCfg cfgEnum = (ZJJHMJCfg) m;
		int cfgInt = cfgEnum.ordinal();
		if (this.kexuanwanfa.contains(cfgInt))
			return true;
		return false;
	}

	public int getDiFen () {
		return ZJJHMJDiFen.valueOf(this.cfg.difen).value();
	}
	


	@Override
	public int getWanfa() {
		return this.cfg.wanfa;
	}
	
	@Override
	public GameType getGameType() {
		return GameType.ZJJHMJ;
	}

	@Override
	public ItemFlow getItemFlow() {
		return ItemFlow.CreateRoom_ZJJHMJ;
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
			this.curSet = (AbsMJSetRoom) curSet;
		}
	}

	/**
	 * 一考
	 */
	private void yiKao() {
		if (this.cfg.setCount < 30)
			return;
		if (this.getState() != RoomState.Init)
			return;
		int point = 0;
		if (this.cfg.setCount == 40){
			point = 40;
		} else {
			point = 50;
		}
		for (int i = 0; i < this.getPlayerNum(); i++) {
			this.getPosMgr().posList.get(i).point = point;
		}
		this.isYiKao = true;
	}

	public boolean isYiKao() {
		return this.isYiKao;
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
		// / 计算庄位
		if (this.curSetID == 1) {
			setDPos(0);
		} else if (this.curSet != null) {
			// 根据上一局计算下一局庄家
			setDPos(this.curSet.calcNextDPos());
		}

		// 每个位置，清空准备状态
		getPosMgr().clearReady();
		this.curSet = new ZJJHMJRoomSet(this.curSetID, this, getDPos());
	}

	/**
	 * 设置当前局数
	 * 
	 * @param curSetID
	 */
	public void SetcurSetID(int curSetID) {
		this.curSetID = curSetID;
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
			long playerId = getPosMgr().posList.get(index).pid;
			m_GameRoomBO.setPos2pid(index, playerId);
			roomPlayerBO.setPid(playerId);
			roomPlayerBO.setRoomID(getRoomID());
			roomPlayerBO.setRoomType(getPrizeType().value());
			roomPlayerBO.setType(ClassType.MJ.value());
			roomPlayerBO.insert();
		}

		String playerList = new Gson().toJson(getPosMgr()
				.getRoomPlayerPosList());
		m_GameRoomBO.setPlayerList(playerList);
		m_GameRoomBO.saveAll();
	}

	@Override
	public void roomTrusteeship(int pos) {
		if (curSet != null && curSet.getCurRound() != null)
			curSet.getCurRound().handCrad(pos);

	}

	@Override
	public void setEndRoom() {
		MJRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (MJRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			notify2All(SZJJHMJ_RoomEnd.make(record.getShortInfo(),
					getRoomEndResult()));

			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void calcEnd() {

		for (RoomPosDelegateAbstract<?> roomPos : getPosMgr().posList) {
			RoomPos pos = (RoomPos) roomPos;
			m_GameRoomBO.setFinalPoint(pos.posID, pos.point);
			m_GameRoomBO.setHuCnt(pos.posID, pos.huCnt);
			BaseMJResults results = (BaseMJResults) pos.getResults();
			if (results != null)
				lResultsList.add(results);
		}

		MJRoomEndResult sEndResult = getRoomEndResult();
		if (null != sEndResult) {
			String gsonEndResult = new Gson().toJson(sEndResult);
			m_GameRoomBO.setDataJsonRes(gsonEndResult);
		}

		m_GameRoomBO.setEndTime(CommTime.nowSecond());
		m_GameRoomBO.saveAll();
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public T getAllDisplayInfo(long pid) {
		SBaseMJ_GetRoomInfo<ZJJHMJRoomCfg> ret = new SBaseMJ_GetRoomInfo<ZJJHMJRoomCfg>();
		this.getBaseRoomInfo(ret);
		ret.cfg = this.cfg; // 开房配置
		yiKao();
		if (null != this.curSet) {
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new BaseMJRoom_Set(); // 当前局的信息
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
	public void opCard(WebSocketRequest request, long pid, int setID,
			int roundID, OpType opType, int cardID) {
		lock();
		do {
			if (null == curSet || curSet.getSetID() != setID) {
				request.error(ErrorCode.NotAllow, "not current setID:"
						+ (curSet != null ? curSet.getSetID() : 0));
				break;
			}
			if (curSet.getCurRound() == null
					|| curSet.getCurRound().getRoundID() != roundID) {
				request.error(ErrorCode.NotAllow, "not current roundID:"
						+ (curSet.getCurRound() != null ? curSet.getCurRound()
								.getRoundID() : 0));
				break;
			}
			RoomPosDelegateAbstract<?> pos = this.getPosMgr().getPosByPid(pid);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "not find your pos:");
				break;
			}
			// 重置时间
			pos.clearLatelyOutCardTime();
			curSet.getCurRound().opCard(request, pos.posID, opType, cardID);
		} while (false);
		unlock();
	}

	/**
	 * 获取每局记录
	 */
	@SuppressWarnings("unchecked")
	public T getRecord() {
		List<BaseMJRoom_SetEnd> records = new ArrayList<>();
		for (AbsMJSetRoom set : historySet) {
			records.add(set.getNotify_setEnd());
		}
		return (T) SZJJHMJ_RoomRecord.make(records);
	}

	@Override
	public void cancelTrusteeship(RoomPosDelegateAbstract<?> pos) {

	}

	public MJRoomEndResult getRoomEndResult() {
		MJRoomEndResult sRoomEndResult = new MJRoomEndResult();
		sRoomEndResult.setKey(getRoomKey());
		sRoomEndResult.setRoomId(getRoomID());
		sRoomEndResult.setSetId(this.getHistorySet());
		sRoomEndResult.setEndTime(CommTime.nowSecond());
		sRoomEndResult.setResultsList(this.lResultsList);
		return sRoomEndResult;
	}

	@Override
	public int getTimerTime() {
		return 200;
	}

	@Override
	public void RobotDeal(int pos) {
		if (curSet != null && curSet.getCurRound() != null) {
			curSet.getCurRound().RobothandCrad(pos);
		}
		return;
	}

	@Override
	public int getEvenDpos() {
		return evenDpos;
	}

	@Override
	public void setEvenDpos(int evenDpos) {
//		if (evenDpos == 0) {
//			this.lianZhuangCount = 0;
//		} else if (this.evenDpos > evenDpos) {
//			this.lianZhuangCount = 0;
//		} else {
//			this.lianZhuangCount += 1;
//		}
		this.evenDpos = evenDpos;
	}

	
	public void evenDposCount(int evenDpos) {
		if (evenDpos == 0) {
			this.lianZhuangCount = 0;
		} else if (this.evenDpos > evenDpos) {
			this.lianZhuangCount = 0;
		} else {
			this.lianZhuangCount += 1;
		}
	}

	
	public int getLianZhuangCount() {
		return lianZhuangCount;
	}

	@Override
	public List<List<Integer>> getForceCardTypeList() {

		return this.forceCardTypeList;
	}

	@Override
	public boolean isPublic() {
		this.isPublic = false;
		return this.isPublic;
	}


	@Override
	public boolean onXiPai(long pid) {
		if(!this.m_XiPaiPidList.contains(pid)){
			this.m_XiPaiPidList.add(pid);
		}
		notify2All(SPlayer_XiPai.make(getRoomID(), pid, ClassType.MJ));
		return true;
	}

	@Override
	public int getXiPaiSize() {
		// TODO Auto-generated method stub
		return this.m_XiPaiPidList.size();
	}

	@Override
	public void cleanXiPai() {
		this.m_XiPaiPidList.clear();
	}
	
	@Override
	public void godCardMsg(String msg, long pid) {
		if (null == this.curSet)
			return;
		AbsMJSetRoom setRoom = this.curSet;
		setRoom.addGodCardMap(pid, msg);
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
