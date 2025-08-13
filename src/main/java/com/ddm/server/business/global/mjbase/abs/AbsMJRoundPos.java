package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.NextRoundOpPos;

import java.util.ArrayList;
import java.util.List;

public abstract class AbsMJRoundPos {
	protected AbsMJSetRound round;
	protected AbsMJSetRoom set;
	protected AbsMJSetPos pos;

	protected int opPos; // 当前等待操作的pos
	protected boolean isFlash = false;

	protected final int FlashSec = 3; // ms
	protected final int FastOutSec = 5;// s

	// 可接受的操作
	protected List<OpType> recieveOpTypes = new ArrayList<>();
	protected boolean publicWait = false; // 公开在操作，别人可以看到读条（出牌行为是公开的）

	protected OpType opType; // 最终执行的操作
	protected int opCard; // 操作的牌

	public void addOpType(List<OpType> recieveOpTypes) {
		if (null == recieveOpTypes)
			return;
		this.recieveOpTypes.addAll(recieveOpTypes);
		this.publicWait = this.recieveOpTypes.contains(OpType.Out);
	}

	public void addOpType(OpType opType) {
		if (null == opType)
			return;
		this.recieveOpTypes.add(opType);
		this.publicWait = this.recieveOpTypes.contains(OpType.Out);
	}

	public List<OpType> getRecieveOpTypes() {
		return this.recieveOpTypes;
	}

	public boolean checkRecieveOpTypes(OpType opType) {
		return getRecieveOpTypes().contains(opType);
	}

	public MJCard getCardByID(int cardID) {
		return set.getMJSetCard().getCardByID(cardID);
	}

	public boolean outCard(MJCard card) {
		return pos.getmSetPos().outCard(card);
	}

	/**
	 * 设置动作
	 * 
	 * @param opType
	 * @param huType
	 */
	public void setOpType(OpType opType, HuType huType) {
		this.round.setOpType(opType);
		this.opType = opType;
		if (!huType.equals(HuType.NotHu)) {
			round.setSetHuEnd(true);
			this.pos.getmSetPos().setHuCardType(huType, this.opPos);
			this.round.tryEndRound(true);
		}
	}

	/**
	 * 最后一次操作的牌
	 * 
	 * @return
	 */
	public int getLastOpCard() {
		return this.set.getLastOpCard();
	}

	/**
	 * 最后一次打出的牌
	 * 
	 * @return
	 */
	public int getLastOutCard() {
		return this.set.getLastOutCard();
	}

	public void clearLastOutCard() {
		this.set.clearLastOutCard();
	}

	public void tryEndRound(boolean isHu) {
		this.round.tryEndRound(isHu);
	}

	public boolean doOpType(int cardID, OpType opType) {
		return this.pos.doOpType(cardID, opType);
	}

	/**
	 * 返回牌ID
	 * 
	 * @param nOpType
	 * @param opType
	 * @param cardID
	 * @return
	 */
	protected int returnCardID(NextOpType nOpType, int cardID) {
		NextRoundOpPos<AbsMJSetRound> next = null;
		if (nOpType.getPosOpTypeMap().size() > 0) {
			next = new NextRoundOpPos<AbsMJSetRound>(nOpType.getPosList(), nOpType.getPosOpTypeMap(), this.round);
		} else {
			next = new NextRoundOpPos<AbsMJSetRound>(nOpType.getPosList(), nOpType.getRecv(), this.round);
		}
		this.round.addNextRoundOpList(next);
		this.round.tryEndRound(false);
		return cardID;
	}

	/**
	 * 执行动作
	 * 
	 * @param opType
	 * @return
	 */
	public int exeCardAction(OpType opType) {
		this.set.getSetPosMgr().checkOpType(this.opPos, this.opCard, opType);
		NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(opType);
		if (null != nOpType) {
			set.setLastOpPos(this.opPos);
			if (OpType.Gang.equals(opType))
				set.setLastOpCard(this.opCard);
			set.setDoOpType(opType);			
			return returnCardID(nOpType, this.opCard);
		}		
		this.round.tryEndRound(false);
		return this.opCard;
	}

	public boolean isFlash() {
		return isFlash;
	}

	public void setFlash(boolean isFlash) {
		this.isFlash = isFlash;
	}

	public boolean isPublicWait() {
		return publicWait;
	}

	public void setPublicWait(boolean publicWait) {
		if (this.publicWait == publicWait)
			return;
		this.publicWait = publicWait;
	}

	public OpType getOpType() {
		return opType;
	}

	public void setOpType(OpType opType) {
		this.opType = opType;
	}

	public int getFlashSec() {
		return FlashSec;
	}

	public int getFastOutSec() {
		return FastOutSec;
	}

	public int getOpCard() {
		return opCard;
	}

	public void setOpCard(int opCard) {
		if (this.opCard == opCard)
			return;
		this.opCard = opCard;
	}

	/**
	 * 操作错误
	 * 
	 * @param request
	 * @param opType
	 * @return
	 */
	public int errorOpType(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (!checkRecieveOpTypes(opType)) {
			request.error(ErrorCode.NotAllow, "opType : "+opType);
			return -1;
		}
		return 1;
	}

	public abstract int op_Default();

	public abstract int op(WebSocketRequest request, OpType opType, int opCard);

	public AbsMJSetRound getRound() {
		return round;
	}

	public void setRound(AbsMJSetRound round) {
		this.round = round;
	}

	public AbsMJSetRoom getSet() {
		return set;
	}

	public void setSet(AbsMJSetRoom set) {
		this.set = set;
	}

	public AbsMJSetPos getPos() {
		return pos;
	}

	public void setPos(AbsMJSetPos pos) {
		this.pos = pos;
	}

	public int getOpPos() {
		return opPos;
	}

	public void setOpPos(int opPos) {
		this.opPos = opPos;
	}



}
