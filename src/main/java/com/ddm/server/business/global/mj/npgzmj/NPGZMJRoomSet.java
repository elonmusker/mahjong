package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.mj.MJCEnum.NPGZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.NPGZMJCfg.NPGZMJDiFen;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.cclass.npgzmj.NPGZMJSetRoonCfg;
import com.ddm.common.proto.c2s.iclass.npgzmj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.*;

/**
 * 南平光泽麻将 一局游戏逻辑
 * 
 * @author Huaxing
 *
 */
public class NPGZMJRoomSet extends AbsMJSetRoom {
	private NPGZMJSetRoonCfg qSetRoonCfg = new NPGZMJSetRoonCfg();
	private Map<Long, Integer> yaZhuMap = new HashMap<Long, Integer>();
	private List<Long> yaZhuList = new ArrayList<Long>();
	private TimerTask timerTask = null;
	private Timer timer = null;
	public NPGZMJRoomSet(int setID, MJRoom room, int dPos) {
		super(room);
		this.setID = setID;
		this.room = room;
		this.dPos = dPos;
		
		this.setState(SetState.Waiting);
		if (this.room.getWanfa() == NPGZMJCfg.ZhaMa159.ordinal()) {
			this.startMS = CommTime.nowMS();
			this.startSet();
		} else {
			this.yaZhu();
		}		
	}

