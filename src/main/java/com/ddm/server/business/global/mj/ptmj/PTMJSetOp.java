package com.ddm.server.business.global.mj.ptmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.PTMJCfg;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Gang;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_QiangJin;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_YouJin;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

import java.util.ArrayList;
import java.util.List;

public class PTMJSetOp extends AbsMJSetOp {
	private List<MJCard> qiangJinList = new ArrayList<MJCard>();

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
		case QiangJin:
			if (mSetPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
				doOpType = MJActHuMrg.getQiangJinHu(MJActHuMrg.NORMAL).doQiangJin(mSetPos, this.qiangJinList);
			} else {
				doOpType = MJActHuMrg.getQiangJinHu(MJ_QiangJin.NORMAL.value()).doQiangJin(mSetPos, this.qiangJinList);
			}
			break;

	
		case PingHu:
			doOpType = doPingHu(mSetPos);
			break;
		case Hu:
		case TianHu:
		case DanYou:
		case SanJinYou:
		case SanJinDao:
			doOpType = true;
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
			if (mSetPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
				isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkBaiBanZiMoHu(mSetPos, mSetPos.allCards(), cardType);
			} else {
				isOpType = MJActHuMrg.getZiMo(MJActHuMrg.NORMAL).checkZiMoHu(mSetPos,mSetPos.allCards(),true, cardType);
			}
			break;	
		case DanYou:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.PTMJ.value()).checkYouJin(mSetPos, 1);
			break;
		case SanJinYou:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.PTMJ.value()).checkYouJin(mSetPos, 3);
			break;
		case SanJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 3);
			break;
		case Ting:
			if (mSetPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
				isOpType = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingList(mSetPos);
			} else {
				isOpType = MJActMrg.getTing(MJActMrg.NORMAL).checkTingList(mSetPos);
			}
			break;
		case TingYouJin:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.PTMJ.value()).tingYouJin(mSetPos);
			break;
		case QiangJin:
			isOpType = this.checkQiangJin(mSetPos);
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
		List<MJCard> qiangJin = null;
		
		if (mSetPos.getRoom().RoomCfg(PTMJCfg.BaiBanTiJin)) {
			qiangJin = MJActHuMrg.getQiangJinHu(MJActHuMrg.NORMAL).qiangJinHuCard(mSetPos, 17);
		} else {
			qiangJin = MJActHuMrg.getQiangJinHu(MJ_QiangJin.NORMAL.value()).qiangJinHuCard(mSetPos, 17);
		}
		if (null == qiangJin)
			return false;
		this.qiangJinList = qiangJin;
		return true;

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
