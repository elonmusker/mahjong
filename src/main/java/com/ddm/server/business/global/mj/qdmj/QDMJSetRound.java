package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_KaiJin;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.qdmj.SQDMJ_PosOpCard;
import com.ddm.common.proto.c2s.iclass.qdmj.SQDMJ_StartRound;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.NextRoundOpPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJRoundPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRound;

import java.util.List;

/**
 * 青岛麻将 回合逻辑 每一次等待操作，都是一个round
 * 
 * @author Huaxing
 *
 */

public class QDMJSetRound extends AbsMJSetRound {

	public QDMJSetRound(AbsMJSetRoom set, int roundID) {
		this.roundID = roundID;
		this.set = set;
		this.room = set.getRoom();
		this.startTime = CommTime.nowSecond();
	}

	@SuppressWarnings("rawtypes")
	public void notifyStart() {
		SQDMJ_StartRound other = SQDMJ_StartRound.make(this.set.getRoom().getRoomID(), getNotify_RoundInfo(-1));
		for (int posID = 0; posID < this.room.getPlayerNum(); posID++) {		
			if (this.roundPosDict.containsKey(posID)) {
				SQDMJ_StartRound joinner = SQDMJ_StartRound.make(this.set.getRoom().getRoomID(), getNotify_RoundInfo(posID));
				this.set.getRoom().notify2Pos(posID, joinner);
			} else {
				this.set.getRoom().notify2Pos(posID, other);
			}
		}
		// 检查是否听牌
		QDMJRoomSet roomSet = (QDMJRoomSet) this.set;
		for (int posID = 0; posID < this.room.getPlayerNum(); posID++) {
			if (roomSet.getTingCardMap().containsKey(posID)) {
				this.tingHandCrad(posID);
			}
		}
	}
	/**
	 * 听金牌时，自动打牌
	 * @param posID
	 */
	public void tingHandCrad(int posID) {
		//检查是否当前操作者。
		if (waitOpPos != posID)
			return;
		WebSocketRequestDelegate request = new WebSocketRequestDelegate();
		//获取操作者信息
		AbsMJSetPos setPos = set.getMJSetPos(posID);
		if (setPos == null)
			return;
		OpType opType1 = null;
		//获取玩家的操作列表，并且遍历出允许的操作
		for (OpType opType : setPos.getmSetPos().getOpList()) {
			opType1 = checkPosList(opType);
			//如果有符合的操作
			if (null != opType1) {
				break;
			}

		}
		//获取 首牌，是否存在
		if (setPos.getmSetPos().getHandCard() != null) {
			//如果 找不到动作，默认打牌
			if (opType1 == null) {
				opType1 = OpType.Out;
			}
			//获取 首牌 ID
			int handCard = setPos.getmSetPos().getHandCard().cardID;
			if (this.set.getMJSetCard().getJin().type == handCard/100) {
				for (int i = 0; i < setPos.getmSetPos().sizePrivateCard(); i++) {
					MJCard mjCard = setPos.getmSetPos().getPrivateCard().get(i);
					if (this.set.getMJSetCard().getJin().type != mjCard.type) {
						handCard = mjCard.cardID;
						break;
					}
				}
			}
			QDMJSetPos yPos = (QDMJSetPos) setPos;

			// 操作牌
			this.opCard(request, posID, opType1, handCard);
		} else {
			if (opType1 == null)
				return;
			// 操作牌
			this.opCard(request, posID, opType1, 0);
		}
		//清除动作
		setPos.getmSetPos().cleanOpList();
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
			AbsMJSetPos setPos= set.getMJSetPos(opPos);
			BaseMJSet_Pos posInfoTingCard = null;
			BaseMJSet_Pos posInfoOther = set.getMJSetPos(opPos)
					.getNotify(false);
			BaseMJSet_Pos posInfoSelf = set.getMJSetPos(opPos).getNotify(true);
			this.set.getRoomPlayBack().playBack2Pos(
					opPos,
					SQDMJ_PosOpCard.make(room.getRoomID(), opPos,
							posInfoSelf, opType, opCardRet, false),
					set.getSetPosMgr().getAllPlayBackNotify());
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (i == opPos)
					continue;
				posInfoTingCard = setPos.getNotify(i);
				if (null == posInfoTingCard) {
					posInfoTingCard = posInfoOther;
				}				
				room.notify2Pos(i, SQDMJ_PosOpCard.make(room.getRoomID(),
						opPos, posInfoTingCard, opType, opCardRet, false));
			}
		}
	}


	
	public OpType checkPosList(OpType opType) {
		if (opType == OpType.QingYiSe) {//清一色
			return opType;
		} else if (opType == OpType.TianHu) {//天胡
			return opType;
		} else if (opType == OpType.DiHu) {//地胡
			return opType;
		} else if (opType == OpType.DaDuiPeng) {//大对碰
			return opType;
		} else if (opType == OpType.DDHu) {//对对胡
			return opType;
		} else if (opType == OpType.QiangGangHu) {//抢杠胡
			return opType;
		} else if (opType == OpType.GSKH) {//杠上开花
			return opType;
		} else if (opType == OpType.SSBK) {//十三烂
			return opType;
		} else if (opType == OpType.PingHu) {//平胡
			return opType;
		} else if (opType == OpType.Hu) {//自摸
			return opType;
		} else if (opType == OpType.Pass) {//过
			return opType;
		} else if (opType == OpType.Out) {//出牌
			return opType;
		}
		return null;
	}

	
	
	
	/**
	 * 海底捞月
	 * @param preRound
	 * @return
	 */
	private boolean tryHaiDiLaoYue (int opPos) {	
		QDMJRoomSet roomSet = (QDMJRoomSet) this.set;
		roomSet.setHaiDi(true);
		
		int count = 0;
		for (int i = 1; i <= this.room.getPlayerNum();i++) {
			int nextOpPos = (opPos + i) % this.room.getPlayerNum();
			if (!startWithGetCard(nextOpPos, true))
				return false;
			if (this.roundPosDict.get(nextOpPos).getRecieveOpTypes().size() > 0 ) {
//				notifyStart();
//				return true;
				
			} else {
				this.roundPosDict.get(nextOpPos).setOpType(OpType.Not);
				count++;
			}
		}
		
		notifyStart();
		
		if (count == this.room.getPlayerNum()) {
			return false;
		}
		return true;
	}

	public boolean startWithGetCard(int pos, boolean isNormalMo) {
		
		// 抓牌
		if (null == this.set.getMJSetPos(pos).getmSetPos().getHandCard()) { // 作弊情况下，已经有手牌
			if (null == this.set.getCard(pos, isNormalMo))
				return false;
		}
		if (this.set.isAtFirstHu()) {
			QDMJRoom<?> room = (QDMJRoom<?>) this.room;
			if(room.isGameWF(QDMJWf.LaiZi))
				MJActMrg.getKaiJin(MJ_KaiJin.Jin_YG.value()).getKaiJinCard(this.set);
			this.set.sendSetPosCard();
			this.set.getSetPosMgr().checkOpType(this.set.getDPos(), 0,OpType.TianHu);
			NextOpType nOpType = this.set.getSetPosMgr().exeCardAction(OpType.TianHu);
			if (null != nOpType) {
				AbsMJRoundPos tmPos = new QDMJRoundPos(this, nOpType.getNextPos());
				tmPos.addOpType(nOpType.getRecv());
				tmPos.addOpType(OpType.Pass);
				this.roundPosDict.put(tmPos.getOpPos(), tmPos);
				return true;
			}
			this.set.setAtFirstHu(false);
		}
		return MJRoundPos(pos);
	}
	
	
	private boolean MJRoundPos (int pos) {
		AbsMJRoundPos tmPos = new QDMJRoundPos(this, pos);
		tmPos.getPos().getmSetPos().cleanOpCardType();
		tmPos.addOpType(tmPos.getPos().recieveOpTypes());
		this.roundPosDict.put(tmPos.getOpPos(), tmPos);
		return true;
	}
	
	/**
	 * 获取牌
	 * */
	public boolean startWithGetCardEx(int pos, boolean isNormalMo) {
		//判断海底捞月
		if (this.set.getMJSetCard().getRandomCard().getSize() == QDMJSetCard.LEFTMA + this.room.getPlayerNum()) {
			return tryHaiDiLaoYue(pos);
		}else{
			return startWithGetCard(pos, isNormalMo);
		}
	}

	// 尝试开始回合, 如果失败，则set结束
	public boolean tryStartRound() {

		AbsMJSetRound preRound = getPreRound(); // 前一个可参考的操作round
		// 第一次，庄家作为操作者，抓牌，等待出牌
		if (null == preRound) {
			int opPos = this.set.getDPos();
			if (!startWithGetCardEx(opPos, true))
				return false;
			this.notifyStart();
			return true;
		}
		//扭牌
		if (preRound.getOpType() == OpType.NiuPai) {
			return tryStartRoundNiuPai(preRound);
		}
		
		//扣听
		if (preRound.getOpType() == OpType.KouTing) {
			return tryStartRoundKouTing(preRound);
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
				AbsMJRoundPos nextPos = new QDMJRoundPos(this, pos);
				if (curOpPos.posOpTypeMap.size() > 0) {
					if (curOpPos.posOpTypeMap.containsKey(pos)) {
						nextPos.addOpType(curOpPos.posOpTypeMap.get(pos));
					}
				} else {
					nextPos.addOpType(curOpPos.recieveOpTypes);
				}
				nextPos.addOpType(OpType.Pass);
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			this.notifyStart();
			return true;
		}
		// 无人接手
		else {
			// 只能顺序的抓牌，打牌
			opPos = (opPos + 1) % this.room.getPlayerNum();
			if (!startWithGetCardEx(opPos, true))
				return false;
			notifyStart();
			return true;
		}
	}
	
	/**
	 * 扣听
	 * @param preRound
	 * @return
	 */
	private boolean  tryStartRoundKouTing (AbsMJSetRound preRound) {
		int opPos = preRound.getOpPos();
		// 出牌对应的接手操作
		if (preRound.sizeNextRoundOpList() > 0) {
			NextRoundOpPos<AbsMJSetRound> curOpPos = preRound
					.removeNextRountOpList(0);
			for (int pos : curOpPos.opPos) {
				AbsMJRoundPos nextPos = new QDMJRoundPos(this, pos);
				if (curOpPos.posOpTypeMap.size() > 0) {
					if (curOpPos.posOpTypeMap.containsKey(pos)) {
						nextPos.addOpType(curOpPos.posOpTypeMap.get(pos));
					}
				} else {
					nextPos.addOpType(curOpPos.recieveOpTypes);
				}
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			this.notifyStart();
			return true;
		}
		// 无人接手
		else {
			// 只能顺序的抓牌，打牌
			opPos = (opPos + 1) % this.room.getPlayerNum();
			if (!startWithGetCardEx(opPos, true))
				return false;
			notifyStart();
			return true;
		}
	}
	
	/**
	 * 扣听
	 * @param preRound
	 * @return
	 */
	private boolean  tryStartRoundNiuPai (AbsMJSetRound preRound) {
		int opPos = preRound.getOpPos();
		QDMJSetPos setPos =  (QDMJSetPos) this.set.getMJSetPos(opPos);
		if (setPos.check_DongNanXiBei()) {
			if (!startWithGetCardEx(opPos, false))
				return false;
			notifyStart();
			return true;
		}
		
		// 出牌对应的接手操作
		if (preRound.sizeNextRoundOpList() > 0) {
			NextRoundOpPos<AbsMJSetRound> curOpPos = preRound
					.removeNextRountOpList(0);
			for (int pos : curOpPos.opPos) {
				AbsMJRoundPos nextPos = new QDMJRoundPos(this, pos);
				if (curOpPos.posOpTypeMap.size() > 0) {
					if (curOpPos.posOpTypeMap.containsKey(pos)) {
						nextPos.addOpType(curOpPos.posOpTypeMap.get(pos));
					}
				} else {
					nextPos.addOpType(curOpPos.recieveOpTypes);
					nextPos.addOpType(OpType.Out);
				}
				this.roundPosDict.put(nextPos.getOpPos(), nextPos);
			}
			this.waitDealRound = preRound; // 本轮，接手处理 preRound
			this.notifyStart();
			return true;
		}
		// 无人接手
		else {
			// 只能顺序的抓牌，打牌
//			opPos = (opPos + 1) % this.room.getPlayerNum();
			if (!startWithGetCardEx(opPos, true))
				return false;
			notifyStart();
			return true;
		}
	}
	
	
	/**
	 * 扣听
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundPeng (AbsMJSetRound preRound) {
		AbsMJRoundPos nextPos = new QDMJRoundPos(this, preRound.getOpPos());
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
		AbsMJRoundPos nextPos = new QDMJRoundPos(this, preRound.getOpPos());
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
				AbsMJRoundPos nextPos = new QDMJRoundPos(this, pos);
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
			if (!startWithGetCardEx(opPos, false))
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
		if (!startWithGetCardEx(preRound.getOpPos(), false))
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
				AbsMJRoundPos nextPos = new QDMJRoundPos(this, pos);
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
						AbsMJRoundPos nextPos = new QDMJRoundPos(this, i);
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
		if (!startWithGetCardEx(set.getLastOpPos(), false)) {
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
		if (!startWithGetCardEx(opPos, true)) {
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
		if (null != nOpType){
			return returnOpType(nOpType);
		}
		AbsMJRoundPos nextPos = new QDMJRoundPos(this, this.set.getDPos());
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
		AbsMJRoundPos nextPos = new QDMJRoundPos(this, nOpType.getNextPos());
		nextPos.addOpType(nOpType.getRecv());
		nextPos.addOpType(OpType.Pass);
		this.roundPosDict.put(nextPos.getOpPos(), nextPos);
		notifyStart();
		return true;
	}

	@Override
	public AbsMJRoundPos nextPosOpType(AbsMJRoundPos nextPos) {
		if (nextPos.getPos().checkOpType(0, OpType.Ting))
			nextPos.addOpType(OpType.Ting);
		if (nextPos.getPos().checkOpType(0, OpType.AnGang))
			nextPos.addOpType(OpType.AnGang);
		nextPos.addOpType(OpType.Out);
		return nextPos;
	}
	
	/**
	 * 判断扭牌是否是东南西北
	 * */
	private boolean check_DongNanXiBei(int pos) {
		AbsMJSetPos setPos = this.set.getPosDict().get(pos);
		List<Integer> tempList = setPos.getmSetPos().getPublicCardList().get(setPos.getmSetPos().sizePublicCardList() - 1);
		if (tempList.get(0) == OpType.NiuPai.value() && tempList.size() == 7) {
			return true;
		}
		return false;
	}
}
