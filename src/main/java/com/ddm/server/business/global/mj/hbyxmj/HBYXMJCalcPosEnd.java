package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg.HBYXMJWf;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJCalcEnum.HBYX_CalcEnum;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * 湖北阳新麻将结算
 * 
 * @author Huaxing
 *
 */
public class HBYXMJCalcPosEnd extends AbsCalcPosEnd {

	private int huPoint = 0;	//胡分
	private int diFenPoint = 0;	//底分
	private int jinPoint = 0;	//癞子
	private int zhongPoint = 0;	//红中
	private int faPoint = 0;	//发财
	private int gangPoint = 0;	//杠翻
	private int skfPoint = 0;	//三吃翻
	private int chiJinPoint = 0;//吃金翻
	private int huFanPoint = 0;//胡翻
	public HBYXMJCalcPosEnd(MJSetPos mSetPos) {
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		HBYXMJRoomSet hSet = (HBYXMJRoomSet) mSetPos.getMJSetRoom();
		this.diFenPoint = hRoom.diFenPoint() + hSet.getGold();
	}
	
	public void calcPosEnd(MJSetPos mSetPos) {
		
		publicCardCount(mSetPos);
		outCardJinCount(mSetPos);
		chiJin(mSetPos);
		countHuPoint(mSetPos);
	
	}

	public int calcFengDing(MJSetPos mSetPos,MJSetPos aSetPos) {
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		int dPoint= (mSetPos.getDeductPoint() + aSetPos.getDeductPoint());
		if (hRoom.isGameWF(HBYXMJWf.YX)) {
			if (dPoint > hRoom.fengDingPoint()) {
				return hRoom.fengDingPoint();
			} else {
				return dPoint;
			}
		}
		return dPoint;

	}

	public void calcPosPoint(MJSetPos mSetPos) {
		calcHu(mSetPos);
	}

	/**
	 * 统计碰杠吃几次
	 * 
	 * @param mSetPos
	 */
	private void publicCardCount(MJSetPos mSetPos) {
		int pCount = 0;
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		if (hRoom.isWf(HBYXMJWf.YX, HBYXMJCfg.SKFF)) {
			pCount = 4;
		} else if (hRoom.isWf(HBYXMJWf.Fa, HBYXMJCfg.SKFF)) {
			pCount = 3;
		} else if (hRoom.isWf(HBYXMJWf.Hong, HBYXMJCfg.SKFF)) {
			pCount = 3;
		}
		if (pCount == 0)
			return;
		if (mSetPos.sizePublicCardList() >= pCount) {
			this.skfPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
		}
	}

