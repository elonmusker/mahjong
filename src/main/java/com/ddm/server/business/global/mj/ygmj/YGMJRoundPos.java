package com.ddm.server.business.global.mj.ygmj;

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
public class YGMJRoundPos extends AbsMJRoundPos {
	YGMJSetPos ygmjSetPos = null;
	public YGMJRoundPos(AbsMJSetRound round, int opPos) {
		this.round = round;
		this.opPos = opPos;
		this.set = round.getSet();
		this.pos = set.getMJSetPos(opPos);
		this.ygmjSetPos = (YGMJSetPos) this.pos;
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
		YGMJSetOp zjjhmjSetOp =(YGMJSetOp) this.pos.getmSetOp();
		zjjhmjSetOp.cleanGangHua();
		this.setOpCard(cardID);
		this.setOpType(opType, HuType.NotHu);
		this.ygmjSetPos.addOutCardJinSize(cardID);		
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
		// 检查 明杠 宝
		this.ygmjSetPos.addOutCardJinSize(ret,opType);
		this.setOpCard(ret);
		this.setOpType(opType, HuType.NotHu);
		this.tryEndRound(false);
		return exeCardAction(opType);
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
		// 检查 接杠 宝
		this.ygmjSetPos.addOutCardJinSize(ret,opType);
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
		// 检查 碰 宝
		this.ygmjSetPos.addOutCardJinSize(ret,opType);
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


	public int op_HuCard (WebSocketRequest request, OpType opType,HuType hType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		int ret = getLastOutCard();
		if (!doOpType(ret, opType)) {
			request.error(ErrorCode.NotAllow, "not MingYou");
			return -1;
		}
		this.setOpType(opType, hType);
		this.tryEndRound(false);
		return ret;
	}

	
	
	// 听牌看牌
	public int op_TingKan(WebSocketRequest request, OpType opType, int cardID) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		if (cardID <0 || cardID > 4) {
			return -1;
		}
		
		YGMJRoomSet ygmjSet = (YGMJRoomSet)this.set;
		if (null != ygmjSet) {
			Integer tingCardPos = this.opPos;
			if (ygmjSet.tingCardPutMap(tingCardPos)) {
				YGMJSetPos  ymPos = (YGMJSetPos) this.pos;
				if (null != ymPos) {
					ygmjSet.tingCardNotify(this.opPos);
					ymPos.setTingJinCardNum(cardID);
				}
			}
		}
		
		int ret = getLastOutCard();
		this.setOpType(opType, HuType.NotHu);
		this.tryEndRound(false);
		return ret;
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
		case Hu:
			opCardRet = op_Hu(request, opType);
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
		case TianHu:
			opCardRet = op_HuCard(request,opType,HuType.TianHu);
			break;
		case DiHu:
			opCardRet = op_HuCard(request,opType,HuType.DiHu);
			break;
		case DaDuiPeng:
			opCardRet = op_HuCard(request,opType,HuType.DaDuiPeng);
			break;
		case DDHu:
			opCardRet = op_HuCard(request,opType,HuType.DDHu);
			break;
		case QiangGangHu:
			opCardRet = op_HuCard(request,opType,HuType.QGH);
			break;
		case SSBK:
			opCardRet = op_HuCard(request,opType,HuType.SSBK);
			break;
		case PingHu:
			opCardRet = op_HuCard(request,opType,HuType.PingHu);
			break;
		case GSKH:
			opCardRet = op_HuCard(request,opType,HuType.GSKH);
			break;
		case TingKan:
			opCardRet = op_TingKan(request, opType, opCard);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

}
