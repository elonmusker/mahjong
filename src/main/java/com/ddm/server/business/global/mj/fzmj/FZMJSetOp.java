package com.ddm.server.business.global.mj.fzmj;

import com.ddm.common.cenum.mj.MJCEnum.FZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.MJCardCfg;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Chi;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_QiangJin;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

import java.util.ArrayList;
import java.util.List;

public class FZMJSetOp extends AbsMJSetOp {
	private List<MJCard> qiangJinList = new ArrayList<MJCard>();
	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).doAnGang(mSetPos,cardID);
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(MJActMrg.NORMAL).doBuGang(mSetPos);
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).doJieGang(mSetPos);
			break;
		case Chi:
			doOpType =	MJActMrg.getChi(MJ_Chi.Not_BaiBan.value()).doChi(mSetPos, cardID);
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).doPeng(mSetPos);
			break;		
		case QiangJin:
			doOpType = MJActHuMrg.getQiangJinHu(MJ_QiangJin.FZMJ.value()).doQiangJin(mSetPos, this.qiangJinList);
			break;
		case Hu:
			doOpType = true;
			break;
		case TianHu:
			doOpType = doPingHu(mSetPos);
			break;
		case PingHu:
			doOpType = doPingHu(mSetPos);
			break;
		case QingYiSe:
			doOpType = doPingHu(mSetPos);
			break;
		case HunYiSe:
			doOpType = doPingHu(mSetPos);
			break;
		case JinLong:
			doOpType = doPingHu(mSetPos);
			break;
		case JinQue:
			doOpType = doPingHu(mSetPos);
			break;
		case WHuaWGang:
			doOpType = doPingHu(mSetPos);
			break;
		case YiZhangHua:
			doOpType = doPingHu(mSetPos);
			break;
		default:
			break;
		}
		return doOpType;
	}
	
	
	@Override
	public boolean checkOpType(MJSetPos mSetPos, int cardID, OpType opType) {
		int cardType = cardID/100;
		boolean isOpType = false;
		switch (opType) {
		case AnGang:
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			isOpType = MJActMrg.getGang(MJActMrg.NORMAL).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Chi:
			isOpType =	MJActMrg.getChi(MJ_Chi.Not_BaiBan.value()).checkChiCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,mSetPos.allCards(),true,cardType);
			break;
		case JinQue:
			isOpType = MJActHuMrg.getJinQueHu(MJActHuMrg.NORMAL).checkJinQue(mSetPos,mSetPos.allCards(),cardType);
			break;
		case JinLong:
			if (mSetPos.getMJSetRoom().getRoom().RoomCfg(FZMJCfg.JinLong)) {
				isOpType = MJActHuMrg.getJinLongHu(MJActHuMrg.NORMAL).checkLongQue(mSetPos,mSetPos.allCards(),cardType);
			}
			break;
		case YiZhangHua:
			isOpType = MJActHuMrg.getYiZhangHua(MJActHuMrg.NORMAL).checkYiZhangHua(mSetPos,mSetPos.allCards(),MJCardCfg.FENG,cardType);
			break;
		case WHuaWGang:
			isOpType = MJActHuMrg.getWHuWGang(MJActHuMrg.NORMAL).checkWHuWGang(mSetPos,mSetPos.allCards(), MJCardCfg.FENG,cardType);
			break;		
		case HunYiSe:
			if (mSetPos.getMJSetRoom().getRoom().RoomCfg(FZMJCfg.QHYiSe)) {
				isOpType = MJActHuMrg.getHunYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,mSetPos.allCards(),cardType);
			}
			break;	
		case QingYiSe:
			if (mSetPos.getMJSetRoom().getRoom().RoomCfg(FZMJCfg.QHYiSe)) {
				isOpType = MJActHuMrg.getQingYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,mSetPos.allCards(),cardType);
			}
			break;		
		case QiangJin:
			isOpType = this.checkQiangJin(mSetPos);
			break;
		case SanJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 3);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.FZMJ.value()).checkTingList(mSetPos);
			break;
		default:
			break;
		}
		return isOpType;
	}
	
	/**
	 * 检查抢金
	 * @param mSetPos
	 * @return
	 */
	private boolean checkQiangJin (MJSetPos mSetPos) {
		List<MJCard> qiangJin = MJActHuMrg.getQiangJinHu(MJ_QiangJin.FZMJ.value()).qiangJinHuCard(mSetPos, 17);
		if (null == qiangJin)
			return false;
		this.qiangJinList = qiangJin;
		return true;

	}
	
	public boolean doPingHu(MJSetPos mSetPos) {	
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();
//			int fromPos = mSetPos.getMJSetCard().getCardByID(lastOutCard).ownnerPos;
			mSetPos.setHandCard(new MJCard(lastOutCard));
			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}

	
}
