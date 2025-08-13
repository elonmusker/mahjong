package com.ddm.server.business.global.mj.npmj;

import com.ddm.common.cenum.mj.MJCEnum.HZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

public class NPMJSetOp extends AbsMJSetOp {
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
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).doPeng(mSetPos);
			break;		
		case Hu:
			doOpType = true;
			break;
		case DDHu:
			doOpType = doPingHu(mSetPos);
			break;
		case QingYiSe:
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
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			isOpType = MJActMrg.getGang(MJActMrg.NORMAL).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos,mSetPos.allCards(),cardType);
			break;	
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.NPMJ.value()).checkTingList(mSetPos);
			break;
		case QingYiSe:
			isOpType = MJActHuMrg.getHunYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case DDHu:
			if (!mSetPos.getRoom().RoomCfg(HZMJCfg.QiDui))
				return false;
			isOpType = MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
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
		}
		return true;
	}
	
	
}
