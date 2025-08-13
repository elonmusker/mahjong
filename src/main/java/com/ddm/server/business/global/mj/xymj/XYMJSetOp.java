package com.ddm.server.business.global.mj.xymj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.XYMJCfg;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Gang;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_YouJin;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

import java.util.ArrayList;
import java.util.List;

public class XYMJSetOp extends AbsMJSetOp {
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
			doOpType = MJActHuMrg.getQiangJinHu(MJActHuMrg.NORMAL).doQiangJin(mSetPos, this.qiangJinList);
			break;
		case PingHu:
			doOpType = doPingHu(mSetPos);
			break;
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu:
		case DanYou:
		case SiJinDao:
		case SanYou:
		case ShuangYou:
		case SanJinYou:
		case TianHu:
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
			if (mSetPos.isJinCard() == 4)
				break;
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			if (mSetPos.isJinCard() == 4)
				break;
			isOpType = MJActMrg.getGang(MJ_Gang.MJ_PGang.value()).checkGangCard(mSetPos);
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
		case DanYou:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.XYMJ.value()).checkYouJin(mSetPos, 1);
			break;
		case ShuangYou:
			if (mSetPos.getRoom().RoomCfg(XYMJCfg.ShuangYou)) {
				isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).checkYouJin(mSetPos, 2);
			}
			break;
		case SanYou:
			if (mSetPos.getRoom().RoomCfg(XYMJCfg.ShuangYou)) {
				isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).checkYouJin(mSetPos, 3);
			}
			break;
		case SanJinYou:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.XYMJ.value()).checkYouJin(mSetPos, 3);
			break;
		case SanJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 3);
			break;
		case SiJinDao:
			isOpType = MJActHuMrg.getJinHu(MJActHuMrg.NORMAL).checkJinDao(mSetPos, 4);
			break;
		case Ting:
			isOpType = MJActMrg.getTing(MJ_Ting.BaiBan.value()).checkTingList(mSetPos);
			break;
		case TingYouJin:
			isOpType = MJActHuMrg.getYouJin(MJ_YouJin.XYMJ.value()).tingYouJin(mSetPos);
			if (!isOpType && mSetPos.getRoom().RoomCfg(XYMJCfg.ShuangYou)){
				isOpType = MJActHuMrg.getYouJin(MJActHuMrg.NORMAL).tingYouJin(mSetPos);
			}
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
		List<MJCard> qiangJin = MJActHuMrg.getQiangJinHu(MJActHuMrg.NORMAL).qiangJinHuCard(mSetPos, 17);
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
