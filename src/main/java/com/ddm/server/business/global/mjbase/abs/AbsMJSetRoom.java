package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.PlayBackData;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.mjbase.*;
import com.ddm.server.business.global.room.base.BaseRoom;
import com.ddm.server.business.global.room.delegate.RoomPlayBack;
import com.ddm.server.core.database.game.bo.GameSetBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;

public abstract class AbsMJSetRoom {
	private final static int GOD_CARD = 1;
	protected Hashtable<Integer, AbsMJSetPos> posDict = new Hashtable<>(); // 每个位置信息
	protected MJRoom room = null;
	protected int setID = 0;
	protected int dPos = 0;
	protected long startMS = 0;// 开局时间
	protected int InitTime = 4000;// 延迟发牌的时间
	protected SetState state = SetState.Init;
	protected RoomPlayBack roomPlayBack;
	protected AbsMJSetCard setCard = null;
	protected GameSetBO bo = null;
	protected List<AbsMJSetRound> historyRound = new ArrayList<>();
	protected AbsMJSetRound curRound = null;
	protected AbsMJSetPosMgr setPosMgr;
	protected int lastOutCard = 0; // 最后一个被打出的牌
	protected int lastOpCard = 0;// 最后一个被杠的牌
	protected int lastOpPos = -1;
	protected int huPos = -1; // 自摸pos
	protected int huangPos = -1; // 荒庄最后摸牌pos
	protected int lastShotTime = 0;
	protected boolean isAtFirstHu = true;
	private OpType doOpType = OpType.Not;
	private int jinCardNum = 1;
	private MJConfigMgr mConfigMgr = new MJConfigMgr();
	private HashMap<Long, Integer> GodCardMap = new HashMap<Long, Integer>();
	