	/**
	 * 统计打出的牌 阳新晃 ：癞子 红中晃 ：癞子、红中 发财晃 ：癞子、红中、发财
	 * 
	 * @param mSetPos
	 */
	private void outCardJinCount(MJSetPos mSetPos) {
		HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
		HBYXMJSetPos hSetPos = (HBYXMJSetPos) mSetPos.getMJSetPos();
		this.jinPoint += mSetPos.getOutCardJinCount();
		int calcPoint = 0;
		if (hRoom.isGameWF(HBYXMJWf.YX)) {
			calcPoint = this.jinPoint;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + calcPoint);
		} else if (hRoom.isGameWF(HBYXMJWf.Hong)) {
			this.zhongPoint += hSetPos.getZhongPoint();
			calcPoint = this.jinPoint + this.zhongPoint;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + calcPoint);
		} else if (hRoom.isGameWF(HBYXMJWf.Fa)) {
			this.zhongPoint += hSetPos.getZhongPoint();
			this.faPoint += hSetPos.getFaPoint();
			calcPoint = this.jinPoint + this.zhongPoint + this.faPoint;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + calcPoint);

		}
	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void chiJin(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int cardType = publicCards.get(2) / 100;
			if (type == OpType.JieGang.value()) {
				calcGang(mSetPos, cardType);
			} else if (type == OpType.AnGang.value()) {
				calcGang(mSetPos, cardType);
			} else if (type == OpType.Gang.value()) {
				calcGang(mSetPos, cardType);
			} else if (type == OpType.Chi.value()) {
				if (cardType >= 45) {
					List<Integer> zfb = new ArrayList<Integer>(Arrays.asList(45,46,47));
					if (zfb.contains(mSetPos.jinTypes().get(0))) {
						this.chiJinPoint +=1;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
					}
				} else {
					// 检查是否吃金
					calcChi(mSetPos, publicCards);
				}
			}
		}
	}

	private void calcGang(MJSetPos mSetPos, int cardType) {
		// 是否杠金
		if (mSetPos.jinTypes().contains(cardType)) {
			this.chiJinPoint +=5;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 5);

		} else {
			this.gangPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
		}
	}

	private void calcChi(MJSetPos mSetPos, List<Integer> publicCards) {
		int cardType = 0;
		for (Integer intCard : publicCards) {
			cardType = intCard / 100;
			if (cardType <= 0)
				continue;
			if (mSetPos.jinTypes().contains(cardType)) {
				this.chiJinPoint +=1;
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
				break;
			}
		}

	}

	private void countHuPoint(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case PiHu:
		case MenZi:
		case DDHu:
		case QGH:
			countHu(mSetPos);
			break;
		default:
			break;
		}
	}

	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case PiHu:
			calcHu(mSetPos, 3, 2, 1);
			break;
		case MenZi:
			calcHu(mSetPos, 6, 0, 0);
			break;
		case DDHu:
			calcHu(mSetPos, 12, 10, 6);
			break;
		case QGH:
			calcHu(mSetPos, QGHu(mSetPos), 0, 0);
			break;
		default:
			break;
		}
	}

	private int QGHu(MJSetPos mSetPos) {
		HBYXMJSetPos hSetPos = (HBYXMJSetPos) mSetPos.getMJSetPos();
		if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.DDHu)) {
			return HBYX_CalcEnum.DDHu.value();
		} else if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.Hu)) {
			return HBYX_CalcEnum.Hu.value();
		} 
		return 0;
	}
	
	private void countHu(MJSetPos mSetPos) {
		if (mSetPos.isJinCard() <= 0) {
			this.huFanPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);
		}
		HBYXMJSetPos hSetPos = (HBYXMJSetPos) mSetPos.getMJSetPos();
		if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.QYS)) {
			this.huFanPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);

		}

		if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.HHDDHu)) {
			this.huFanPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);

		}

		if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.HGang)) {
			this.huFanPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);

		}

		if (hSetPos.gethCalcEnums().contains(HBYX_CalcEnum.HDLY)) {
			this.huFanPoint +=1;
			mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);

		}
	}

	private void calcHu(MJSetPos mSetPos, int hu, int dianPao, int jiePao) {
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			this.huPoint = dianPao;
			HBYXMJRoom<?> hRoom = (HBYXMJRoom<?>) mSetPos.getRoom();
			if (hRoom.RoomCfg(HBYXMJCfg.JDPS)) {
				lastOpPosHu(mSetPos,dianPao);
			} else {
				pingHu(mSetPos, dianPao, jiePao);
			}
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			this.huPoint = hu;
			fangGangAll(mSetPos, hu);
		} else {
			this.huPoint = hu;
			calcPoint(mSetPos, hu);
		}

	}

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		return 0;
	}

	/**
	 * 自摸胡算法
	 * 
	 * @param mSetPos
	 * @param dianPao
	 * @param jiePao
	 */
	public void calcPoint(MJSetPos mSetPos, int huPoint) {
		AbsMJSetPos aSetPos = null;
		for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
			int posD = (mSetPos.getPosId() + index)% mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			int count = (int) Math.pow(2, calcFengDing(mSetPos,aSetPos.getmSetPos()));
			int calcPoint = (huPoint * this.diFenPoint) * count;			
			mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
			aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);

		}
	}

	/**
	 * 普通平胡算法
	 * 
	 * @param mSetPos
	 * @param dianPao
	 * @param jiePao
	 */
	public void pingHu(MJSetPos mSetPos, int dianPao, int jiePao) {
		AbsMJSetPos aSetPos = null;
		for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
			int posD = (mSetPos.getPosId() + index)
					% mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (mSetPos.getMJSetRoom().getLastOpPos() == aSetPos.getmSetPos()
					.getPosId()) {

				int count = (int) Math.pow(2, calcFengDing(mSetPos,aSetPos.getmSetPos()));
				int calcPoint = (dianPao * this.diFenPoint) * count;
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);
			} else {
				int count = (int) Math.pow(2, calcFengDing(mSetPos,aSetPos.getmSetPos()));
				int calcPoint = (jiePao * this.diFenPoint) * count;
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(
						aSetPos.getmSetPos().getEndPoint() - calcPoint);

			}
		}
	}

	/**
	 * 被接刀玩家输三家合起来的分数。
	 * 
	 * @param mSetPos
	 * @param dianPao
	 * @param jiePao
	 */
	public void fangGangAll(MJSetPos mSetPos, int huPoint) {
		AbsMJSetPos aSetPos = null;
		int fangPos = mSetPos.getMJSetRoom().getLastOpPos();
		MJSetPos fangGangPos = mSetPos.getMJSetRoom().getMJSetPos(fangPos)
				.getmSetPos();

		for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
			int posD = (mSetPos.getPosId() + index)% mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			int count = (int) Math.pow(2, calcFengDing(mSetPos,aSetPos.getmSetPos()));
			int calcPoint = (huPoint * this.diFenPoint) * count;
			mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
			fangGangPos.setEndPoint(fangGangPos.getEndPoint() - calcPoint);

		}
	}

	public void lastOpPosHu(MJSetPos mSetPos,int dianPao) {
		AbsMJSetPos aSetPos = null;		
		aSetPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
		
		int count = (int) Math.pow(2, calcFengDing(mSetPos,aSetPos.getmSetPos()));
		int calcPoint = (dianPao * this.diFenPoint) * count;
		mSetPos.setEndPoint(mSetPos.getEndPoint() + (calcPoint));
		aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - (calcPoint));

	}

	public int getHuPoint() {
		return huPoint;
	}

	public int getDiFenPoint() {
		return diFenPoint;
	}

	public int getJinPoint() {
		return jinPoint;
	}

	public int getZhongPoint() {
		return zhongPoint;
	}

	public int getFaPoint() {
		return faPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getSkfPoint() {
		return skfPoint;
	}

	public int getChiJinPoint() {
		return chiJinPoint;
	}

	public int getHuFanPoint() {
		return huFanPoint;
	}	
}
