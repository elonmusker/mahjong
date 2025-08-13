package com.ddm.server.business.global.mj.fzmj;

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
public class FZMJRoundPos extends AbsMJRoundPos {

	public FZMJRoundPos(AbsMJSetRound round, int opPos) {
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

		this.setOpCard(cardID);
		this.setOpType(opType, HuType.NotHu);
		return exeCardAction(opType);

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
		return ret;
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
			request.error(ErrorCode.NotAllow, "not op_Peng");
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
	 * 抢金
	 * 
	 * @param request
	 * @return
	 */
	public int op_QiangJin(WebSocketRequest request,OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.QiangJin);
		return HuType.QiangJin.value();
	}

	
	/**
	 * 天胡
	 * 
	 * @param request
	 * @return
	 */
	public int op_TianHu(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.TianHu);
		return HuType.TianHu.value();
	}

	/**
	 * 平胡
	 * 
	 * @param request
	 * @return
	 */
	public int op_PingHu(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了平胡
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.PingHu);
		return 0;
	}

	/**
	 * 三金倒
	 * @param request
	 * @return
	 */
	public int op_SanJinDao(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了三金倒
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.SanJinDao);
		return 0;
	}
	
	
	/**
	 * 清一色
	 * @param request
	 * @return
	 */
	public int op_QingYiSe(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了清一色
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.QingYiSe);
		return 0;
	}

	/**
	 * 混一色
	 * @param request
	 * @return
	 */
	public int op_HunYiSe(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了混一色
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.HunYiSe);
		return 0;
	}
	
	/**
	 * 金龙
	 * 
	 * @param request
	 * @return
	 */
	public int op_JinLong(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了金龙
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.JinLong);
		return 0;
	}
	
	/**
	 * 金雀
	 * 
	 * @param request
	 * @return
	 */
	public int op_JinQue(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了金雀
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.JinQue);
		return 0;
	}

	
	/**
	 * 金雀
	 * 
	 * @param request
	 * @return
	 */
	public int op_Jin(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了金雀
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.JinQue);
		return 0;
	}

	/**
	 * 无花无杠
	 * 
	 * @param request
	 * @return
	 */
	public int op_WHuaWGang(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了无花无杠
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.WHuaWGang);
		return 0;
	}
	/**
	 * 一张花
	 * 
	 * @param request
	 * @return
	 */
	public int op_YiZhangHua(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了一张花
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.YiZhangHua);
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
		case SanJinDao:
			opCardRet = op_SanJinDao(request, opType);
			break;
		case Chi:
			opCardRet = op_Chi(request, opType, opCard);
			break;
		case TianHu:
			opCardRet = op_TianHu(request, opType);
			break;
		case PingHu:
			opCardRet = op_PingHu(request, opType);
			break;
		case QingYiSe:
			opCardRet = op_QingYiSe(request, opType);
			break;
		case HunYiSe:
			opCardRet = op_HunYiSe(request, opType);
			break;
		case JinLong:
			opCardRet = op_JinLong(request, opType);
			break;
		case JinQue:
			opCardRet = op_JinQue(request, opType);
			break;
		case WHuaWGang:
			opCardRet = op_WHuaWGang(request, opType);
			break;
		case YiZhangHua:
			opCardRet = op_YiZhangHua(request, opType);
			break;
		case QiangJin:
			opCardRet = op_QiangJin(request, opType);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

}
