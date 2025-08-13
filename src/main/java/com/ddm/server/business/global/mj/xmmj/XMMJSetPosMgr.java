package com.ddm.server.business.global.mj.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPosMgr;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.mjbase.optype.BuHua;

import java.util.ArrayList;
import java.util.List;

public class XMMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;

	public XMMJSetPosMgr(AbsMJSetRoom set) {
		this.set = set;
	}

	/**
	 * 开局补花
	 */
	public void startSetApplique() {
		boolean isBuHua = false;
		BuHua buHua = MJActMrg.getBuHua(MJActMrg.NORMAL);
		for (int idx = 0; idx < this.set.getPlayerNum(); idx++) {
			int i = (set.getDPos() + idx) % this.set.getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				if (buHua.checkApplique(setPos.getmSetPos())) {
					buHua.privateCardApplique(setPos.getmSetPos());
					isBuHua = true;
				}
			}
		}

		if (isBuHua) {
			startSetApplique();
		} else {
			return;
		}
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

	@Override
	public void clearChiList() {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				setPos.getmSetPos().cleanChiList();
			}
		}
	}
	
//	/**
//	 * 是否打出金
//	 * 
//	 * @return
//	 */
//	public boolean isAllPosOutJin() {
//		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
//			AbsMJSetPos setPos = this.set.getMJSetPos(i);
//			if (null != setPos) {
//				if (setPos.getmSetPos().sizeOutCardIDs() <= 0)
//					continue;
//				if (setPos.getmSetPos().isOutJinCard())
//					return true;
//			}
//		}
//		return false;
//	}

	
	public boolean isAllYou() {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				XMMJSetOp xSetOp = (XMMJSetOp) setPos.getmSetOp();
				if (xSetOp.isYou())
					return true;
			}
		}
		return false;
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
		// 找到平胡动作并移除
		int[] arr = removeOpType(OpType.QiangGangHu, true);
		if (arr[0] >= 0) {
			// 可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.QiangGangHu);
			return new NextOpType(opTypeList, arr[0]);
		}
		return null;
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
		if (this.isJin(curCardID))
			return;
		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.getmSetPos().isJinCard() == 2)
				continue;
			if (setPos.checkOpType(curCardID, OpType.Hu)) {
				huList.add(nextPos);
			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.QiangGangHu, huList);
	}

	private void checkOutOpType(int curOpPos, int curCardID) {
		if (this.isJin(curCardID))
			return;
		check_otherPingHu(curOpPos, curCardID);
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
		check_LowerChi(curOpPos, curCardID);
	}
	
	private boolean isJin (int curCardID) {
		int cardType = curCardID / 100;
		if (cardType == 0)
			return false;
		if (this.set.getMJSetCard().jins.contains(cardType)) {
			return true;
		}
		return false;
	}
	


	private NextOpType opMapOutCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();		
		// 找到平胡动作并移除
		int[] arr = removeOpType(OpType.PingHu, true);
		if (arr[1] > 0) {
			// 可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(getPosOpType(arr[0]));
			return new NextOpType(opTypeList, arr[0]);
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

			if (opTypeList.size() > 1) {
				int[] chi = removeOpType(OpType.Chi, false);
				if (arr[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi, true);
				}
			} else if (jieGang[0] == -1 && peng[0] == -1) {
				int[] chi = removeOpType(OpType.Chi, false);
				if (arr[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi, true);
				}
			}
			return new NextOpType(opTypeList, arr[0]);
		}

		int[] jieGang = removeOpType(OpType.JieGang, false);
		if (jieGang[0] >= 0) {
			opTypeList.add(OpType.JieGang);
			opTypeList.add(OpType.Peng);
			removeOpType(OpType.JieGang, true);
			removeOpType(OpType.Peng, true);
			int[] chi = removeOpType(OpType.Chi, false);
			if (jieGang[0] == chi[0]) {
				opTypeList.add(OpType.Chi);
				removeOpType(OpType.Chi, true);
			}
			return new NextOpType(opTypeList, jieGang[0]);
		} else {
			int[] peng = removeOpType(OpType.Peng, false);
			if (peng[0] >= 0) {
				opTypeList.add(OpType.Peng);
				removeOpType(OpType.Peng, true);

				int[] chi = removeOpType(OpType.Chi, false);
				if (peng[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi, true);
				}
				return new NextOpType(opTypeList, peng[0]);
			}
		}

		int[] chi = removeOpType(OpType.Chi, false);
		if (chi[0] >= 0) {
			opTypeList.add(OpType.Chi);
			removeOpType(OpType.Chi, true);
			return new NextOpType(opTypeList, chi[0]);

		}

		return null;

	}


	private void check_otherPingHu(int curOpPos, int curCardID) {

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

	/**
	 * 检查下家 吃
	 * 
	 * @return
	 */
	private void check_LowerChi(int curOpPos, int curCardID) {
		int nextPos = (curOpPos + 1) % this.set.getRoom().getPlayerNum();
		AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
		if (setPos.checkOpType(curCardID, OpType.Chi)) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(nextPos);
			hMapOpType.put(OpType.Chi, list);
			return;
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
		check_otherSanJin();
		check_otherQiangJin(curOpPos);
	}

	private NextOpType opMapTH () {
		List<OpType> opTypeList = new ArrayList<OpType>();
		//找到平胡动作并移除
		int[] arr = removeOpType(OpType.TianHu,true);
		if (arr[0] >-1) {
			//可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.TianHu);
			
			int[] jinDao = removeOpType(OpType.SanJinDao, false);
			if (arr[0] == jinDao[0]) {
				opTypeList.add(OpType.SanJinDao);
				removeOpType(OpType.SanJinDao,true);
			}
			
			int[] qiangJin = removeOpType(OpType.QiangJin, false);
			if (jinDao[0] == qiangJin[0]) {
				opTypeList.add(OpType.QiangJin);
				removeOpType(OpType.QiangJin,true);
			}
			return new NextOpType(opTypeList, arr[0]);
		}
		
		int[] jinDao = removeOpType(OpType.SanJinDao, true);
		if (jinDao[0] > -1) {
			opTypeList.add(OpType.SanJinDao);
			int[] qiangJin = removeOpType(OpType.QiangJin, false);
			if (jinDao[0] == qiangJin[0]) {
				opTypeList.add(OpType.QiangJin);
				removeOpType(OpType.QiangJin,true);
			}
			return new NextOpType(opTypeList, jinDao[0]);
		}
		
		int[] qiangJin = removeOpType(OpType.QiangJin, true);
		if (qiangJin[0] > -1) {
			opTypeList.add(OpType.QiangJin);
			return new NextOpType(opTypeList, qiangJin[0]);
		}
		
		return null;
	}

	/**
	 * 检查天胡
	 */
	private void check_otherTianHu() {
		List<Integer> huList = new ArrayList<Integer>();
		AbsMJSetPos pos = this.set.getMJSetPos(set.getDPos());
		if (pos.checkOpType(0, OpType.Hu)) {
			huList.add(set.getDPos());
			hMapOpType.put(OpType.TianHu, huList);
		}	

	}

	/**
	 * 检查三金倒
	 */
	private void check_otherSanJin() {
		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 0; i < this.set.getPlayerNum(); i++) {
			int nextPos = (1 + i) % this.set.getPlayerNum();
			AbsMJSetPos pos = this.set.getMJSetPos(nextPos);
			if (pos.checkOpType(0, OpType.SanJinDao)) {
				huList.add(nextPos);
				break;
			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.SanJinDao, huList);
	}
	
	/**
	 * 检查抢金
	 */
	private void check_otherQiangJin(int posIdx) {
		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 1; i <= this.set.getPlayerNum(); i++) {
			int nextPos = (posIdx + i) % this.set.getPlayerNum();			
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(0, OpType.QiangJin)) {
				huList.add(nextPos);
			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.QiangJin, huList);
	}

	
}