	public AbsMJSetRoom(MJRoom room) {
		BaseRoom<?> baseRoom = (BaseRoom<?>) room;
		ClubMgr.getInstance().roomSetIDChange(baseRoom.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}
	


	public int getPlayerNum() {
		return this.room.getPlayerNum();
	}
	
	public MJRoom getRoom() {
		return this.room;
	}
		
	public OpType getDoOpType() {
		return doOpType;
	}

	public void setDoOpType(OpType doOpType) {
		this.doOpType = doOpType;
	}

	/**
	 * 获取当前局数
	 * @return
	 */
	public int getSetID () {
		return this.setID;
	}
	
	/**
	 * 设置庄家
	 * @param dPos
	 */
	public void setDPos (int dPos) {
		this.dPos = dPos;
	}
	
	public int getDPos () {
		return this.dPos;
	}
	
	/**
	 * 获取位置字典
	 * @return
	 */
	public Hashtable<Integer, AbsMJSetPos> getPosDict() {
		return this.posDict;
	}
	
	/**
	 * 获取指定位置
	 * @param opPos
	 * @return
	 */
	public AbsMJSetPos getMJSetPos(int opPos) {
		return this.posDict.get(opPos);
	}

	/**
	 * 获取房间回放记录
	 * @return
	 */
	public RoomPlayBack getRoomPlayBack() {
		if (null == this.roomPlayBack)
			this.roomPlayBack = new MJRoomPlayBackImpl(this.room.getPosMgr());
		return this.roomPlayBack;
	}

	/**
	 * 获取麻将牌
	 * @return
	 */
	public AbsMJSetCard getMJSetCard() {
		return this.setCard;
	}
	
	/**
	 * 获取当前回合
	 * @return
	 */
	public AbsMJSetRound getCurRound() {
		return this.curRound;
	}

	/**
	 * 总回合数
	 * @return
	 */
	public int sizeHistoryRound() {
		return this.historyRound.size() + 1;
	}

	/**
	 * 指定回合
	 * @param index
	 * @return
	 */
	public AbsMJSetRound getHRound(int index) {
		return this.historyRound.get(index);
	}
	
	
	
	
	public void exeStartSet() {
		this.room.cleanXiPai();
		this.room.setTrusteeshipState(TrusteeshipState.Normal);
	}
	
	public BaseMJRoom_SetEnd setEnd = new BaseMJRoom_SetEnd();

//	public abstract boolean update(int sec);




	public AbsMJSetPosMgr getSetPosMgr() {
		return this.setPosMgr;
	}



	public int getLastOpCard() {
		return lastOpCard;
	}

	public void setLastOpCard(int lastOpCard) {
		this.lastOpCard = lastOpCard;
	}

	// 设置最后一张被打出，待接手的牌
	public void setLastOutCard(int cardID) {
		this.lastOutCard = cardID;
	}

	// 接手并清除上次打出的牌
	public void clearLastOutCard() {
		// 原出牌人公牌要清除此牌
		int ownnerPos = this.setCard.getCardByID(this.lastOutCard).ownnerPos;
		this.posDict.get(ownnerPos).getmSetPos()
				.removeOutCardIDs(this.lastOutCard);
		this.lastOutCard = 0;
	}

	public int getLastOpPos() {
		return lastOpPos;
	}

	public void setLastOpPos(int lastOpPos) {
		this.lastOpPos = lastOpPos;
	}

	public int getHuPos() {
		return huPos;
	}

	public void setHuPos(int huPos) {
		this.huPos = huPos;
	}

	public int getHuangPos() {
		return huangPos;
	}

	public void setHuangPos(int huangPos) {
		this.huangPos = huangPos;
	}

	public int getLastShotTime() {
		return lastShotTime;
	}

	public void setLastShotTime(int lastShotTime) {
		this.lastShotTime = lastShotTime;
	}

	public boolean isAtFirstHu() {
		return isAtFirstHu;
	}

	public void setAtFirstHu(boolean isAtFirstHu) {
		this.isAtFirstHu = isAtFirstHu;
	}

	public int getLastOutCard() {
		return lastOutCard;
	}

	public void cleanLast() {
		this.lastOpCard = 0;// 最后一个被杠的牌
		this.lastOpPos = -1;
	}


	
	public int getJinCardNum() {
		return jinCardNum;
	}

	public void setJinCardNum(int jinCardNum) {
		this.jinCardNum = jinCardNum;
	}

	/**
	 * 如果是房卡类型，才需要回放记录
	 */
	public void roomPlayBack() {
		if (this.room.getPrizeType() == PrizeType.RoomCard) {
			PlayBackData playBackData = new PlayBackData(this.room.getRoomID(),
					this.setID, this.dPos, this.room.getCount(),
					this.room.getRoomKey(), this.getRoomPlayBack().playBackCode(),
					this.room.getGameType().value());
			this.bo.savePlayBackCode(playBackData.getPlayBackCode());
			this.getRoomPlayBack().addPlayBack(playBackData);
		}
	}



	// 本局结算， 计算下一局的坐庄信息
	public abstract int calcNextDPos();

	// 结算积分
	public void calcPoint() {
		this.bo = new GameSetBO();
		bo.setRoomID(room.getRoomID());
		bo.setSetID(setID);
		for (int index = 0; index < room.getPlayerNum(); index++) {
			bo.setPos2pid(index, posDict.get(index).mSetPos.getPid());
		}

		for (int index = 0; index < room.getPlayerNum(); index++) {
			AbsMJSetPos pos = posDict.get(index);
			pos.calcPosPoint();
			// 每个位置计算杠的分
		}
		calcOtherPoint();
		// 总结每个人积分
		for (int index = 0; index < room.getPlayerNum(); index++) {
			BaseMJRoom_PosEnd<?> posEnd = posDict.get(index).calcPosEnd();
			setEnd.posHuList.add(posEnd);
			bo.setPointChg(index, posEnd.point);
		}
		this.lastShotTime = CommTime.nowSecond();
		room.getPosMgr().setAllLatelyOutCardTime();
		setEnd.endTime = CommTime.nowSecond();
		setEnd.setId = setID;
		BaseMJRoom_SetEnd xSetEnd = this.getNotify_setEnd();
		if (null != xSetEnd) {
			xSetEnd.dPos = this.dPos;
			xSetEnd.jin = this.getMJSetCard().getJin().cardID; // 金
			xSetEnd.jin2 = this.getMJSetCard().getJin2().cardID; // 金
			String gsonSetEnd = new Gson().toJson(xSetEnd);
			bo.setDataJsonRes(gsonSetEnd);
		}
		bo.setEndTime(setEnd.endTime);
		if (PrizeType.Gold.equals(getRoom().getPrizeType()))
			return;
		bo.insert_sync();
	}
	
	/**
	 * 其他特殊结算
	 */
	public void calcOtherPoint () {
		// 庄家胡牌、流局，庄家坐庄
		if (this.room.getCurSetID() == this.room.getCount())
			return;
		int evenDposCount = 0;
		if (this.huPos != -1) {
			if (this.huPos == this.dPos) {
				evenDposCount = this.room.getEvenDpos() + 1;
				addLianZhuang(this.dPos,evenDposCount);
			}
		} else {
			evenDposCount = this.room.getEvenDpos() + 1;
			addLianZhuang(this.dPos,evenDposCount);
		}
	}
	
	
	public void addLianZhuang (int pos,int evenDposCount) {
		AbsMJSetPos setPos = this.getMJSetPos(pos);
		if (null == setPos)
			return;
		setPos.setLianZhuangNum(evenDposCount);
	}

	
	
	
	public abstract boolean startNewRound();
	
	public abstract <T> T getRoomSetCfg (long pid);
	
	
	/**
	 * 复制BaseMJRoom_Set
	 * */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void  setNotifySet(BaseMJRoom_Set ret, long pid) {
		ret.setID = this.setID;
		ret.dPos = this.dPos; // 庄家位置
		ret.saizi = this.setCard.getRandomCard().Saizi;
		ret.startPaiPos = this.setCard.getRandomCard().getStartPaiPos(); // 开始拿牌的位置
		ret.startPaiDun = this.setCard.getRandomCard().getStartPaiDun(); // 开始拿牌的蹲位
		ret.jin = this.setCard.getJin().cardID; // 金
		ret.jin2 = this.setCard.getJin2().cardID; // 金
		ret.lastShotTime = this.lastShotTime;
		ret.setCurrentTime = CommTime.nowSecond();
		// =================
		ret.normalMoCnt = this.setCard.getRandomCard().getNormalMoCnt(); // 普通摸牌数量
		ret.gangMoCnt = this.setCard.getRandomCard().getGangMoCnt(); // 杠后摸牌数量
		ret.waitReciveCard = this.lastOutCard; // 最近一个出牌，等待被人操作接手的CardID， 用于箭头标识
		ret.roomSetCfg = this.getRoomSetCfg(pid);
		// 每个玩家的牌面
		ret.setPosList = new ArrayList<>();
		for (int i = 0; i < room.getPlayerNum(); i++) {
			ret.setPosList.add(posDict.get(i).getNotify(pid));
		}
		ret.state = this.state; // 当前局状态 Init；End； Playing不需要信息

		// 如果是等待状态： waiting；
		if (this.state == SetState.Playing && null != curRound) {
			int pos = this.room.getPosMgr().getPosByPid(pid).posID;
			ret.setRound = curRound.getNotify_RoundInfo(pos); // 当前等待信息 Wait
		}
		if (this.state == SetState.End)
			ret.setEnd = this.getNotify_setEnd(); // 结束状态
	}
	
	@SuppressWarnings({ "rawtypes" })
	public BaseMJRoom_Set getNotify_set(long pid) {
		BaseMJRoom_Set ret = new BaseMJRoom_Set();
		this.setNotifySet(ret, pid);
//		ret.setID = this.setID;
//		ret.dPos = this.dPos; // 庄家位置
//		ret.saizi = this.setCard.getRandomCard().Saizi;
//		ret.startPaiPos = this.setCard.getRandomCard().getStartPaiPos(); // 开始拿牌的位置
//		ret.startPaiDun = this.setCard.getRandomCard().getStartPaiDun(); // 开始拿牌的蹲位
//		ret.jin = this.setCard.getJin().cardID; // 金
//		ret.jin2 = this.setCard.getJin2().cardID; // 金
//		ret.lastShotTime = this.lastShotTime;
//		ret.setCurrentTime = CommTime.nowSecond();
//		// =================
//		ret.normalMoCnt = this.setCard.getRandomCard().getNormalMoCnt(); // 普通摸牌数量
//		ret.gangMoCnt = this.setCard.getRandomCard().getGangMoCnt(); // 杠后摸牌数量
//		ret.waitReciveCard = this.lastOutCard; // 最近一个出牌，等待被人操作接手的CardID， 用于箭头标识
//		ret.roomSetCfg = this.getRoomSetCfg(pid);
//		// 每个玩家的牌面
//		ret.setPosList = new ArrayList<>();
//		for (int i = 0; i < room.getPlayerNum(); i++) {
//			ret.setPosList.add(posDict.get(i).getNotify(pid));
//		}
//		ret.state = this.state; // 当前局状态 Init；End； Playing不需要信息
//
//		// 如果是等待状态： waiting；
//		if (this.state == SetState.Playing && null != curRound) {
//			int pos = this.room.getPosMgr().getPosByPid(pid).posID;
//			ret.setRound = curRound.getNotify_RoundInfo(pos); // 当前等待信息 Wait
//		}
//		if (this.state == SetState.End)
//			ret.setEnd = this.getNotify_setEnd(); // 结束状态

		return ret;
	}

	public BaseMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	/**
	 * 设置位置的牌
	 * 
	 * @param pid
	 * @return
	 */
	public List<BaseMJSet_Pos> setPosCard(long pid) {
		List<BaseMJSet_Pos> setPosList = new ArrayList<>();
		for (int i = 0; i < room.getPlayerNum(); i++) {
			setPosList.add(posDict.get(i).getNotify(pid));
		}
		return setPosList;
	}

	/**
	 * 发送设置位置的牌
	 */
	public abstract void sendSetPosCard();

	public abstract void MJApplique (int pos);


	public abstract MJCard getCard(int pos, boolean isNormalMo);
	
	public abstract void kaiJinNotify(MJCard jinCard,MJCard jinCard2);

	public abstract void endSet();
	
	
	// 每200ms更新1次 秒
	public boolean update(int sec) {
		boolean isClose = false;

		if (this.state == SetState.Init) {
			if (CommTime.nowMS() > this.startMS + this.InitTime) {
				this.state = SetState.Playing;
				if (!this.startNewRound()) {
					this.endSet();
				}
			}
		}

		else if (this.state == SetState.Playing) {
			boolean isRoundClosed = this.curRound.update(sec);
			if (isRoundClosed) {
				if (curRound.isSetHuEnd()) {
					this.endSet();
				} else if (!this.startNewRound()) {
					this.endSet();
				}
			}
		}

		else if (this.state == SetState.End) {
			this.cleanEndSetRoom();
			isClose = true;
			
		} else if (this.state == SetState.Waiting) {
			
		}
		return isClose;
	}
	
	/**
	 * 清空结束房间当前局
	 */
	public void cleanEndSetRoom () {
		// 清空回合记录
		this.historyRound.clear();
		// 清空当前回合
		this.curRound = null;
		// 房间回放
		this.roomPlayBack = null;
	}

	
	public SetState getState() {
		return state;
	}

	public void setState(SetState state) {
		this.state = state;
	}

	/**
	 * 庄家
	 * @return
	 */
	public abstract int getZhuang ();
	
	/**
	 * 闲家
	 * @return
	 */
	public abstract int getXian ();


	
	
	public HashMap<Long, Integer> getGodCardMap() {
		return GodCardMap;
	}

	public void addGodCardMap(long pid,String msg) {
		if (this.mConfigMgr.getGodCard() != GOD_CARD)
			return;
		if (!StringUtils.isNotStrNull(msg))
			return;
		if (!StringUtils.isNumeric(msg))
			return;
		int cardType = Integer.parseInt(msg);
		if (cardType > 10 && cardType < 60) {
			this.GodCardMap.put(pid,cardType);
		}
	}

	/**
	 * 检查是否神牌模式
	 * @param setPos
	 * @param idxPos
	 * @return
	 */
	public boolean isGodCard (AbsMJSetPos setPos,int idxPos) {
		if (this.mConfigMgr.getGodCard() == GOD_CARD ) {
			List<Integer> forceInitCard = this.mConfigMgr.getAllPrivateCard().get(idxPos);
			if (forceInitCard.size() > 0) {
				setPos.getmSetPos().init(this.setCard.forcePopList(forceInitCard));
			}
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * 神牌模式下补牌
	 */
	public void godCardPrivate() {
		if (this.mConfigMgr.getGodCard() == GOD_CARD)  {
			for (int idx = 0; idx < room.getPlayerNum(); idx++) {
				MJSetPos mSetPos  = this.posDict.get(idx).getmSetPos();
				if (mSetPos.sizePrivateCard() == this.setCard.getCardSize())
					continue;
				int podIdx =this.setCard.getCardSize() - mSetPos.sizePrivateCard();
				List<MJCard> privateList = this.setCard.popList(podIdx,idx);
				privateList.addAll(mSetPos.getPrivateCard());
				posDict.get(idx).getmSetPos().init(privateList);
			}
		}
	}
	
	public MJCard godHandCard (AbsMJSetPos setPos) {
		if (this.mConfigMgr.getGodCard() != GOD_CARD)
			return null;
		if (this.GodCardMap.containsKey(setPos.mSetPos.getPid())) {
			MJCard mCard = this.setCard.getGodCard(this.GodCardMap.get(setPos.mSetPos.getPid()));
			return mCard;
		}
		return null;
	}
	
	
	/**
	 * 是否比赛场类型
	 * @return
	 */
	public boolean isArena () {
		// 金币消耗-比赛场。
		if (PrizeType.Gold.equals(this.getRoom().getPrizeType()) && CreateType.ARENA.value() == this.getRoom().getCreateType().value()) {
			return true;
		}
		return false;
	}
	
	/**
	 * 获取分数
	 * @param roomCardPoint 房卡分数
	 * @param goldPoint 金币分数
	 * @return
	 */
	public int getPoint (int roomCardPoint,int goldPoint) {
		if (PrizeType.Gold.equals(this.getRoom().getPrizeType()) && !this.isArena()) {
			// 金币类型-分数
			return goldPoint;
		} else {
			// 房卡类型-分数
			return roomCardPoint;
		}
	}
	


	
	
}
