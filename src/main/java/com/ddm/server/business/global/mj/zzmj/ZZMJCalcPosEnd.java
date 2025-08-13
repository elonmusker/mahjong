package com.ddm.server.business.global.mj.zzmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ZZMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.ZZMJCfg.ZZMJWf;
import com.ddm.server.business.global.mjbase.MJCardEnum.ZZMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ZZMJCalcPosEnd extends AbsCalcPosEnd {

	private int huaGangPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private int jinPoint = 0;
	private int lianZhuangPoint = 0;
	@SuppressWarnings("unused")
	private int diFenPoint = 0;
	private int zhuang;
	private int xian;
//	private int huPoint = 0;
	private boolean isLianZhuang = false;

	public void calcPosEnd(MJSetPos mSetPos) {
		ZZMJRoomSet qRoomSet = (ZZMJRoomSet) mSetPos.getMJSetRoom();
		this.zhuang = qRoomSet.getZhuang();
		this.xian = qRoomSet.getXian();
		this.isLianZhuang = mSetPos.getRoom().RoomCfg(ZZMJCfg.LianZhuang);
		if (isLianZhuang) {
			this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos
					.getPosId() ? qRoomSet.lianZhuang() : 0;
		}
		this.diFenPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos
				.getPosId() ? qRoomSet.getZhuang() : xian;
		calcJin(mSetPos);
		calcHuaGang(mSetPos);

		calcGang(mSetPos);
		calcHu(mSetPos);
		calcAllPoint(mSetPos);
	}

	private void calcHuaGang(MJSetPos mSetPos) {
		List<Integer> cxqd = Arrays.asList(5501, 5601, 5701, 5801);
		List<Integer> mlzj = Arrays.asList(5101, 5201, 5301, 5401);

		List<Integer> huaList = new ArrayList<Integer>(mSetPos.getHuaList());
		if (huaList.containsAll(cxqd)) {
			this.huaGangPoint += 2;
		} else if (huaList.containsAll(mlzj)) {
			this.huaGangPoint += 2;
		}
		int huaSize = huaList.size();
		huaSize -= 4;
		if (huaSize == 0) {
			this.huaGangPoint += 1;
		} else if (huaSize > 0) {
			this.huaGangPoint += huaSize + 1;
		}

	}

	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void calcGang(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.JieGang.value()) {
				this.gangPoint += 1;
			} else if (type == OpType.AnGang.value()) {
				this.anGangPoint += 2;
			} else if (type == OpType.Gang.value()) {
				this.gangPoint += 1;
			}
		}
	}

	/**
	 * 计算金
	 * 
	 * @param mSetPos
	 */
	private void calcJin(MJSetPos mSetPos) {
		this.jinPoint += mSetPos.isJinCard();
	}

	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case DanYou:
			calcHu(mSetPos, ZZMJPoint.DanYou.value(), 0);
			break;
		case ShuangYou:
			calcHu(mSetPos, ZZMJPoint.ShuangYou.value(), 0);
			break;
		case SanYou:
			calcHu(mSetPos, ZZMJPoint.SanYou.value(), 0);
			break;
		case TianHu:
			calcHu(mSetPos, ZZMJPoint.TianHu.value(), 0);
			break;
		case SanJinDao:
			calcHu(mSetPos, ZZMJPoint.SanJinDao.value(), 0);
			break;
		case PingHu:
			calcHu(mSetPos, ZZMJPoint.PingHu.value(), 0);
			break;
		case ZiMo:
			calcHu(mSetPos, ZZMJPoint.ZiMo.value(), 0);
			break;
		case QGH:
			calcHu(mSetPos, ZZMJPoint.QGH.value(), 0);
			break;
		case QiangJin:
			calcHu(mSetPos, ZZMJPoint.QiangJin.value(), 0);
			break;
		default:
			break;
		}
	}

	public static final int HuPoint = 1;
	public static final int HuMultiple = 2;

	private void calcHu(MJSetPos mSetPos, int hu, int huPoint) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, hu);
		mCalcEndMap.put(HuPoint, huPoint);
//		this.huPoint = hu;
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			if (ZZMJWf.Dan.ordinal() == mSetPos.getMJSetRoom().getRoom()
					.getWanfa()) {
				calcPoint(mSetPos, mCalcEndMap, false);
			} else if (ZZMJWf.Quan.ordinal() == mSetPos.getMJSetRoom()
					.getRoom().getWanfa()) {
				calcPoint(mSetPos, mCalcEndMap, true);
			}
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos, mCalcEndMap, false);
		} else {
			calcPoint(mSetPos, mCalcEndMap, true);
		}
	}
	
	
	public void calcAllPoint (MJSetPos mSetPos) {
		if (!(HuType.NotHu.equals(mSetPos.getHuType()) || HuType.DianPao.equals(mSetPos.getHuType()))){
			return;
		}
		
		int calcPoint = this.huaGangPoint + this.gangPoint + this.anGangPoint + this.jinPoint;
		AbsMJSetPos aSetPos = null;
		for (int i = 0 ; i < mSetPos.getRoom().getPlayerNum();i++) {
			int posD = (mSetPos.getPosId() + i) % mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (null == aSetPos)
				continue;
			if (HuType.NotHu.equals(aSetPos.getmSetPos().getHuType()) || HuType.DianPao.equals(aSetPos.getmSetPos().getHuType())){
				mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
			}	
		}
	}

	

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		if (isZhuang) {

			if (isLianZhuang) {
				calcPoint = (this.zhuang)
						* mCalcEndMap.get(HuMultiple)
						+ (this.lianZhuangPoint + this.huaGangPoint
								+ this.gangPoint + this.anGangPoint + this.jinPoint);
			} else {
				calcPoint = (this.zhuang)
						* mCalcEndMap.get(HuMultiple)
						+ (this.huaGangPoint + this.gangPoint
								+ this.anGangPoint + this.jinPoint);
			}

		} else {
			calcPoint = (this.xian)
					* mCalcEndMap.get(HuMultiple)
					+ (this.huaGangPoint + this.gangPoint + this.anGangPoint + this.jinPoint);
		}
		return calcPoint;
	}

	public int getHuaPoint() {
		return huaGangPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getJinPoint() {
		return jinPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getLianZhuangPoint() {
		return lianZhuangPoint;
	}
	
	
}
