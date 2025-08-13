package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QDMJCfg.QDMJWf;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

import java.util.ArrayList;
import java.util.List;

/**
 * 青岛
 * @author Huaxing
 *
 */
public class QDMJSetOp extends AbsMJSetOp {
	private boolean isGangHua = false;
	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
//		QDMJRoom<?> hRoom = (QDMJRoom<?>) mSetPos.getRoom();
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(MJActHuMrg.NORMAL).doAnGang(mSetPos,cardID);
			this.isGangHua = doOpType;
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(MJActHuMrg.NORMAL).doBuGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(MJActHuMrg.NORMAL).doJieGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJActHuMrg.NORMAL).doPeng(mSetPos);
			break;	
		case Chi:
			doOpType =	MJActMrg.getChi(MJActHuMrg.NORMAL).doChi(mSetPos, cardID);
			break;
		case QiangGangHu:
			
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());	
			
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu://胡
		case TianHu://天胡
		case QingYiSe:
		case DiHu://地胡
		case DaDuiPeng://大对碰
		case DDHu://对对胡
		case SSBK://十三不靠
		case PingHu://平胡
		case GSKH://杠上开花
		case SiJinDao:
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
		
		OpHuEnum oEnum = OpHuEnum.Jin;
		if (cardType > 0) {
			if (mSetPos.jinTypes().contains(cardType)) {
				oEnum = OpHuEnum.Not_Jin;
			}
		}
		ReturnHuEnum rHuEnum  = ReturnHuEnum.Not;
		QDMJRoom<?> hRoom = (QDMJRoom<?>) mSetPos.getRoom();
		switch (opType) {
		case AnGang:
			isOpType = MJActMrg.getAnGang(MJActHuMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			isOpType = MJActMrg.getGang(MJActHuMrg.NORMAL).checkGangCard(mSetPos);
			break;
		case JieGang:
			isOpType =	MJActMrg.getJieGang(MJActHuMrg.NORMAL).checkJieGangCard(mSetPos, cardID);
			break;
		case Peng:
			isOpType =	MJActMrg.getPeng(MJActHuMrg.NORMAL).checkPengCard(mSetPos, cardID);
			break;
		case Chi:
			if (!hRoom.isGameWF(QDMJWf.LaiZi)) {
				isOpType =	MJActMrg.getChi(MJ_Chi.Chi_QD.value()).checkChiCard(mSetPos, cardID);
			}
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.Ting_QDMJ.value()).checkTingList(mSetPos);
			break;
		case KouTing:
			isOpType = MJActMrg.getTing(MJ_Ting.KouTing_QDMJ.value()).checkTingList(mSetPos);
			break;
		case Hu:
			isOpType = MJActHuMrg.getZiMo(MJActMrg.NORMAL).checkZiMoHu(mSetPos, mSetPos.allCards(), true, cardType);
			break;
		case DDHu:
			isOpType = MJActHuMrg.getDDHu(MJActMrg.NORMAL).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case HHDDHu:
			rHuEnum =  MJActHuMrg.getDDHu(MJ_DDHu.DDHu_QD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			if (ReturnHuEnum.Normal.equals(rHuEnum)) {
				isOpType = true;
			}else {
				isOpType = false;
			}
			break;
		case QYS_HHDDHu:
			isOpType = MJActHuMrg.getHunYiSe(MJ_HYS.HYS_HDD_HBYX.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case QingYiSe:
			isOpType = MJActHuMrg.getQingYiSe(MJ_QingYiSe.QYS_DQ.value()).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case HunYiSe:
			isOpType = MJActHuMrg.getHunYiSe(MJ_HYS.HYS_QD.value()).checkHuCard(mSetPos,mSetPos.allCards(), cardType);
			break;
		case NiuPai:
			CommLogD.debug("QDMJSetOp checkOpType NP");
			isOpType =	MJActMrg.getNiu(MJActHuMrg.NORMAL).checkNiuCard(mSetPos);
			break;
		case BuQiuR:
			CommLogD.debug("QDMJSetOp checkOpType BQR");
			isOpType = op_CheckBQR(mSetPos);
			break;
		case DaDuiPeng:
			isOpType = MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.DDH_QD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case SiJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 4);
			break;
		case QingLong:
			//平胡
			isOpType = MJActHuMrg.getHu(MJ_Hu.QingLong_QD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;	
		case SanAnKe:
			//平胡
			isOpType = MJActHuMrg.getHu(MJ_Hu.SanAnKe_QD.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType);
			break;
		case DanDiao:
			if (mSetPos.sizePrivateCard() == 1 ) {
				isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos, mSetPos.allCards(), true, cardType);
			}else if(mSetPos.allCards().size() == mSetPos.isJinCard()){
				isOpType = true;
			}
			
			break;
		default:
			CommLogD.info("not check type =" + opType);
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
	
	private boolean isOpType(ReturnHuEnum rHuEnum) {
		if (null == rHuEnum)
			return false;
		if (ReturnHuEnum.Normal.equals(rHuEnum))
			return true;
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
	
	private boolean op_CheckBQR (MJSetPos mSetPos){
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		
		if (publicCardList.size() <=0 ) {
			return true;
		}
		
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type != OpType.AnGang.value()) {
				return false;
			} 
		}
		return true;
	} 
}
