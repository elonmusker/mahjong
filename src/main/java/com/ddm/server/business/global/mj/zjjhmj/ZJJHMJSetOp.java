package com.ddm.server.business.global.mj.zjjhmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.ZJJHMJCfg.ZJJHMJWf;
import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

public class ZJJHMJSetOp extends AbsMJSetOp {
	private boolean isGangHua = false;
	private int countCPG = 0;
	
	
	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).doAnGang(mSetPos,cardID);		
			this.isGangHua = doOpType;
			if (doOpType)
				countCPG++;
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(MJActMrg.NORMAL).doBuGang(mSetPos);
			this.isGangHua = doOpType;
			if (doOpType)
				countCPG++;
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).doJieGang(mSetPos);
			this.isGangHua = doOpType;
			if (doOpType)
				countCPG++;
			break;
		case Chi:
			doOpType =	MJActMrg.getChi(MJActMrg.NORMAL).doChi(mSetPos, cardID);
			if (doOpType)
				countCPG++;
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).doPeng(mSetPos);
			if (doOpType)
				countCPG++;
			break;		
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu:
		case TianHu:
		case DiHu:
		case DaDuiPeng:
		case DDHu:
		case LuanFeng:
		case QingYiSe:
		case CS_Tou:
		case SC_Ke:
		case DanYou:
		case SSBK:
		case SSBK_Qing:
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
		ReturnHuEnum rHuEnum  = ReturnHuEnum.Not;
		switch (opType) {
		case AnGang:
			if (!SanChi(mSetPos))
				return false;
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			if (!SanChi(mSetPos))
				return false;
			isOpType = MJActMrg.getGang(MJActMrg.NORMAL).checkGangCard(mSetPos);
			break;
		case JieGang:
			if (!SanChi(mSetPos))
				return false;
			isOpType =	MJActMrg.getJieGang(MJActMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Chi:
			if (!SanChi(mSetPos))
				return false;
			isOpType =	MJActMrg.getChi(MJActMrg.NORMAL).checkChiCard(mSetPos, cardID);
			break;
		case Peng:
			if (!SanChi(mSetPos))
				return false;
			isOpType =	MJActMrg.getPeng(MJActMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.ZJJHMJ.value()).checkTingList(mSetPos);
			break;
		case Hu:
			rHuEnum = MJActHuMrg.getCaiGui(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;	
		case DaDuiPeng:
			//碰碰胡
			rHuEnum = MJActHuMrg.getDaPengDui(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case DDHu:
			//七对子
			rHuEnum = MJActHuMrg.getDDHu(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case HHDDHu:
			//炸弹
			rHuEnum = MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case SSBK:
			rHuEnum = MJActHuMrg.getSsbk(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case SSBK_Qing:
			rHuEnum = MJActHuMrg.getSsbk(MJ_SSBK.SSBK_Qing.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case LuanFeng:
			//乱风
			rHuEnum = MJActHuMrg.getLuanFeng(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case QingYiSe:
			//清一色
			isOpType = MJActHuMrg.getHunYiSe(MJ_HYS.CHECK_HYS.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);	
			break;
		case DanYou:
			//敲响
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.ZJJHMJ.value()).checkYouJin(mSetPos, 1);
			break;
		case CS_Tou:
			rHuEnum = MJActHuMrg.getCST(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case SC_Ke:
			rHuEnum =MJActHuMrg.getSCYK(MJActHuMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;		
		default:
			break;
		}
		return isOpType;
	}
	
	private boolean ReturnHuEnum (MJSetPos mSetPos,ReturnHuEnum rHuEnum) {
		if(ReturnHuEnum.Not.equals(rHuEnum))
			return false;
		if (ReturnHuEnum.Not_Jin.equals(rHuEnum)) {
			mSetPos.setOpType(ReturnHuEnum.Not_Jin);
			return true;
		} else if (ReturnHuEnum.Cai_Gui1.equals(rHuEnum)) {
			mSetPos.setOpType(ReturnHuEnum.Cai_Gui1);
			return true;
		} else if (ReturnHuEnum.Cai_Gui2.equals(rHuEnum)) {
			mSetPos.setOpType(ReturnHuEnum.Cai_Gui2);
			return true;
		} else if (ReturnHuEnum.Cai_Gui3.equals(rHuEnum)) {
			mSetPos.setOpType(ReturnHuEnum.Cai_Gui3);
			return true;
		} else if (ReturnHuEnum.Normal.equals(rHuEnum)) {
			mSetPos.setOpType(ReturnHuEnum.Normal);
			return true;
		}
		return false;
	}
	

	public boolean doPingHu(MJSetPos mSetPos) {	
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();
			mSetPos.setHandCard(new MJCard(lastOutCard));
			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}

	private boolean SanChi (MJSetPos mSetPos) {
		if (mSetPos.getRoom().getWanfa() == ZJJHMJWf.BuKaiFang.ordinal()) {
			if (countCPG >= 3) {
				return false;
			}
		} 
		return true;
	}
	

	public boolean isGangHua() {
		return isGangHua;
	}


	public void cleanGangHua() {
		this.isGangHua = false;
	}

	
	
	
}
