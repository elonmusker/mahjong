package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJRoundPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRound;

/**
 * 一个round回合中，可能同时等待多个pos进行操作，eg:抢杠胡
 * 
 * @author Administrator
 *
 */
public class HBYXMJRoundPos extends AbsMJRoundPos {

	public HBYXMJRoundPos(AbsMJSetRound round, int opPos) {
		this.round = round;
		this.opPos = opPos;
		this.set = round.getSet();
		this.pos = set.getMJSetPos(opPos);
	}

	// / ==================================================
	// / 2 操作手牌
	// 2.1打牌
	public int op_OutCard(WebSocketRequest request, OpType opType, int cardID) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 出牌
		MJCard card = getCardByID(cardID);
		if (null == card) {
			request.error(ErrorCode.NotAllow, "1not find cardID:" + cardID);
			return -1;
		}
		if (!outCard(card)) {
			request.error(ErrorCode.NotAllow, "2not find cardID:" + cardID);
			return -1;
		}

		// =====================================
		HBYXMJSetOp hSetOp =(HBYXMJSetOp) this.pos.getmSetOp();
		hSetOp.cleanGangHua();
		HBYXMJSetPos hPos = (HBYXMJSetPos) this.pos;
		if (hPos.isTwoJin()) {
			if (hPos.getmSetPos().isJinCard() < 2 ) {
				hPos.setTwoJin(false);
			}
		}
		
		if (hPos.addPiZiPoint(cardID)) {
			this.setOpType(OpType.Gang, HuType.NotHu);
			this.setOpCard(cardID);
			return exeCardAction(OpType.Gang);
		} else {
			this.setOpCard(cardID);
			this.setOpType(opType, HuType.NotHu);
			return exeCardAction(opType);
		}

	}

	
	
	// 2.2胡牌
	public int op_Hu(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		if (!doOpType(0, opType)) {
			request.error(ErrorCode.NotAllow, "not hu");
			return -1;
		}
		this.setOpType(opType, HuType.ZiMo);
		return 0;
	}

	// 2.3暗杠
	public int op_AnGang(WebSocketRequest request, OpType opType, int cardID) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		if (!doOpType(cardID, opType)) {
			request.error(ErrorCode.NotAllow, "not doAnGang");
			return -1;
		}

		this.setOpCard(cardID);
		this.setOpType(opType, HuType.NotHu);
		this.tryEndRound(false);
		return cardID;
	}

	// 2.4明杠
	public int op_Gang(WebSocketRequest request, OpType opType) {

		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos
		int ret = pos.getmSetPos().getOpCardId();
		if (!doOpType(ret, opType)) {
			request.error(ErrorCode.NotAllow, "not op_Gang");
			return -1;
		}
		this.setOpCard(ret);
		this.setOpType(opType, HuType.NotHu);
		this.tryEndRound(false);
		return exeCardAction(opType);
	}

	// 2.2抢杠胡
	public int op_QiangGangHu(WebSocketRequest request,OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		if (!doOpType(0, opType)) {
			request.error(ErrorCode.NotAllow, "not QiangGangHu");
			return -1;
		}
		this.setOpType(opType, HuType.QGH);
		return 0;
	}

	// 3.0接杠
	public int op_JieGang(WebSocketRequest request, OpType opType) {

		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;

		// pos 碰牌
		int ret = getLastOutCard();
		if (!doOpType(ret, opType)) {
			request.error(ErrorCode.NotAllow, "not op_JieGang");
			return -1;
		}

		this.setOpType(opType, HuType.NotHu);
		this.clearLastOutCard();
		this.tryEndRound(false);
		return ret;
	}

	// 3 接打牌
	// 3.1过
	public int op_Pass(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		this.setOpType(opType, HuType.NotHu);
		this.tryEndRound(false);
		return 0;
	}

	// 3.2碰
	public int op_Peng(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		int ret = getLastOutCard();
		if (!doOpType(ret, opType)) {
			request.error(ErrorCode.NotAllow, "not doGang");
			return -1;
		}
		this.setOpType(opType, HuType.NotHu);
		this.clearLastOutCard();
		this.tryEndRound(false);
		return ret;
	}

	// 3.2吃
	public int op_Chi(WebSocketRequest request, OpType opType, int cardID) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 吃牌
		int ret = getLastOutCard();
		if (!doOpType(cardID, opType)) {
			request.error(ErrorCode.NotAllow, "not chi");
			return -1;
		}
		this.setOpType(opType, HuType.NotHu);
		this.clearLastOutCard();
		this.tryEndRound(false);
		return ret;
	}




	
	

	

	/**
	 * 麻将胡
	 * @param request
	 * @return
	 */
	public int op_HuType(WebSocketRequest request, OpType opType,HuType hType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了胡牌
		this.doOpType(0, opType);
		this.setOpType(opType, hType);
		return 0;
	}

	


	
	// 暂未实现 TODO
	public int op_Default() {
		this.tryEndRound(false);
		return 0;
	}

	@SuppressWarnings("unused")
	public int op(WebSocketRequest request, OpType opType, int opCard) {
		int opCardRet = -1;
		if (this.getOpType() != null) {
			// request.error(ErrorCode.NotAllow, "opPos has opered");
			return opCardRet;
		}

		boolean checkFlashOut = false;
		switch (opType) {
		case Out:
			opCardRet = op_OutCard(request, opType, opCard);
			checkFlashOut = true;
			break;
		case AnGang:
			opCardRet = op_AnGang(request, opType, opCard);
			break;
		case JieGang:
			opCardRet = op_JieGang(request, opType);
			break;
		case Gang:
			opCardRet = op_Gang(request, opType);
			break;
		case Pass:
			opCardRet = op_Pass(request, opType);
			break;
		case Peng:
			opCardRet = op_Peng(request, opType);
			break;
		case Chi:
			opCardRet = op_Chi(request, opType, opCard);
			break;
		case Hu:
			opCardRet = op_HuType(request, opType, HuType.PiHu);
			break;
		case MenZi:
			opCardRet = op_HuType(request, opType, HuType.MenZi);
			break;
		case DDHu:
			opCardRet = op_HuType(request, opType, HuType.DDHu);
			break;
		case QiangGangHu:
			opCardRet = op_QiangGangHu(request, opType);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

}
