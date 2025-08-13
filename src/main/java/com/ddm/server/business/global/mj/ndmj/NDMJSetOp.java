package com.ddm.server.business.global.mj.ndmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

public class NDMJSetOp extends AbsMJSetOp {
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
			doOpType =	MJActMrg.getChi(MJActMrg.NORMAL).doChi(mSetPos, cardID);
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).doPeng(mSetPos);
			break;		
		case Hu:
			doOpType = true;
			break;
		case DDHu:
			doOpType = doPingHu(mSetPos);
			break;
		case JinQue:
			doOpType = doPingHu(mSetPos);
			break;
		case JinLong:
			doOpType = doPingHu(mSetPos);
			break;
		case QingYiSe:
			doOpType = doPingHu(mSetPos);
			break;
		case JinGang:
			doOpType = doPingHu(mSetPos);
			break;
		case DiHu:
			doOpType = doPingHu(mSetPos);
			break;
		case TianHu:
			doOpType = doPingHu(mSetPos);
			break;
		case PingHu:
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
			if (mSetPos.isJinCard() == 4)
				break;
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			if (mSetPos.isJinCard() == 4)
				break;
			isOpType = MJActMrg.getGang(MJActMrg.NORMAL).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Chi:
			isOpType =	MJActMrg.getChi(MJActMrg.NORMAL).checkChiCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos,mSetPos.allCards(),cardType);
			break;	
		case SanJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 3);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.NDMJ.value()).checkTingList(mSetPos);
			break;
		case QingYiSe:
			isOpType = MJActHuMrg.getHunYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case JinQue:
			isOpType = MJActHuMrg.getJinQueHu(MJActHuMrg.NORMAL).checkJinQue(mSetPos,mSetPos.allCards(), cardType);
			break;
		case JinLong:
			isOpType = MJActHuMrg.getJinLongHu(MJActHuMrg.NORMAL).checkLongQue(mSetPos,mSetPos.allCards(), cardType);
			break;
		case JinGang:
			isOpType = MJActHuMrg.getJinGang(MJActHuMrg.NORMAL).checkJinGang(mSetPos,mSetPos.allCards(), cardType);
			break;
		case DDHu:
			isOpType = MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case SiJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 4);
			break;
		default:
			break;
		}
		return isOpType;
	}
		
	public boolean doPingHu(MJSetPos mSetPos) {	
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();
			mSetPos.setHandCard(new MJCard(lastOutCard));
			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}
	

	
}
