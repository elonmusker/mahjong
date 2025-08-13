package com.ddm.server.business.global.mj.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.xmmj.SXMMJ_PosOpCard;
import com.ddm.common.proto.c2s.iclass.xmmj.SXMMJ_StartRound;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.NextRoundOpPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJRoundPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRound;

import java.util.ArrayList;
import java.util.List;

/**
 * 厦门麻将 回合逻辑 每一次等待操作，都是一个round
 * 
 * @author Huaxing
 *
 */

public class XMMJSetRound extends AbsMJSetRound {

	public XMMJSetRound(AbsMJSetRoom set, int roundID) {
		this.roundID = roundID;
		this.set = set;
		this.room = set.getRoom();
		this.startTime = CommTime.nowSecond();
	}

	@SuppressWarnings("rawtypes")
	public void notifyStart() {
		SXMMJ_StartRound other = SXMMJ_StartRound.make(this.set.getRoom().getRoomID(), getNotify_RoundInfo(-1));
		for (int posID = 0; posID < this.room.getPlayerNum(); posID++) {		
			if (this.roundPosDict.containsKey(posID)) {
				SXMMJ_StartRound joinner = SXMMJ_StartRound.make(this.set.getRoom().getRoomID(), getNotify_RoundInfo(posID));
				this.set.getRoom().notify2Pos(posID, joinner);
			} else {
				this.set.getRoom().notify2Pos(posID, other);
			}
		}
	}

	
	public void opCard(WebSocketRequest request, int opPos, OpType opType,
			int opCard) {
		AbsMJRoundPos pos = this.roundPosDict.get(opPos);
		if (null == pos) {
			request.error(ErrorCode.NotAllow, "opPos has no round power");
			return;
		}
		int opCardRet = pos.op(request, opType, opCard);
		if (opCardRet >= 0) {
			BaseMJSet_Pos posInfoOther = set.getMJSetPos(opPos)
					.getNotify(false);
			BaseMJSet_Pos posInfoSelf = set.getMJSetPos(opPos).getNotify(true);
			this.set.getRoomPlayBack().playBack2Pos(
					opPos,
					SXMMJ_PosOpCard.make(room.getRoomID(), opPos,
							posInfoSelf, opType, opCardRet, false),
					set.getSetPosMgr().getAllPlayBackNotify());
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (i == opPos)
					continue;
				room.notify2Pos(i, SXMMJ_PosOpCard.make(room.getRoomID(),
						opPos, posInfoOther, opType, opCardRet, false));
			}
		}
	}

	
	
	public OpType checkPosList(OpType opType) {
		if (opType == OpType.Hu) {// 自摸
			return opType;
		} else if (opType == OpType.QiangGangHu) {// 抢杠胡
			return opType;
		} else if (opType == OpType.SanJinDao) {// 三金倒
			return opType;
		} else if (opType == OpType.DanYou) {// 单游
			return opType;
		} else if (opType == OpType.ShuangYou) {// 双游
			return opType;
		} else if (opType == OpType.SanYou) {// 三游
			return opType;
		} else if (opType == OpType.QiangJin) {// 抢金
			return opType;
		} else if (opType == OpType.PingHu) {
			return opType;
		} else if (opType == OpType.TianHu) {
			return opType;
		} else if (opType == OpType.Pass) {
			return opType;
		} else if (opType == OpType.Out) {
			return opType;
		}
		return null;
	}


	/**
	 * 开始抓牌
	 * @param pos
	 * @param isNormalMo
	 * @return
	 */
	public boolean startWithGetCard(int pos, boolean isNormalMo) {
		// 抓牌
		if (null == this.set.getMJSetPos(pos).getmSetPos().getHandCard()) { // 作弊情况下，已经有手牌
			if (null == this.set.getCard(pos, isNormalMo))
				return false;
		}
		if (this.set.isAtFirstHu()) {
			XMMJSetPosMgr fSetPosMgr = (XMMJSetPosMgr) this.set.getSetPosMgr();
			fSetPosMgr.startSetApplique();
			MJActMrg.getKaiJin(MJActMrg.NORMAL).getKaiJinCard(this.set);
			this.set.sendSetPosCard();
			this.set.getSetPosMgr().checkOpType(this.set.getDPos(), 0,OpType.TianHu);
			NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(OpType.TianHu);
			if (null != nOpType) {
				AbsMJRoundPos tmPos = new XMMJRoundPos(this, nOpType.getNextPos());
				tmPos.addOpType(nOpType.getRecv());
				tmPos.addOpType(OpType.Pass);
				this.roundPosDict.put(tmPos.getOpPos(), tmPos);
				return true;
			}
			this.set.setAtFirstHu(false);
		}
		return MJRoundPos(pos);
	}
	
	/**
	 * 麻将回合操作者
	 * @param pos
	 * @return
	 */
	private boolean MJRoundPos (int pos) {
		AbsMJRoundPos tmPos = new XMMJRoundPos(this, pos);
		tmPos.getPos().getmSetPos().cleanOpCardType();
		tmPos.addOpType(tmPos.getPos().recieveOpTypes());
//		tmPos.addOpType(OpType.Out);
		this.roundPosDict.put(tmPos.getOpPos(), tmPos);
		return true;
	}

	// 尝试开始回合, 如果失败，则set结束
	public boolean tryStartRound() {

		AbsMJSetRound preRound = getPreRound(); // 前一个可参考的操作round
		// 第一次，庄家作为操作者，抓牌，等待出牌
		if (null == preRound) {
			int opPos = this.set.getDPos();
			if (!startWithGetCard(opPos, true))
				return false;
			this.notifyStart();
			return true;
		}

		// 上轮出牌
		if (preRound.getOpType() == OpType.Out) {
			return tryStartRoundOut(preRound);
		}
		// 上一轮接牌， 本轮继续出牌
		if (preRound.getOpType() == OpType.Peng) {
			return tryStartRoundPeng(preRound);
		}
		// 上一轮接牌， 本轮继续出牌
		if (preRound.getOpType() == OpType.Chi) {
			return tryStartRoundChi(preRound);
		}
		
		// 上一轮明杠，等抢胡，或者继续抓牌
		if (preRound.getOpType() == OpType.Gang || preRound.getOpType() == OpType.JieGang) {
			return tryStartRoundGang(preRound);			
		}
		// 上一轮暗杠，本轮继续抓牌
		if (preRound.getOpType() == OpType.AnGang) {
			return tryStartRoundAnGang(preRound);
		}
		// 上一轮放弃接牌
		if (preRound.getOpType() == OpType.Pass) {
			return tryStartRoundPass(preRound);
		}

		return false;
	}

	// / ==================================================

	/**
	 * 打牌
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundOut (AbsMJSetRound preRound) {
		int opPos = preRound.getOpPos();
		// 出牌对应的接手操作
		if (preRound.sizeNextRoundOpList() > 0) {
			NextRoundOpPos<AbsMJSetRound> curOpPos = preRound
					.removeNextRountOpList(0);
			for (int pos : curOpPos.opPos) {
				AbsMJRoundPos nextPos = new XMMJRoundPos(this, pos);
				nextPos.addOpType(curOpPos.recieveOpTypes);
				nextPos.addOpType(OpType.Pass);
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			this.notifyStart();
			return true;
		}
		// 无人接手
		else {
			if (this.isJin(opPos)) {
				for (int i = 1; i <= this.room.getPlayerNum();i++) {
					int nextOpPos = (opPos + i) % this.room.getPlayerNum();
					if (!startWithGetCard(nextOpPos, true)) {
						return false;
					}
					List<OpType> oTypes = new ArrayList<OpType>( this.roundPosDict.get(nextOpPos).getRecieveOpTypes());
					if (oTypes.size() > 0 ) {
						notifyStart();
						
						return true;
					} else {
						this.roundPosDict.get(nextOpPos).setOpType(OpType.Not);
						this.roundPosDict.remove(nextOpPos);
					}
				}
			} else {
				// 只能顺序的抓牌，打牌
				opPos = (opPos + 1) % this.room.getPlayerNum();
				if (!startWithGetCard(opPos, true))
					return false;
			}
			notifyStart();
			return true;
		}
	}
	
	/**
	 * 是否打出金
	 * -- 能否双游，三游
	 * @param opPos
	 * @return
	 */
	private boolean isJin (int opPos) {
		int cardType =  this.set.getLastOutCard()/100;
		if (0 == cardType)
			return false;
		if (set.getMJSetCard().jins.contains(cardType)) {
			AbsMJSetPos setPos = set.getMJSetPos(opPos);
			int cardID = backJinJin(this.set.getLastOutCard());
			setPos.getmSetPos().setHandCard(new MJCard(cardID));
			if (setPos.checkOpType(cardID, OpType.SanYou)) {
				setPos.getmSetPos().cleanHandCard();
				return true;
			} else if (setPos.checkOpType(cardID, OpType.ShuangYou)) {
				setPos.getmSetPos().cleanHandCard();
				return true;
			} else {
				setPos.getmSetPos().cleanHandCard();
			}
		}
		return false;
	}
	
	/**
	 * 生成非金的牌
	 * @param lastOutCard
	 * @return
	 */
	public int backJinJin (int lastOutCard) {
		//牌类型
		int type = (lastOutCard/100) /10;
		//牌大小
		int size = (lastOutCard % 1000)/100;
		
		if (size <= 1) {
			size = 9;
		} else {
			size--;
		}
		int cardId = (type * 10+size)*100 + 1;
		return cardId;
	}

	
	
	/**
	 * 碰
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundPeng (AbsMJSetRound preRound) {
		AbsMJRoundPos nextPos = new XMMJRoundPos(this, preRound.getOpPos());
		nextPos = nextPosOpType(nextPos);
		this.roundPosDict.put(nextPos.getOpPos(), nextPos);
		
		notifyStart();
		return true;
	}
	
	/**
	 * 吃
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundChi (AbsMJSetRound preRound) {
		AbsMJRoundPos nextPos = new XMMJRoundPos(this, preRound.getOpPos());
		nextPos = nextPosOpType(nextPos);
		this.roundPosDict.put(nextPos.getOpPos(), nextPos);

		notifyStart();
		return true;
	}
	
	
	
	/**
	 * 补杠、接杠
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundGang (AbsMJSetRound preRound) {
		// 上次的出牌，需要继续处理
		if (preRound.sizeNextRoundOpList() > 0) {
			NextRoundOpPos<AbsMJSetRound> curOpPos = preRound
					.removeNextRountOpList(0);
			// 继续接手处理 抢杠胡
			for (int pos : curOpPos.opPos) {
				AbsMJRoundPos nextPos = new XMMJRoundPos(this, pos);
				nextPos.addOpType(curOpPos.recieveOpTypes);
				nextPos.addOpType(OpType.Pass);
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			notifyStart();
			return true;
		} else {
			// 继续抓牌
			int opPos = preRound.getOpPos();
			if (!startWithGetCard(opPos, false))
				return false;
			notifyStart();
			return true;
		}

	}

	/**
	 * 暗杠
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundAnGang (AbsMJSetRound preRound) {
		if (!startWithGetCard(preRound.getOpPos(), false))
			return false;
		notifyStart();
		return true;
	}
	
	/**
	 * 过
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundPass (AbsMJSetRound preRound) {
		if (preRound.getWaitDealRound() != null) {
			preRound = preRound.getWaitDealRound();
		}
		// 上次的出牌，需要继续处理
		if (preRound.sizeNextRoundOpList() > 0) {
			NextRoundOpPos<AbsMJSetRound> curOpPos = preRound
					.removeNextRountOpList(0);
			// 继续接手处理
			for (int pos : curOpPos.opPos) {
				AbsMJRoundPos nextPos = new XMMJRoundPos(this, pos);
				nextPos.addOpType(curOpPos.recieveOpTypes);
				nextPos.addOpType(OpType.Pass);
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			notifyStart();
			return true;
		} else {
			if (set.isAtFirstHu())
				return checkAtFirstHu();
			
			if (preRound.getOpType() == OpType.Out) {
				// 无法再处理了，下家抓牌
				// 获取用户位置ID
				return checkQtherPing();
			}else if (preRound.getOpType() == OpType.Gang) {
				return checkQtherQiang();
			} else {				
				if (OpType.Out.equals(set.getDoOpType())) {
					return checkQtherPing();
				} else if (OpType.Gang.equals(set.getDoOpType())) {
					return checkQtherQiang();
				}
				
				for (int i = 0; i < this.room.getPlayerNum(); i++) {
					if (set.getMJSetPos(i).getmSetPos().getHandCard() != null) {
						AbsMJRoundPos nextPos = new XMMJRoundPos(this, i);
						nextPos.addOpType(OpType.Out);
						this.roundPosDict.put(nextPos.getOpPos(), nextPos);
					}
				}
			}
			notifyStart();
			return true;
		}
	}
	
	
	/**
	 * 检查抢杠胡
	 * 
	 * @param opPos
	 * @return 1：其他人可以抢杠胡 2、没有人，3、不是抢杠胡操作
	 */
	public boolean checkQtherQiang() {
		NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(OpType.Gang);
		if (null != nOpType)
			return returnOpType(nOpType);
		// 继续抓牌
		if (!startWithGetCard(set.getLastOpPos(), false)) {
			set.cleanLast();
			return false;
		}
		set.cleanLast();
		notifyStart();
		return true;
	}

	
	/**
	 * 检查平胡
	 * 
	 * @param opPos
	 * @return 1：其他人可以抢杠胡 2、没有人，3、不是抢杠胡操作
	 */
	public boolean checkQtherPing() {
		NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(
				OpType.Out);
		if (null != nOpType)
			return returnOpType(nOpType);
		// 继续抓牌
		int opPos = (set.getLastOpPos() + 1) % this.room.getPlayerNum();
		if (!startWithGetCard(opPos, true)) {
			return false;
		}
		notifyStart();
		return true;
	}

	/**
	 * 天胡
	 * @return
	 */
	public boolean checkAtFirstHu() {
		NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(OpType.TianHu);
		if (null != nOpType)
			return returnOpType(nOpType);
		AbsMJRoundPos nextPos = new XMMJRoundPos(this, this.set.getDPos());
		nextPos = nextPosOpType(nextPos);
		this.roundPosDict.put(nextPos.getOpPos(), nextPos);
		this.set.setAtFirstHu(false);
		notifyStart();
		return true;
	}
	
	/**
	 * 返回动作类型
	 * 
	 * @param nOpType
	 * @param opType
	 * @return
	 */
	protected boolean returnOpType(NextOpType nOpType) {
		AbsMJRoundPos nextPos = new XMMJRoundPos(this, nOpType.getNextPos());
		nextPos.addOpType(nOpType.getRecv());
		nextPos.addOpType(OpType.Pass);
		this.roundPosDict.put(nextPos.getOpPos(), nextPos);
		notifyStart();
		return true;
	}

	@Override
	public AbsMJRoundPos nextPosOpType(AbsMJRoundPos nextPos) {
		if (nextPos.getPos().checkOpType(0, OpType.TingYouJin)) {
			nextPos.addOpType(OpType.TingYouJin);
		} else {
			if (nextPos.getPos().checkOpType(0, OpType.Ting))
				nextPos.addOpType(OpType.Ting);
		}	
		if (nextPos.getPos().checkOpType(0, OpType.AnGang))
			nextPos.addOpType(OpType.AnGang);
		nextPos.addOpType(OpType.Out);
		return nextPos;
	}





}
