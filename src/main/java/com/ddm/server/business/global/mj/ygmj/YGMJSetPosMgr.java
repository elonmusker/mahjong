package com.ddm.server.business.global.mj.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPosMgr;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * 余干麻将
 * @author Huaxing
 *
 */
public class YGMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;

	public YGMJSetPosMgr(AbsMJSetRoom set) {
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
	public boolean checkDiHu() {
		YGMJSetPos setPos = (YGMJSetPos) this.set.getMJSetPos(set.getDPos());
		if (null == setPos)
			return false;
		//判断庄家是否只出一张牌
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

		List<Integer> huList = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			YGMJSetPos setPos = (YGMJSetPos) this.set.getMJSetPos(nextPos);	
			OpType oType = setPos.checkPingHu(curCardID);
			if (!OpType.Not.equals(oType)) {
				huList.add(nextPos);
				this.posListMap.put(nextPos, oType);
			}
			
			
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.QiangGangHu, huList);
	}

	private void checkOutOpType(int curOpPos, int curCardID) {
//		this.checkPosTingCard(curOpPos, curCardID);
		check_otherPingHu(curOpPos, curCardID);
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
		check_LowerChi(curOpPos, curCardID);
	}


	private NextOpType opMapOutCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();		
		
		// 找到听牌看牌动作并移除
		int[] tingKan = removeOpType(OpType.TingKan, true);
		if (tingKan[0] >= 0) {
			// 可以操作听牌的人数 > 0，直接对第一个下发平胡
			opTypeList.add(OpType.TingKan);
			return new NextOpType(opTypeList, tingKan[0]);
		}

		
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


	private void checkPosTingCard(int curOpPos,int curCardID) {
		YGMJRoomSet ygSet = (YGMJRoomSet) this.set;
		if (ygSet == null)
			return;
		// 检查是否听牌看牌
		if (!ygSet.getRoom().RoomCfg(YGMJCfg.TPKP)) {
			return;
		}
		Integer cOpPos = curOpPos;
		// 检查当前用户是否听牌扣牌
		if (ygSet.getTingCardMap().containsKey(cOpPos)) {
			return;
		}
		
		AbsMJSetPos setPos = ygSet.getMJSetPos(curOpPos);
		if (null == setPos)
			return;
		int sizeHuCards = setPos.getmSetPos().sizeHuCardTypes();
		if (sizeHuCards > 0) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(curOpPos);
			this.hMapOpType.put(OpType.TingKan, list);
		}
		
	}
	
	private void check_otherPingHu(int curOpPos, int curCardID) {	
		List<Integer> list = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			OpType oType = setPos.checkPingHu(curCardID);
			if (!OpType.Not.equals(oType)) {
				if (OpType.Hu.equals(oType)) {
					oType = OpType.PingHu;
				}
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
		YGMJSetPos setPos = (YGMJSetPos) this.set.getMJSetPos(nextPos);
		// 如果玩家听牌看牌，不检查
		if (setPos.isTingJin_CardNum())
			return;
		if (setPos.checkOpType(curCardID, OpType.Chi)) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(nextPos);
			hMapOpType.put(OpType.Chi, list);
			return;
		}
	}

	/**
	 * 检查碰
	 * @param curOpPos
	 * @param curCardID
	 */
	private void check_otherPeng(int curOpPos, int curCardID) {
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			YGMJSetPos setPos = (YGMJSetPos) this.set.getMJSetPos(nextPos);
			// 如果玩家听牌看牌，不检查
			if (setPos.isTingJin_CardNum())
				continue;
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
			YGMJSetPos setPos = (YGMJSetPos) this.set.getMJSetPos(nextPos);
			// 如果玩家听牌看牌，不检查
			if (setPos.isTingJin_CardNum())
				continue;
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
