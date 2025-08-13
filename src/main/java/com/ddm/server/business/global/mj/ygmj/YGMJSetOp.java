package com.ddm.server.business.global.mj.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpHuEnum;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.*;
import com.ddm.server.business.global.mjbase.MJActHuMrg;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetOp;

/**
 * 余干麻将
 * @author Administrator
 *
 */
public class YGMJSetOp extends AbsMJSetOp {	
	//是否杠上开花
	private boolean isGangHua = false;

	public boolean doOpType (MJSetPos mSetPos,int cardID,OpType opType) {
		boolean doOpType = false;
		switch (opType) {
		case AnGang:
			doOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).doAnGang(mSetPos,cardID);		
			this.isGangHua = doOpType;
			break;
		case Gang:
			doOpType =	MJActMrg.getGang(MJ_Gang.Gang_Jin.value()).doBuGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case JieGang:
			doOpType =	MJActMrg.getJieGang(MJ_JieGang.JieGang_Jin.value()).doJieGang(mSetPos);
			this.isGangHua = doOpType;
			break;
		case Chi:
			doOpType =	MJActMrg.getChi(MJ_Chi.Chi_YG.value()).doChi(mSetPos, cardID);
			break;
		case Peng:
			doOpType =	MJActMrg.getPeng(MJ_Peng.Peng_Jin.value()).doPeng(mSetPos);
			break;		
		case QiangGangHu:
			doOpType = MJActHuMrg.getQiangGangHu(MJActHuMrg.NORMAL).qiangGangHu(mSetPos.getMJSetPos());
			if (doOpType)
				mSetPos.setmHuOpType(MJHuOpType.QGHu);
			break;
		case Hu://胡
		case TianHu://天胡
		case DiHu://地胡
		case DaDuiPeng://大对碰
		case DDHu://对对胡
		case SSBK://十三不靠
		case PingHu://平胡
		case GSKH://杠上开花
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
			//暗杠
			isOpType = MJActMrg.getAnGang(MJActMrg.NORMAL).checkAnGangCard(mSetPos,mSetPos.getMJSetCard().getHuaType());
			break;
		case Gang:
			//杠
			isOpType = MJActMrg.getGang(MJ_Gang.Gang_Jin.value()).checkGangCard(mSetPos);
			break;
		case JieGang:
			//接杠
			isOpType =	MJActMrg.getJieGang(MJ_JieGang.JieGang_Jin.value()).checkJieGangCard(mSetPos, cardID);
			break;
		case Chi:
			//吃
			isOpType =	MJActMrg.getChi(MJ_Chi.Chi_YG.value()).checkChiCard(mSetPos, cardID);
			break;
		case Peng:
			//碰
			isOpType =	MJActMrg.getPeng(MJ_Peng.Peng_Jin.value()).checkPengCard(mSetPos, cardID);
			break;
		case Ting:
			//听
			isOpType = MJActMrg.getTing(MJ_Ting.YGMJ.value()).checkTingList(mSetPos);
			break;
		case Hu:
			//平胡
			rHuEnum = MJActHuMrg.getHu(MJ_Hu.PiHu_YG.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;	
		case DaDuiPeng:
			//碰碰胡
			rHuEnum = MJActHuMrg.getDaPengDui(MJ_DaDuiPeng.PPHu_YG.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType, OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case DDHu:
			//对对胡
			rHuEnum = MJActHuMrg.getDDHu(MJ_DDHu.DDHu_YG.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		case SSBK:
			//十三不靠
			rHuEnum = MJActHuMrg.getSsbk(MJ_SSBK.SSBK_YG.value()).checkHuCard(mSetPos, mSetPos.allCards(), cardType,OpHuEnum.Not);
			isOpType = ReturnHuEnum(mSetPos,rHuEnum);
			break;
		default:
			break;
		}
		return isOpType;
	}
	
	/**
	 * 记录胡的类型
	 * @return
	 */
	private boolean ReturnHuEnum (MJSetPos mSetPos,ReturnHuEnum rHuEnum) {
		YGMJSetPos ygmjSetPos = (YGMJSetPos) mSetPos.getMJSetPos();
		ygmjSetPos.setReturnHuEnum(rHuEnum);
		if(ReturnHuEnum.Not.equals(rHuEnum)) {
			//没胡，false
			return false;
		}
		//胡，true
		return true;
	}
	

	/**
	 * 如果是平胡获取胡的牌
	 * @return
	 */
	public boolean doPingHu(MJSetPos mSetPos) {	
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int lastOutCard = mSetPos.getMJSetRoom().getLastOutCard();
			mSetPos.setHandCard(new MJCard(lastOutCard));
			mSetPos.getMJSetRoom().clearLastOutCard();
		}
		return true;
	}

	/**
	 * 是否杠上开花
	 * @return
	 */
	public boolean isGangHua() {
		return isGangHua;
	}

	/**
	 * 设置杠上开花
	 * @param isGangHua
	 */
	public void setGangHua(boolean isGangHua) {
		this.isGangHua = isGangHua;
	}
	
	/**
	 * 清除动作
	 */
	public void cleanGangHua () {
		this.isGangHua = false;
	}
	
	
}
