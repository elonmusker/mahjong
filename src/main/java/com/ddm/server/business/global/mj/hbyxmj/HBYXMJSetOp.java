package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.mj.MJCEnum.*;
import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg.HBYXMJWf;
import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

/**
 * 湖北阳新
 * @author Huaxing
 *
 */
public class HBYXMJSetOp extends AbsMJSetOp {
	private boolean isGangHua = false;
	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(getKCBP(mSetPos,opType)).doAnGang(mSetPos,cardID);
			this.isGangHua = doOpType;
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(getKCBP(mSetPos,opType)).doBuGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(getKCBP(mSetPos,opType)).doJieGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(getKCBP(mSetPos,opType)).doPeng(mSetPos);
			break;	
		case Chi:
			doOpType =	MJActMrg.getChi(getKCBP(mSetPos,opType)).doChi(mSetPos, cardID);
			break;
		case QiangGangHu:
			if (isQGH_HongFa(hRoom,mSetPos)) {
				mSetPos.setHandCard(new MJCard(mSetPos.getMJSetRoom().getLastOpCard()));
				doOpType = true;
			} else {
				doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());	
			}

			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu:
		case DDHu:
		case QingYiSe:
		case MenZi:
			doOpType = doPingHu(mSetPos);
			break;
		case ChiLiang:
			doOpType =	MJActMrg.getChi(MJ_Chi.Chi_Liang.value()).doChi(mSetPos, cardID);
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
		
		OpHuEnum oEnum = OpHuEnum.Jin;
		if (cardType > 0) {
			if (mSetPos.jinTypes().contains(cardType)) {
				oEnum = OpHuEnum.Not_Jin;
			}
		}
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		switch (opType) {
		case AnGang:
			isOpType = MJActMrg.getAnGang(getKCBP(mSetPos,opType)).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			isOpType = MJActMrg.getGang(getKCBP(mSetPos,opType)).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(getKCBP(mSetPos,opType)).checkJieGangCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(getKCBP(mSetPos,opType)).checkPengCard(mSetPos, cardID);
			break;
		case Chi:
			isOpType =	MJActMrg.getChi(getKCBP(mSetPos,opType)).checkChiCard(mSetPos, cardID);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.HBYXMJ.value()).checkTingList(mSetPos);
			break;
		case Hu:
			isOpType = isOpType(MJActHuMrg.getHu(MJ_Hu.PiHu_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType, oEnum));
			break;
		case DDHu:
			isOpType = isOpType(MJActHuMrg.getDDHu(MJ_DDHu.DDHu_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,oEnum));
			break;
		case HHDDHu:
			if (hRoom.isWf(HBYXMJWf.YX, HBYXMJCfg.HHDD)) {
				isOpType = isOpType(MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,oEnum));
			} else {
				if(!hRoom.isGameWF(HBYXMJWf.YX)) {
					isOpType = isOpType(MJActHuMrg.getDDHu(MJ_DDHu.HHDDHu_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,oEnum));
				}
			}
			break;
		case QYS_HHDDHu:
			if (hRoom.isWf(HBYXMJWf.YX, HBYXMJCfg.QJQD)) {
				isOpType = isOpType(MJActHuMrg.getHunYiSe(MJ_HYS.HYS_HDD_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,oEnum));
			} else {
				if(!hRoom.isGameWF(HBYXMJWf.YX)) {
					isOpType = isOpType(MJActHuMrg.getHunYiSe(MJ_HYS.HYS_HDD_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,oEnum));
				}
			}
			break;
		case MenZi:
			if (mSetPos.sizePublicCardList() <= 0) {
				isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, mSetPos.allCards(), true, cardType);
			}
			break;
			
		case ChiLiang:
			isOpType =	MJActMrg.getChi(MJ_Chi.Chi_Liang.value()).checkChiCard(mSetPos, cardID);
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
	
	@SuppressWarnings("incomplete-switch")
	private int getKCBP (MJSetPos mSetPos,OpType opType) {
		int chi = 0;
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		if (hRoom.isWf(HBYXMJWf.YX, HBYXMJCfg.KCBP)) {
			switch (opType) {
			case Chi:
				chi = MJ_Chi.Chi_Jin.value();break;
			case Peng:
				chi = MJ_Peng.Peng_Jin.value();break;
			case Gang:
				chi = MJ_Gang.Gang_Jin.value();break;
			case JieGang:
				chi = MJ_JieGang.JieGang_Jin.value();break;
			case AnGang:
				chi = MJ_AnGang.AnGang_Jin.value();break;
			}
		} else {
			switch (opType) {
			case Chi:
				chi = MJ_Chi.Not_BaiBan.value();
				break;
			case Peng:
			case Gang:
			case JieGang:
				chi = MJActHuMrg.NORMAL;
				break;
			case AnGang:
				chi = MJ_AnGang.AnGang_Jin.value();
				break;
			}
		}
		return chi;
	}
	
	private boolean isOpType(ReturnHuEnum rHuEnum) {
		if (null == rHuEnum)
			return false;
		if (ReturnHuEnum.Normal.equals(rHuEnum))
			return true;
		return false;
		
	}

	
	private boolean isQGH_HongFa (HBYXMJRoom<?> hRoom,MJSetPos mSetPos) {
		int lastOpCard = mSetPos.getMJSetRoom().getLastOpCard();
		if (hRoom.isGameWF(HBYXMJWf.Hong)) {
			if (mSetPos.jinTypes().contains(lastOpCard) || AbsMJSetCard.ZHONG == lastOpCard) {
				return true;
			}
		} else if (hRoom.isGameWF(HBYXMJWf.Fa)) {
			if (mSetPos.jinTypes().contains(lastOpCard) || AbsMJSetCard.ZHONG == lastOpCard || AbsMJSetCard.FA == lastOpCard) {
				return true;
			}

		}
		return false;
		
	}
	
	
	public boolean isGangHua() {
		return isGangHua;
	}


	public void setGangHua(boolean isGangHua) {
		this.isGangHua = isGangHua;
	}
	
	public void cleanGangHua () {
		this.isGangHua = false;
	}
	
}
