package com.ddm.server.business.global.mj.xymj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.XYMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.XYMJCfg.XYMJDiFen;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.cclass.xymj.XYMJSetRoonCfg;
import com.ddm.common.proto.c2s.iclass.xymj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

/**
 * 仙游麻将 一局游戏逻辑
 * 
 * @author Huaxing
 *
 */
public class XYMJRoomSet extends AbsMJSetRoom {
	private XYMJSetRoonCfg qSetRoonCfg = new XYMJSetRoonCfg();
	

	
	public XYMJRoomSet(int setID, MJRoom room, int dPos) {
		super(room);
		this.setID = setID;
		this.room = room;
		this.dPos = dPos;
		this.startMS = CommTime.nowMS();
		this.startSet();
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
		this.roomPlayBack.playBack2Pos(opPos, SXYMJ_PosGetCard.make(this.room
				.getRoomID(), opPos, this.setCard.getRandomCard().getNormalMoCnt(),
				this.setCard.getRandomCard().getGangMoCnt(), posInfoSelf), this.setPosMgr
				.getAllPlayBackNotify());
		// 广播抓牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i, SXYMJ_PosGetCard.make(this.room.getRoomID(),
					opPos, this.setCard.getRandomCard().getNormalMoCnt(), this.setCard
							.getRandomCard().getGangMoCnt(), posInfoOther));
		}
		if (card.type >= this.setCard.getHuaType() && !setCard.Jins().contains(card.type)) {
			MJActMrg.getBuHua(MJActMrg.NORMAL).handCardApplique(setPos.getmSetPos());
		}

		return card;
	}

	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		// 洗底牌
		this.setCard = new XYMJSetCard(this);
		this.setCard.setCardSize(16);
		// 建立4个位置，每人发16张牌
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx)
					% room.getPlayerNum();

			AbsMJSetPos setPos = new XYMJSetPos(i, (RoomPos) this.room.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			// 如果有强制手牌，优先读取内存强制手牌
			if (!isGodCard(setPos,i)) {
				setPos.getmSetPos().init(this.setCard.popList(this.setCard.getCardSize(), i));
			}
		}
		godCardPrivate();		

		// 广播
		this.setPosMgr = new XYMJSetPosMgr(this);
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg baseSendMsg = SXYMJ_SetStart.make(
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
		this.curRound = new XYMJSetRound(this, this.sizeHistoryRound());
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
		BaseSendMsg setEndMsg = SXYMJ_SetEnd.make(room.getRoomID(),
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
						SXYMJ_SetPosCard.make(this.room.getRoomID(),this.setPosCard(pid)), null);
			} else {
				this.room.notify2Pos(
						i,
						SXYMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)));
			}
		}
	}

	public void MJApplique (int pos) {
		AbsMJSetPos setPos = posDict.get(pos);
		BaseMJSet_Pos posInfoOther = setPos.getNotify(false);
		BaseMJSet_Pos posInfoSelf =  setPos.getNotify(true);
		getRoomPlayBack().playBack2Pos(pos,SXYMJ_Applique.make(getRoom().getRoomID(),pos,OpType.Out,0,false,posInfoSelf),null);
		for (int i = 0; i < getRoom().getPlayerNum(); i++) {
			if (i == pos)
				continue;
			getRoom().notify2Pos(i,SXYMJ_Applique.make(getRoom().getRoomID(),pos,OpType.Out,0,false,posInfoOther));			
		}
	}

	@Override
	public void kaiJinNotify(MJCard jinCard,MJCard jinCard2) {
		
		MJCard jjCard = new MJCard(0);
		if (this.room.RoomCfg(XYMJCfg.JinJin)) {
			jjCard = backJinJin(jinCard);
			setJinJin(jjCard.cardID);
		}
		getRoomPlayBack().playBack2All(
		SXYMJ_Jin.make(getRoom().getRoomID(), jinCard.cardID, jinCard2.cardID,jjCard.cardID,
				getMJSetCard().getRandomCard().getNormalMoCnt(),
				getMJSetCard().getRandomCard().getGangMoCnt()));		
	}

	public MJCard backJinJin (MJCard card) {
		if (card.type == AbsMJSetCard.BAIBAN)
			return card;
		//牌类型
		int type = card.type /10;
		//牌大小
		int size = (card.cardID % 1000)/100;
		
		if (size <= 1) {
			size = 9;
		} else {
			size--;
		}
		int cardId = (type * 10+size)*100 + 1;
		return new MJCard(cardId);
	}

	
	@SuppressWarnings("unchecked")
	@Override
	public <T> T getRoomSetCfg(long pid) {
		return (T) this.qSetRoonCfg;
	}

	public void setJinJin(int jin) {
		if(this.qSetRoonCfg.getJinJin() == jin)
			return;
		this.qSetRoonCfg.setJinJin(jin);
	}

	public int lianZhuang () {
		return getRoom().getEvenDpos();
	}
	
	public int getZhuang () {
		return this.getPoint(XYMJDiFen.diFen.value(),getRoom().getBaseMark());
	}
	
	public int getXian () {
		return this.getPoint(XYMJDiFen.diFen.value(),getRoom().getBaseMark());
	}

	
}
