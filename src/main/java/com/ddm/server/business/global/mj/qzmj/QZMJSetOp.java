package com.ddm.server.business.global.mj.qzmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.QZMJCfg;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

public class QZMJSetOp extends AbsMJSetOp {
	private boolean isGuangYou = false;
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
		case TianHu:
			doOpType = doPingHu(mSetPos);
			break;
		case PingHu:
			doOpType = doPingHu(mSetPos);
			break;
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case GuangYou:
			doOpType = doGuangYou(mSetPos);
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
		case DanYou:
			if (mSetPos.getMJSetRoom().getRoom().RoomCfg(QZMJCfg.GuangYou) && !isGuangYou) {
				isOpType = false;
			} else {
				isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).checkYouJin(mSetPos, 1);
			}
			break;
		case ShuangYou:
			isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).checkYouJin(mSetPos, 2);
			break;
		case SanYou:
			isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).checkYouJin(mSetPos, 3);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingList(mSetPos);
			break;
		case TingYouJin:
			isOpType = MJActHuMrg.getYouJin(MJActMrg.NORMAL).tingYouJin(mSetPos);
		default:
			break;
		}
		return isOpType;
	}
	

	
	public boolean isGuangYou() {
		return isGuangYou;
	}


	public boolean doPingHu(MJSetPos mSetPos) {	
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();
			mSetPos.setHandCard(new MJCard(lastOutCard));
			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}
	
	public boolean doGuangYou(MJSetPos mSetPos) {
		this.isGuangYou = mSetPos.sizeHuCardTypes() >=34 ? true : false;
		mSetPos.setRevealCard(this.isGuangYou);
		QZMJRoomSet qRoomSet= (QZMJRoomSet) mSetPos.getMJSetRoom();
		qRoomSet.setGuangYouPos(mSetPos.getPosId());
		return this.isGuangYou;
	}
	
	
}
