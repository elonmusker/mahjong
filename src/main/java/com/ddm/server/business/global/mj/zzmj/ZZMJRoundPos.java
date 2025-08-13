package com.ddm.server.business.global.mj.zzmj;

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
public class ZZMJRoundPos extends AbsMJRoundPos {

	public ZZMJRoundPos(AbsMJSetRound round, int opPos) {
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
		
//		this.fenBin(cardID);
		
		return exeCardAction(opType);

	}

	
	
//	/**
//	 * 分饼操作
//	 * 
//	 * @param cardID
//	 */
//	private void fenBin(int cardID) {
//		if (!this.set.getRoom().RoomCfg(ZZMJCfg.FenBing))
//			return;
//		if (!set.getFenBing().isFenBing())
//			return;
//		int cardType = cardID / 100;
//		// 如果是房主出牌
//		if (opPos == set.getDPos()) {
//			set.getFenBing().setdPosCard(cardType);
//			set.getFenBing().setFenBinNum(0);
//		} else if (set.getFenBing().getdPosCard() == cardType) {
//			// 记录分饼			
//			set.getFenBing().setFenBinNum(set.getFenBing().getFenBinNum()+1);
//			// 判断记录的分饼次数是否满足分饼成功。
//			if (set.getFenBing().getFenBinNum() == 3) {
//				if (GameServer.DEBUG)
//					System.out.println("分饼成功， " + set.getFenBing().getdPosCard() + "！");
//				set.getRoomPlayBack().playBack2All(SZZMJ_FenBing.make(set.getRoom().getRoomID()));
//				set.getFenBing().addFenBin(new FenBingEntity(set.getFenBing().getdPosCard(),set.getFenBing().getFenBinContinuity()));
//				set.getFenBing().setFenBinContinuity(set.getFenBing().getFenBinContinuity()+1);
//			}
//		} else {	
//			set.getFenBing().setdPosCard(0);
//			set.getFenBing().setFenBinContinuity(1);
//			set.getFenBing().setFenBing(false);
//		}
//	}
	
	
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

	
	// 明游
	public int op_GuangYou(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// pos 碰牌
		int ret = getLastOutCard();
		if (!doOpType(ret, opType)) {
			request.error(ErrorCode.NotAllow, "not MingYou");
			return -1;
		}
		this.setOpType(opType, HuType.NotHu);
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
	 * 单游
	 * @param request
	 * @return
	 */
	public int op_DanYou(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了单游
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.DanYou);
		return 0;
	}

	/**
	 * 双游
	 * @param request
	 * @return
	 */
	public int op_ShuangYou(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了双游
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.ShuangYou);
		return 0;
	}

	
	/**
	 * 三游
	 * @param request
	 * @return
	 */
	public int op_SanYou(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了三游
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.SanYou);
		return 0;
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
		case DanYou:
			opCardRet = op_DanYou(request, opType);
			break;
		case ShuangYou:
			opCardRet = op_ShuangYou(request, opType);
			break;
		case SanYou:
			opCardRet = op_SanYou(request, opType);
			break;
		case QiangGangHu:
			opCardRet = op_QiangGangHu(request,opType);
			break;
		case QiangJin:
			opCardRet = op_QiangJin(request,opType);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

}
