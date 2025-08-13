package com.ddm.server.business.global.mj.npgzmj;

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
public class NPGZMJRoundPos extends AbsMJRoundPos {

	public NPGZMJRoundPos(AbsMJSetRound round, int opPos) {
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
	 * 对对胡
	 * @param request
	 * @return
	 */
	public int op_ddHu(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了对对胡
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DDHu);
		return 0;
	}
	
	/**
	 * 地胡
	 * @param request
	 * @return
	 */
	public int op_DiHu(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了地胡
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DiHu);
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
	 * 大三元
	 * @param request
	 * @return
	 */
	public int op_DaSanYuan(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了大三元
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DaSanYuan);
		return 0;
	}

	
	/**
	 * 大对碰
	 * @param request
	 * @return
	 */
	public int op_DaDuiPeng(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了大对碰
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DaDuiPeng);
		return 0;
	}

	/**
	 * 单吊
	 * @param request
	 * @return
	 */
	public int op_DanDiao(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了单吊
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DanDiao);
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

		case Hu:
			opCardRet = op_Hu(request, opType);
			break;
		case DDHu:
			opCardRet = op_ddHu(request, opType);
			break;
		case DiHu:
			opCardRet = op_DiHu(request, opType);
			break;
		case TianHu:
			opCardRet = op_TianHu(request, opType);
			break;
		case QingYiSe:
			opCardRet = op_QingYiSe(request, opType);
			break;
		case QiangGangHu:
			opCardRet = op_QiangGangHu(request,opType);
			break;
		case DaDuiPeng:
			opCardRet = op_DaDuiPeng(request,opType);
			break;
		case DaSanYuan:
			opCardRet = op_DaSanYuan(request,opType);
			break;
		case DanDiao:
			opCardRet = op_DanDiao(request,opType);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

}
