package com.ddm.server.business.global.mj.pt13mj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Gang;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;
public class PT13MJSetOp extends AbsMJSetOp {

	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).doAnGang(mSetPos,cardID);
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(MJ_Gang.MJ_PGang.value()).doBuGang(mSetPos);
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).doJieGang(mSetPos);
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).doPeng(mSetPos);
			break;	
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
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
			isOpType = MJActMrg.getGang(MJ_Gang.MJ_PGang.value()).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,mSetPos.allCards(),false, cardType);
			break;	
		case Ting:
			isOpType = MJActMrg.getTing(MJActMrg.NORMAL).checkTingList(mSetPos);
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
