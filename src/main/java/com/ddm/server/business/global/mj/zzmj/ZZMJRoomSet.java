package com.ddm.server.business.global.mj.zzmj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.cclass.zzmj.ZZMJSetRoonCfg;
import com.ddm.common.proto.c2s.iclass.zzmj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

/**
 * 漳州麻将 一局游戏逻辑
 * 
 * @author Huaxing
 *
 */
public class ZZMJRoomSet extends AbsMJSetRoom {
	private ZZMJSetRoonCfg qSetRoonCfg = new ZZMJSetRoonCfg();
	
	@SuppressWarnings("rawtypes")
	private ZZMJRoom zzRoom = null;

	public ZZMJRoomSet(int setID, MJRoom room, int dPos) {
		super(room);
		this.setID = setID;
		this.room = room;
		this.dPos = dPos;
		this.startMS = CommTime.nowMS();
		this.startSet();
		zzRoom = (ZZMJRoom<?>) getRoom();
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
		this.roomPlayBack.playBack2Pos(opPos, SZZMJ_PosGetCard.make(this.room
				.getRoomID(), opPos, this.setCard.getRandomCard()
				.getNormalMoCnt(), this.setCard.getRandomCard().getGangMoCnt(),
				posInfoSelf), this.setPosMgr.getAllPlayBackNotify());
		// 广播抓牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i, SZZMJ_PosGetCard.make(
					this.room.getRoomID(), opPos, this.setCard.getRandomCard()
							.getNormalMoCnt(), this.setCard.getRandomCard()
							.getGangMoCnt(), posInfoOther));
		}
		if (card.type >= this.setCard.getHuaType()) {
			MJActMrg.getBuHua(MJActMrg.NORMAL).handCardApplique(
					setPos.getmSetPos());
		}

		return card;
	}

	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		// 洗底牌
		this.setCard = new ZZMJSetCard(this);
		this.setCard.setCardSize(16);
		// 建立4个位置，每人发16张牌
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx)
					% room.getPlayerNum();

			AbsMJSetPos setPos = new ZZMJSetPos(i, (RoomPos) this.room
					.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			// 如果有强制手牌，优先读取内存强制手牌
			if (!isGodCard(setPos,i)) {
				setPos.getmSetPos().init(this.setCard.popList(this.setCard.getCardSize(), i));
			}
		}
		godCardPrivate();		
		// 广播
		this.setPosMgr = new ZZMJSetPosMgr(this);

		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg baseSendMsg = SZZMJ_SetStart.make(
					this.room.getRoomID(), this.getNotify_set(pid));
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(i, baseSendMsg,
						setPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, baseSendMsg);
			}
		}
		this.room.setTrusteeshipState(TrusteeshipState.Normal);
	}

	// 开启新的回合
	public boolean startNewRound() {
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}
		this.curRound = new ZZMJSetRound(this, this.sizeHistoryRound());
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
		BaseSendMsg setEndMsg = SZZMJ_SetEnd.make(room.getRoomID(),
				this.getNotify_setEnd());
		getRoomPlayBack().playBack2All(setEndMsg);
		roomPlayBack();

	}

	public BaseMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	/**
	 * 发送设置位置的牌
	 */
	public void sendSetPosCard() {
		for (int i = 0; i < room.getPlayerNum(); i++) {
			AbsMJSetPos setPos = posDict.get(i);
			setPos.getmSetPos().sortCards();
		}
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(
						i,
						SZZMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)), null);
			} else {
				this.room.notify2Pos(
						i,
						SZZMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)));
			}
		}
	}

	public void MJApplique(int pos) {
		AbsMJSetPos setPos = posDict.get(pos);
		BaseMJSet_Pos posInfoOther = setPos.getNotify(false);
		BaseMJSet_Pos posInfoSelf = setPos.getNotify(true);
		getRoomPlayBack().playBack2Pos(
				pos,
				SZZMJ_Applique.make(getRoom().getRoomID(), pos, OpType.Out, 0,
						false, posInfoSelf), null);
		for (int i = 0; i < getRoom().getPlayerNum(); i++) {
			if (i == pos)
				continue;
			getRoom().notify2Pos(
					i,
					SZZMJ_Applique.make(getRoom().getRoomID(), pos, OpType.Out,
							0, false, posInfoOther));
		}
	}

	@Override
	public void kaiJinNotify(MJCard jinCard, MJCard jinCard2) {
		getRoomPlayBack().playBack2All(
				SZZMJ_Jin.make(getRoom().getRoomID(), jinCard.cardID, 0,
						getMJSetCard().getRandomCard().getNormalMoCnt(),
						getMJSetCard().getRandomCard().getGangMoCnt()));
	}



	public void setGuangYouPos(int pos) {
		this.qSetRoonCfg.setGuangYouPos(pos);
	}

	public int lianZhuang() {
		return getRoom().getEvenDpos();
	}
	
	public int getZhuang () {
		return this.getPoint(zzRoom.getDiFen().getZhuang(),((getRoom().getBaseMark() * 2)));
	}
	
	public int getXian () {
		return this.getPoint(zzRoom.getDiFen().getXian(),getRoom().getBaseMark());
	}

	

	@SuppressWarnings("unchecked")
	@Override
	public <T> T getRoomSetCfg(long pid) {
		return (T) this.qSetRoonCfg;
	}
}
