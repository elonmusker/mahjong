package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJRoundPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRound;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 一个round回合中，可能同时等待多个pos进行操作，eg:抢杠胡
 * 
 * @author Administrator
 *
 */
public class QDMJRoundPos extends AbsMJRoundPos {

	public QDMJRoundPos(AbsMJSetRound round, int opPos) {
		this.round = round;
		this.opPos = opPos;
		this.set = round.getSet();
		this.pos = set.getMJSetPos(opPos);
	}

	
	/**
	 * 无赖子玩法吃牌 三四福时需要处理
	 * */
	public boolean checkCanOutCard( int cardID) {
		if(this.opType  != OpType.Chi){
			return true;
		}
		
		//不是赖子玩法直接通过
		QDMJRoom<?> room = (QDMJRoom<?>) this.set.getRoom();
		if (room.isGameWF(QDMJWf.LaiZi)) {
			return true;
		}
		
		if (chiCount(this.pos.getmSetPos()) <= 2) {
			return true;
		}
		MJSetPos mSetPos = this.pos.getmSetPos(); 
		List<Integer> tempList = mSetPos.getPublicCardList().get(mSetPos.sizePublicCardList() - 1);
		tempList.remove(0);
		tempList.remove(1);
		tempList.remove(2);
		Collections.sort(tempList, new Comparator<Integer>() {
			@Override
			public int compare(Integer o1, Integer o2) {
				int oType1 = o1 / 100;
				int oType2 = o2 / 100;
				return oType2 - oType1;
			}
		});
		if (tempList.get(0)/100 == cardID/100  || cardID/100 == (tempList.get(2)/100 + 1)) {
			return true;
		}
		
		return false;
	}
	
	/**
	 * 吃了几首
	 * */
	public int  chiCount(MJSetPos mSetPos) {
		int count = 0;
		for (List<Integer> list: mSetPos.getPublicCardList()) {
			if (list.get(0) == OpType.Chi.value()) {
				count++;
			}
		}
		return count;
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
		
		if (this.pos.getmSetPos().getBiChuList().size() > 0 && !this.pos.getmSetPos().getBiChuList().contains(cardID/100)) {
			request.error(ErrorCode.NotAllow, "can not op the card");
			return -1;
		}
		
		QDMJSetOp hSetOp =(QDMJSetOp) this.pos.getmSetOp();
		
		//金不能打出
		if (this.pos.getmSetPos().jinTypes().contains(card.type)) {
			request.error(ErrorCode.NotAllow, "can not op jin card");
			return -1;
		}
		
		if (!outCard(card)) {
			request.error(ErrorCode.NotAllow, "2not find cardID:" + cardID);
			return -1;
		}
		
		if (!checkCanOutCard(cardID)) {
			request.error(ErrorCode.NotAllow, "can not open");
			return -1;
		}
		
		

		// =====================================
		
		hSetOp.cleanGangHua();
		this.pos.getmSetPos().clearBiChuList();
		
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
		if (checkAllJin()) {
			setDanDiao();
			return 0;
		} else {
			this.setOpCard(ret);
			this.setOpType(opType, HuType.NotHu);
			this.tryEndRound(false);
			return exeCardAction(opType);
		}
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
		
		if (this.pos.checkOpType(this.set.getLastOutCard(), OpType.Hu)) {
			QDMJSetPos setPos = (QDMJSetPos) this.pos;
			setPos.addLouHuCard(this.set.getLastOutCard());
		}
		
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
		if (checkAllJin()) {
			setDanDiao();
			return 0;
		} else {
			this.setOpType(opType, HuType.NotHu);
			this.clearLastOutCard();
			this.tryEndRound(false);
			return ret;
		}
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
		if (checkAllJin()) {
			setDanDiao();
			return 0;
		} else {
			this.setOpType(opType, HuType.NotHu);
			this.clearLastOutCard();
			this.tryEndRound(false);
			return ret;
		}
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
		if (MJHuOpType.PingHu.equals(this.pos.getmSetPos().getmHuOpType())) {
			hType = HuType.ZhuoPao;
		}else{
			hType = HuType.ZiMo;
		}
		this.setOpType(opType, hType);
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
		this.setOpType(opType, HuType.ZiMo);
		return 0;
	}

	
	/**
	 * 单吊
	 * @param request
	 * @return
	 */
	public int op_KouTing(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		this.setOpType(opType, HuType.NotHu);
		QDMJSetPos pos = (QDMJSetPos) this.pos;
		pos.setKouTing(true);
		this.tryEndRound(false);
		return exeCardAction(opType);
	}

	
	
