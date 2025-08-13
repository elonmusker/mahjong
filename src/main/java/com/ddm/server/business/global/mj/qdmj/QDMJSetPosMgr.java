package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPosMgr;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * 青岛
 * @author Huaxing
 *
 */
public class QDMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;
//	private QDMJRoomSet hSet;
	public QDMJSetPosMgr(AbsMJSetRoom set) {
		this.set = set;
//		this.hSet = (QDMJRoomSet) set;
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
	
	/**
	 * 检查地胡
	 * @return
	 */
	public boolean checkDiHu(int curOpPos) {
		if (curOpPos == set.getDPos()) {
			return false;
		}
		QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(curOpPos);
		if (null == setPos)
			return false;
		if (setPos.getmSetPos().sizeOutCardIDs() < 1) {
			return true;
		}
		//判断庄家是否只出一张牌
//		if (setPos.getmSetPos().sizeOutCardIDs() == 1) {
//			for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
//				AbsMJSetPos qsetPos = this.set.getMJSetPos(i);
//				if (null != qsetPos) {
//					if (qsetPos.getmSetPos().getPosId() == set.getDPos())
//						continue;
//					if (qsetPos.getmSetPos().sizeOutCardIDs() == 1) {
//						return false;
//					}
//				}
//			}
//			return true;
//		}
		return false;
	}

	/**
	 * 大出牌后的检查
	 * */
	@Override
	public void checkOpType(int curOpPos, int curCardID, OpType opType) {
		hMapOpType.clear();
		posListMap.clear();

		switch (opType) {
		case Out:
			checkOutOpType(curOpPos, curCardID);
			break;
		case KouTing:	
			checkKouTingOpType(curOpPos, set.getLastOutCard());
			break;
		case Gang:
			checkOpTypeQGH(curOpPos, curCardID);
			break;
		case TianHu:
			checkOpTypeTianHu(curOpPos);
			break;
		case DiHu:
			checkDiHu(curOpPos);
			break;
		case NiuPai:
			checkNiuOpType(curOpPos);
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
			nOpType = opMapTH();
			break;
		case NiuPai:
			nOpType = opMapNiuPai();
			break;
		case KouTing:
			nOpType = opMapKouTingCard();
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
		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			OpType oType = setPos.checkPingHu(curCardID);
			if (!OpType.Not.equals(oType)) {
				huList.add(nextPos);

			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.QiangGangHu, huList);
	}

	private void checkOutOpType(int curOpPos, int curCardID) {
		QDMJRoomSet hSet = (QDMJRoomSet) this.set;
		if (hSet.isHaiDi())
			return;
		check_KouTing(curOpPos, curCardID);
		
		check_otherPingHu(curOpPos, curCardID);
		
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
		check_LowerChi(curOpPos, curCardID);
	}
	
	private void checkKouTingOpType(int curOpPos, int curCardID) {
		QDMJRoomSet hSet = (QDMJRoomSet) this.set;
		if (hSet.isHaiDi())
			return;
		
		check_otherPingHu(curOpPos, curCardID);
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
		check_LowerChi(curOpPos, curCardID);
	}
	
	private void checkNiuOpType(int curOpPos) {
		QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(curOpPos);

		if (setPos.checkOpType(0, OpType.NiuPai)) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(curOpPos);
			hMapOpType.put(OpType.NiuPai, list);
		}
	}
	
	/**
	 * 检查扣听
	 * */
	private boolean  check_KouTing(int curOpPos, int curCardID) {
		QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(curOpPos);
		if(setPos.isKouTing()) return false;
		if (setPos.getmSetPos().sizeHuCardTypes() > 0) {
			if (setPos.checkOpType(0, OpType.KouTing)) {
				List<Integer> list = new ArrayList<Integer>();
				list.add(curOpPos);
				hMapOpType.put(OpType.KouTing, list);
				return true;
			}
		}
//		if (setPos.getmSetPos().getTingList().contains(curCardID)) {
//			if (setPos.checkOpType(0, OpType.KouTing)) {
//				List<Integer> list = new ArrayList<Integer>();
//				list.add(curOpPos);
//				hMapOpType.put(OpType.KouTing, list);
//				return true;
//			}
//		}
		return false;
	}

	/**
	 * 检查下家 吃
	 * 
	 * @return
	 */
	private void check_LowerChi(int curOpPos, int curCardID) {
		int nextPos = (curOpPos + 1) % this.set.getRoom().getPlayerNum();
		QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(nextPos);
		if (setPos.isKouTing())
			return;
		if (setPos.checkOpType(curCardID, OpType.Chi)) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(nextPos);
			hMapOpType.put(OpType.Chi, list);
			return;
		}
	}
	
	private NextOpType opMapKouTingCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		// 找到平胡动作并移除
		
			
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

	
	private NextOpType opMapOutCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		// 找到平胡动作并移除
		int[] kouTing = removeOpType(OpType.KouTing, true);
		if (kouTing[0] >= 0) {
			// 可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.KouTing);
			return new NextOpType(opTypeList, kouTing[0]);
		}
			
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
			QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(nextPos);
			if(setPos.getmSetPos().isJinCard() > 0){
				continue;
			}
			OpType oType = OpType.Not;
			if (!setPos.getLouHuList().contains(curCardID/100)) {
				oType = setPos.checkPingHu(curCardID);
			}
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
			QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(nextPos);
			if (setPos.isKouTing())
				continue;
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
			QDMJSetPos setPos = (QDMJSetPos) this.set.getMJSetPos(nextPos);
			if (!setPos.isKouTing() && setPos.checkOpType(curCardID, OpType.JieGang)) {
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

	private NextOpType opMapTH () {
		List<OpType> opTypeList = new ArrayList<OpType>();
		//找到平胡动作并移除
		int[] arr = removeOpType(OpType.TianHu,true);
		if (arr[0] >-1) {
			//可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.TianHu);
			return new NextOpType(opTypeList, arr[0]);
		}
				
		return null;
	}
	
	private NextOpType opMapNiuPai () {
		List<OpType> opTypeList = new ArrayList<OpType>();
		//找到平胡动作并移除
		int[] arr = removeOpType(OpType.NiuPai,true);
		if (arr[0] >-1) {
			//可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.NiuPai);
			return new NextOpType(opTypeList, arr[0]);
		}
		
		int[] arr1 = removeOpType(OpType.Out,true);
		if (arr1[0] >-1) {
			//可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.Out);
			return new NextOpType(opTypeList, arr1[0]);
		}
				
		return null;
	}

	/**
	 * 检查天胡
	 */
	private void check_otherTianHu() {
		List<Integer> huList = new ArrayList<Integer>();
		AbsMJSetPos pos = this.set.getMJSetPos(this.set.getDPos());
		OpType oTypes = pos.checkPingHu(0);
		if (!OpType.Not.equals(oTypes)) {
			huList.add(this.set.getDPos());
			this.posListMap.put(this.set.getDPos(), oTypes);
			this.hMapOpType.put(oTypes, huList);
		}	
	}
	
}