	/**
	 * 摸牌
	 * 
	 * @param opPos
	 * @param isNormalMo
	 * @return
	 */
	public MJCard getCard(int opPos, boolean isNormalMo) {
		AbsMJSetPos setPos = this.posDict.get(opPos);
		MJCard card = godHandCard(setPos);
		if (card == null) {
			card = this.setCard.pop(isNormalMo);
			if (null == card) {
				this.huangPos = opPos;
				return null;
			}	
		}

		setPos.getmSetPos().getCard(card);

		BaseMJSet_Pos posInfoOther = setPos.getNotify(false);
		BaseMJSet_Pos posInfoSelf = setPos.getNotify(true);
		this.roomPlayBack.playBack2Pos(opPos, SNPGZMJ_PosGetCard.make(this.room
				.getRoomID(), opPos, this.setCard.getRandomCard().getNormalMoCnt(),
				this.setCard.getRandomCard().getGangMoCnt(), posInfoSelf), this.setPosMgr
				.getAllPlayBackNotify());
		// 广播抓牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i, SNPGZMJ_PosGetCard.make(this.room.getRoomID(),
					opPos, this.setCard.getRandomCard().getNormalMoCnt(), this.setCard
							.getRandomCard().getGangMoCnt(), posInfoOther));
		}
		return card;
	}


	
	
	
	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		// 洗底牌
		this.setCard = new NPGZMJSetCard(this);
		this.setCard.setCardSize(13);
		// 建立4个位置，每人发16张牌
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx)
					% room.getPlayerNum();

			AbsMJSetPos setPos = new NPGZMJSetPos(i, (RoomPos) this.room.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			// 如果有强制手牌，优先读取内存强制手牌
			if (!isGodCard(setPos,i)) {
				setPos.getmSetPos().init(this.setCard.popList(this.setCard.getCardSize(), i));
			}
		}
		godCardPrivate();		

		this.setState(SetState.Init);
		// 广播
		this.setPosMgr = new NPGZMJSetPosMgr(this);
		
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg baseSendMsg = SNPGZMJ_SetStart.make(
					this.room.getRoomID(), this.getNotify_set(pid));
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(i, baseSendMsg,
						setPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, baseSendMsg);
			}
		}
		exeStartSet();
	}


	// 开启新的回合
	public boolean startNewRound() {		
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}
		this.curRound = new NPGZMJSetRound(this, this.sizeHistoryRound());
		return this.curRound.tryStartRound();		
	}

	@Override
	public int calcNextDPos() {
		// 庄家胡牌、流局，庄家坐庄
		if (this.huPos != -1) {
			if (this.huPos == this.dPos) {
				this.room.setEvenDpos(this.room.getEvenDpos() + 1);
				return this.dPos;
			} else {
				this.room.setEvenDpos(0);
				return this.huPos;
			}
		} else {
			this.room.setEvenDpos(this.room.getEvenDpos() + 1);
			return this.dPos;
		}
	}

	// 一局结束，是否流局
	public void endSet() {
		CommLogD.info("endSet id:{}", setID);
		if (this.state == SetState.End)
			return;
		this.state = SetState.End;
		this.calcPoint();

		// 广播
		BaseSendMsg setEndMsg = SNPGZMJ_SetEnd.make(room.getRoomID(),
				this.getNotify_setEnd());
		getRoomPlayBack().playBack2All(setEndMsg);
		roomPlayBack();

	}

	public BaseMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}
	




	@Override
	public void kaiJinNotify(MJCard jinCard,MJCard jinCard2) {	
		//宁德麻将，开金通知
	
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> T getRoomSetCfg(long pid) {
		if (this.yaZhuMap.containsKey(pid)) {
			if(this.yaZhuMap.get(pid) == 0) {
				//不押注
				this.qSetRoonCfg.setYaZhu(3);
			} else {
				//押注
				this.qSetRoonCfg.setYaZhu(2);
			}
		} else {
			//未押注
			this.qSetRoonCfg.setYaZhu(1);
		}
		return (T) this.qSetRoonCfg;
	}

	

	public int getZhuang () {
		return this.getPoint(NPGZMJDiFen.DiFen.value(),getRoom().getBaseMark());
	}
	
	public int getXian () {
		return this.getPoint(NPGZMJDiFen.DiFen.value(),getRoom().getBaseMark());
	}

	
	@Override
	public void MJApplique(int pos) {
		//没有补花，所有无需使用。
	}

	@Override
	public void sendSetPosCard() {
		
	}
	
	/**
	 * 玩家押注
	 */
	public void playerYaZhu(long pid,int pos,int isYaZhu) {
		if (!this.yaZhuMap.containsKey(pid)) {
			this.yaZhuMap.put(pid, isYaZhu);
			if (!this.yaZhuList.contains(pid) && isYaZhu == 1) {
				this.yaZhuList.add(pid);
				this.room.notify2All(SNPGZMJ_YaZhu.make(getRoom().getRoomID(), pos));
			}
			
			if (yaZhuMap.size() == this.room.getPlayerNum() && getState().equals(SetState.Waiting)) {
				startMS = CommTime.nowMS();
				this.cancelTimer();
				this.startSet();
			}
		}
	}
	
	/**
	 * 押注
	 */
	private void yaZhu() {
		this.room.notify2All(SNPGZMJ_SetStartYa.make(getRoom().getRoomID()));
		// 托管
		this.timer = new Timer();
		this.timerTask = new TimerTask() {
			@Override
			public void run() {
				startMS = CommTime.nowMS();
				startSet();
				cancel();
				cancelTimer();
			}
		};
		this.timer.schedule(this.timerTask, 15 * 1000);
	}

	/**
	 * 关闭定时器
	 */
	private void cancelTimer() {
		// 结束当前任务
		if (this.timerTask != null) {
			this.timerTask.cancel();
			this.timerTask = null;
		}
		// 结束定时器
		if (this.timer != null) {
			this.timer.cancel();
			this.timer.purge();
			this.timer = null;
		}
	}

	public List<Long> getYaZhuList() {
		return yaZhuList;
	}
	
	public void calcOtherPoint (){
		for (int index = 0; index < room.getPlayerNum(); index++) {
			NPGZMJSetPos pos = (NPGZMJSetPos) posDict.get(index);
			pos.calcYaPosPoint();
		}
		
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
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public BaseMJRoom_Set getNotify_set(long pid) {
		BaseMJRoom_Set ret = new BaseMJRoom_Set();
		if (this.state == SetState.Waiting) { 
			ret.roomSetCfg = this.getRoomSetCfg(pid);
			ret.state = this.state; // 当前局状态 Init；End； Playing不需要信息
		} else {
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
		return ret;
	}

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
			isClose = true;
			
		} else if (this.state == SetState.Waiting) {
			
		}
		return isClose;
	}

}
