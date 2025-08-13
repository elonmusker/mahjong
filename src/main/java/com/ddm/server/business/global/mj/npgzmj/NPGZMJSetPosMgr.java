package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpAType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPosMgr;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;

import java.util.ArrayList;
import java.util.List;

public class NPGZMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;

	public NPGZMJSetPosMgr(AbsMJSetRoom set) {
		this.set = set;
	}

	@Override
	public List<BaseMJSet_Pos> getAllPlayBackNotify() {
		List<BaseMJSet_Pos> setPosList = new ArrayList<BaseMJSet_Pos>();
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				setPosList.add(setPos.getPlayBackNotify());
			}
		}
		return setPosList;
	}

	public boolean checkDiHu() {
		
		
		
		NPGZMJSetPos setPos = (NPGZMJSetPos) this.set.getMJSetPos(set.getDPos());
		if (null == setPos)
			return false;
		if (setPos.getmSetPos().sizeOutCardIDs() == 1) {
			for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
				AbsMJSetPos qsetPos = this.set.getMJSetPos(i);
				if (null != qsetPos) {
					if (qsetPos.getmSetPos().getPosId() == set.getDPos())
						continue;
					if (qsetPos.getmSetPos().sizeOutCardIDs() == 1) {
						return false;
					}
				}
			}
			return true;
		}
		return false;
	}

	@Override
	public void clearChiList() {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				setPos.getmSetPos().cleanChiList();
			}
		}
	}

	@Override
	public void checkOpType(int curOpPos, int curCardID, OpType opType) {
		hMapOpType.clear();
		posListMap.clear();

		switch (opType) {
		case Out:
			checkOutOpType(curOpPos, curCardID);
			break;
		case Gang:
			checkOpTypeQGH(curOpPos, curCardID);
			break;
		case TianHu:
		case SanJinDao:
		case QiangJin:
			checkOpTypeTianHu(curOpPos);
			break;
		default:
			break;
		}
	}

	@Override
	public NextOpType exeCardAction(OpType opType) {
		NextOpType nOpType = null;
		switch (opType) {
		case Out:
			nOpType = opMapOutCard();
			break;
		case Gang:
			nOpType = opMapQGH();
			break;
		case TianHu:
		case SanJinDao:
		case QiangJin:
			nOpType = opMapTH();
			break;
		default:
			break;
		}
		if (null == nOpType)
			set.setDoOpType(OpType.Not);
		return nOpType;
	}

	@Override
	public AbsMJSetPos getSetPos(int opPos) {
		if (opPos < 0) {
			return null;
		}
		AbsMJSetPos setPos = this.set.getMJSetPos(opPos);
		return setPos;
	}

	public void checkOpTypeQGH(int curOpPos, int curCardID) {
		hMapOpType.clear();
		check_QiangGangHu(curOpPos, curCardID);
	}

	public NextOpType opMapQGH() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		if (!this.hMapOpType.containsKey(OpType.QiangGangHu))
			return null;
		List<Integer> hMapList = this.hMapOpType.get(OpType.QiangGangHu);
		if (null == hMapList)
			return null;
		if (hMapList.size() <= 0)
			return null;
		opTypeList.add(OpType.QiangGangHu);
		this.hMapOpType.clear();
		return new NextOpType(opTypeList, hMapList);
	}

	/**
	 * 检测可以抢杠胡的操作者
	 * 
	 * @param curOpPos
	 *            操作者位置
	 * @param curCardID
	 *            操作牌
	 * @param isLower
	 *            是否下一家
	 * @return
	 */
	public void check_QiangGangHu(int curOpPos, int curCardID) {

		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			OpType oType = setPos.checkPingHu(curCardID);
			if (!OpType.Not.equals(oType)) {
				if (OpType.QingYiSe.equals(oType)) {
					setPos.getmSetPos().setOpType(OpAType.QYS_QGH);
				} else {
					setPos.getmSetPos().setOpType(OpAType.QiangGangHu);
				}
				huList.add(nextPos);
			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.QiangGangHu, huList);
	}

	private void checkOutOpType(int curOpPos, int curCardID) {
		check_otherPingHu(curOpPos, curCardID);
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
	}

	private NextOpType opMapOutCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		// 找到平胡动作并移除
		int[] arr = removeOpType(OpType.PingHu, true);
		if (arr[1] > 0) {
			List<Integer> opPosList = this.hMapOpType.get(OpType.PingHu);
			if (!opPosList.contains(arr[0])) {
				opPosList.add(arr[0]);
			}
			// 可以操作平胡的人数 > 0，直接对第一个下发平胡
			this.hMapOpType.clear();
			return new NextOpType(opPosList, this.posListMap);
		}

		if (arr[0] >= 0) {
			// 如果操作平胡的
			opTypeList.add(getPosOpType(arr[0]));
			int[] jieGang = removeOpType(OpType.JieGang, false);
			if (arr[0] == jieGang[0]) {
				opTypeList.add(OpType.JieGang);
				removeOpType(OpType.JieGang, true);
			}

			int[] peng = removeOpType(OpType.Peng, false);
			if (arr[0] == peng[0]) {
				opTypeList.add(OpType.Peng);
				removeOpType(OpType.Peng, true);
			}
			return new NextOpType(opTypeList, arr[0]);
		}

		int[] jieGang = removeOpType(OpType.JieGang, false);
		if (jieGang[0] >= 0) {
			opTypeList.add(OpType.JieGang);
			opTypeList.add(OpType.Peng);
			removeOpType(OpType.JieGang, true);
			removeOpType(OpType.Peng, true);
			return new NextOpType(opTypeList, jieGang[0]);
		} else {
			int[] peng = removeOpType(OpType.Peng, false);
			if (peng[0] >= 0) {
				opTypeList.add(OpType.Peng);
				removeOpType(OpType.Peng, true);

				return new NextOpType(opTypeList, peng[0]);
			}
		}
		return null;

	}

	private void check_otherPingHu(int curOpPos, int curCardID) {
		checkDiHu();
		List<Integer> list = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			OpType oType = setPos.checkPingHu(curCardID);
			if (!OpType.Not.equals(oType)) {
				list.add(nextPos);
				this.posListMap.put(nextPos, oType);
			}
		}

		if (list.size() > 0) {
			this.hMapOpType.put(OpType.PingHu, list);
		}

	}

	private void check_otherPeng(int curOpPos, int curCardID) {
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(curCardID, OpType.Peng)) {
				int pengCard = curCardID / 100;
				if (!setPos.getmSetPos().isOpCardType(pengCard)) {
					List<Integer> list = new ArrayList<Integer>();
					list.add(nextPos);
					setPos.getmSetPos().setOpCardType(pengCard);
					hMapOpType.put(OpType.Peng, list);
				}
				setPos.getmSetPos().cleanOpCardType();
				return;
			}
		}

	}

	// 检测其他人是否可以接杠
	private void check_otherJieGang(int curOpPos, int curCardID) {
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(curCardID, OpType.JieGang)) {
				List<Integer> list = new ArrayList<Integer>();
				list.add(nextPos);
				hMapOpType.put(OpType.JieGang, list);
				return;
			}
		}
	}

	/**
	 * 检查天胡
	 * 
	 * @param curOpPos
	 */
	private void checkOpTypeTianHu(int curOpPos) {
		check_otherTianHu();
	}

	private NextOpType opMapTH() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		// 找到平胡动作并移除
		int[] arr = removeOpType(OpType.TianHu, true);
		if (arr[0] > -1) {
			// 可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(getPosOpType(arr[0]));
			return new NextOpType(opTypeList, arr[0]);
		}
		return null;
	}

	/**
	 * 检查天胡
	 */
	private void check_otherTianHu() {
		List<Integer> huList = new ArrayList<Integer>();
		AbsMJSetPos pos = this.set.getMJSetPos(this.set.getDPos());
		List<OpType> oTypes = pos.recieveOpTypes();
		if (oTypes.size() > 1) {
			oTypes.remove(OpType.Out);
			huList.add(this.set.getDPos());
			this.posListMap.put(this.set.getDPos(), OpType.TianHu);
			pos.getmSetPos().setmHuOpType(MJHuOpType.TianHu);
			hMapOpType.put(OpType.TianHu, huList);
		}	
	}
}
