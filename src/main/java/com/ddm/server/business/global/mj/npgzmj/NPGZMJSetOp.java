package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DDHu;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_DaDuiPeng;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_QingYiSe;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

public class NPGZMJSetOp extends AbsMJSetOp {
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
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu:
		case DDHu:
		case QingYiSe:
		case DiHu:
		case TianHu:
		case DaDuiPeng:
		case DaSanYuan:
		case PingHu:
		case DanDiao:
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
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.NPGZMJ.value()).checkTingList(mSetPos);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, mSetPos.allCards(), false, cardType);
			break;
		case DanDiao:
			if (mSetPos.sizePrivateCard() == 1) {
				isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, mSetPos.allCards(), false, cardType);
			}
			break;
		case DaDuiPeng:
			isOpType = MJActHuMrg.getDaPengDui(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case DDHu:
			isOpType = MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case QingYiSe:
			isOpType = MJActHuMrg.getQingYiSe(MJActHuMrg.NORMAL).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case Check_QYS:
			isOpType = MJActHuMrg.getQingYiSe(MJ_QingYiSe.CHECK_QYS.value()).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case HHDDHu:
			isOpType = MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case DaSanYuan:
			isOpType = MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.DaSanYuan.value()).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case QYS_DDHu:
			isOpType = MJActHuMrg.getQingYiSe(MJ_QingYiSe.QYS_DD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case QYS_HHDDHu:
			isOpType = MJActHuMrg.getQingYiSe(MJ_QingYiSe.QYS_HDD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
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
//			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}
	
	
}
