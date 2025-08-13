package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.hbyxmj.SHBYXMJ_SetLiang;
import com.ddm.server.business.global.mjbase.NextOpType;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPosMgr;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * 湖北阳新
 * @author Huaxing
 *
 */
public class HBYXMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;
	private HBYXMJRoomSet hSet;
	public HBYXMJSetPosMgr(AbsMJSetRoom set) {
		this.set = set;
		this.hSet = (HBYXMJRoomSet) set;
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

	
	public void checkPosPrivateCard () {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			HBYXMJSetPos setPos = (HBYXMJSetPos) this.set.getMJSetPos(i);
			if (setPos.getmSetPos().isJinCard() >= 2) {
				setPos.setTwoJin(true);
			}
		}
	}
	
	public void checkAllLiangChi () {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			HBYXMJSetPos setPos = (HBYXMJSetPos) this.set.getMJSetPos(i);
			if (setPos.checkOpType(0, OpType.ChiLiang)) {
				this.hSet.addLiangMap(setPos.getmSetPos().getPid());
				this.hSet.getRoom().notify2Pos(setPos.getmSetPos().getPosId(), SHBYXMJ_SetLiang.make(this.hSet.getRoom().getRoomID()));
			}
		}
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
		int cardType = curCardID / 100;
		// 如果是金牌者跳过
		if (this.set.getMJSetCard().getJin().type == cardType) {
			return;
		}

		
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
		HBYXMJRoomSet hSet = (HBYXMJRoomSet) this.set;
		if (hSet.isHaiDi())
			return;
		check_otherPingHu(curOpPos, curCardID);
		check_otherJieGang(curOpPos, curCardID);
		check_otherPeng(curOpPos, curCardID);
		check_LowerChi(curOpPos, curCardID);
	}

	/**
	 * 检查下家 吃
	 * 
	 * @return
	 */
	private void check_LowerChi(int curOpPos, int curCardID) {
		int nextPos = (curOpPos + 1) % this.set.getRoom().getPlayerNum();
		HBYXMJSetPos setPos = (HBYXMJSetPos) this.set.getMJSetPos(nextPos);
		if (setPos.isTwoJin())
			return;
		if (setPos.checkOpType(curCardID, OpType.Chi)) {
			List<Integer> list = new ArrayList<Integer>();
			list.add(nextPos);
			hMapOpType.put(OpType.Chi, list);
			return;
		}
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
		if (this.set.getRoom().RoomCfg(HBYXMJCfg.JZMH))
			return;
		int cardType = curCardID/100;
		if (this.set.getMJSetCard().getJin().type == cardType) {
			return;
		}
		List<Integer> list = new ArrayList<Integer>();
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			HBYXMJSetPos setPos = (HBYXMJSetPos) this.set.getMJSetPos(nextPos);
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
			HBYXMJSetPos setPos = (HBYXMJSetPos) this.set.getMJSetPos(nextPos);
			if (setPos.isTwoJin())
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
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(curCardID, OpType.JieGang)) {
				List<Integer> list = new ArrayList<Integer>();
				list.add(nextPos);
				hMapOpType.put(OpType.JieGang, list);
				return;
			}
		}
	}


}