	/**
	 * 四金倒
	 * @param request
	 * @return
	 */
	public int op_SiJinDao(WebSocketRequest request, OpType opType) {
		// 操作错误
		if (errorOpType(request, opType) <= 0)
			return -1;
		// 点击了三金倒
		this.doOpType(0, opType);
		this.setOpType(opType, HuType.SiJinDao);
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
		case TianHu:
			opCardRet = op_HuType(request,opType,HuType.TianHu);
			break;
		case DiHu:
			opCardRet = op_HuType(request,opType,HuType.DiHu);
			break;
		case Hu:
			opCardRet = op_HuType(request, opType, HuType.PiHu);
			break;
		case GSKH:
			opCardRet = op_HuType(request,opType,HuType.GSKH);
		case DaDuiPeng:
			opCardRet = op_HuType(request, opType, HuType.DaDuiPeng);
			break;
		case DDHu:
			opCardRet = op_HuType(request, opType, HuType.DDHu);
			break;
		case QingYiSe:
			opCardRet = op_HuType(request, opType, HuType.QingYiSe);
			break;
		case HunYiSe:
			opCardRet = op_HuType(request, opType, HuType.HunYiSe);
			break;
		case HaiDiLao:
			opCardRet = op_HuType(request, opType, HuType.HaiDiLao);
			break;
		case QiangGangHu:
			opCardRet = op_HuType(request, opType, HuType.QGH); //op_QiangGangHu(request, opType);
			break;
		case DanDiao:
			opCardRet = op_HuType(request, opType, HuType.DanDiao); //op_DanDiao(request,opType);
			break;
		case SiJinDao:
			opCardRet = op_HuType(request, opType, HuType.SiJinDao); //op_SiJinDao(request, opType);
			break;
		case KouTing:
			opCardRet = op_KouTing(request, opType);
			break;
			
		case NiuPai:
			break;
		case BuQiuR:
			opCardRet = op_HuType(request, opType, HuType.BuQiuR);
			break;	
		case SanAnKe:
			opCardRet = op_HuType(request, opType, HuType.SanAnKe);
			break;
		case QingLong:
			opCardRet = op_HuType(request, opType, HuType.QingLong);
			break;
		case PingHu:
			opCardRet = op_HuType(request, opType, HuType.ZhuoPao);
			break;
		default:
			break;
		}
		request.response();
		return opCardRet;
	}

	
	/**
	 * 手上剩余的牌全部为赖子的时候  强制胡牌  手把一
	 * */
	public boolean checkAllJin() {
		return this.pos.getmSetPos().isJinCard() == this.pos.getmSetPos().allCards().size();
	}
	
	/**
	 * 设置手把一
	 * */
	public void  setDanDiao() {
		this.doOpType(0, OpType.DanDiao);
		this.setOpType(opType, HuType.ZiMo);
		QDMJSetPos setPos = (QDMJSetPos) this.pos;
		setPos.addHuOpType(OpType.DanDiao);
		this.pos.getmSetPos().setmHuOpType(MJHuOpType.ZiMo);
		this.pos.getmSetPos().addPrivateCard(this.pos.getmSetPos().getHandCard());
		this.pos.getmSetPos().cleanHandCard();
		this.set.endSet();
	}
}
