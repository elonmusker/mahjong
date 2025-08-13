package com.ddm.server.business.global.mj.fzmj;

import com.ddm.common.cenum.mj.MJCEnum.FZMJCfg;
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

public class FZMJSetPosMgr extends AbsMJSetPosMgr {
	protected AbsMJSetRoom set;
	public FZMJSetPosMgr (AbsMJSetRoom set) {
		this.set = set;	
	}
	
	/**
	 * 开局补花
	 */
	public void startSetApplique () {
		boolean isBuHua = false;
		BuHua buHua= MJActMrg.getBuHua(MJActMrg.NORMAL);
		for (int idx = 0; idx< this.set.getPlayerNum(); idx++) {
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
	
	
	/**
	 * 是否打出金
	 * 
	 * @return
	 */
	public boolean isAllPosOutJin() {
		for (int i = 0; i < this.set.getRoom().getPlayerNum(); i++) {
			AbsMJSetPos setPos = this.set.getMJSetPos(i);
			if (null != setPos) {
				if (setPos.getmSetPos().sizeOutCardIDs() <=0)
					continue;
				if (setPos.getmSetPos().isOutJinCard())
					return true;
			}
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
		if (isAllPosOutJin())
			return;
		switch (opType) {
		case Out:
			checkOutOpType(curOpPos,curCardID);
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
		case TianHu:
		case SanJinDao:
		case QiangJin:
			nOpType = opMapTH();
			break;
		default:
			break;
		}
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
	
	private void checkOutOpType (int curOpPos, int curCardID) {
		check_otherJinLong(curOpPos,curCardID);
		check_otherJinQue(curOpPos,curCardID);
		
		check_otherPingHu(curOpPos,curCardID);
		check_otherJieGang(curOpPos,curCardID);
		check_otherPeng(curOpPos,curCardID);
		check_LowerChi(curOpPos,curCardID);
	}

	

	
	private NextOpType opMapOutCard() {
		List<OpType> opTypeList = new ArrayList<OpType>();
		int[] jinLong = removeOpType(OpType.JinLong,true);
		if (jinLong[0]>-1) {
			
			int[] arr = removeOpType(OpType.PingHu,false);
			if (arr[0] == jinLong[0]) {
				//可以操作平胡的人数 > 0，直接对第一个下发平胡
				OpType posOpType = getPosOpType(arr[0]);
				if (OpType.QingYiSe.equals(posOpType)) {
					opTypeList.add(posOpType);
					removeOpType(OpType.PingHu,true);
				} else {
					opTypeList.add(OpType.JinLong);
				}
			}  else {
				opTypeList.add(OpType.JinLong);
			}
			return new NextOpType(opTypeList, jinLong[0]);
		}
		
		int[] jinQue = removeOpType(OpType.JinQue,true);
		if (jinQue[0]>-1) {
			
			//找到平胡动作并移除
			int[] arr = removeOpType(OpType.PingHu,false);
			if (arr[0] == jinQue[0]) {
				//可以操作平胡的人数 > 0，直接对第一个下发平胡
				OpType posOpType = getPosOpType(arr[0]);
				if (OpType.QingYiSe.equals(posOpType) || OpType.HunYiSe.equals(posOpType)) {
					opTypeList.add(posOpType);
					removeOpType(OpType.PingHu,true);
				} else {
					opTypeList.add(OpType.JinQue);
				}
			}  else {
				opTypeList.add(OpType.JinQue);
			}
			return new NextOpType(opTypeList, jinQue[0]);
		}
		
		//找到平胡动作并移除
		int[] arr = removeOpType(OpType.PingHu,true);
		if (arr[1] > 0) {
			//可以操作平胡的人数 > 0，直接对第一个下发平胡
			opTypeList.add(getPosOpType(arr[0]));
			return new NextOpType(opTypeList, arr[0]);
		} 
		
		if (arr[0] >= 0) {
			//如果操作平胡的
			opTypeList.add(getPosOpType(arr[0]));
			int[] jieGang = removeOpType(OpType.JieGang,false);
			if (arr[0] == jieGang[0]) {
				opTypeList.add(OpType.JieGang);
				removeOpType(OpType.JieGang,true);
			} 
			
			int[] peng = removeOpType(OpType.Peng,false);
			if (arr[0] == peng[0]) {
				opTypeList.add(OpType.Peng);
				removeOpType(OpType.Peng,true);
			}
			
			if (opTypeList.size() > 1) {
				int[] chi = removeOpType(OpType.Chi,false);
				if (arr[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi,true);
				}
			} else if (jieGang[0] == -1 && peng[0] == -1 ) {
				int[] chi = removeOpType(OpType.Chi,false);
				if (arr[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi,true);
				}
			}
			return new NextOpType(opTypeList, arr[0]);
		}
		
		int[] jieGang = removeOpType(OpType.JieGang,false);
		if (jieGang[0] >= 0) {
			opTypeList.add(OpType.JieGang);
			opTypeList.add(OpType.Peng);
			removeOpType(OpType.JieGang,true);
			removeOpType(OpType.Peng, true);

			int[] chi = removeOpType(OpType.Chi,false);
			if (jieGang[0] == chi[0]) {
				opTypeList.add(OpType.Chi);
				removeOpType(OpType.Chi,true);
			}
			return new NextOpType(opTypeList, jieGang[0]);
		} else {
			int[] peng = removeOpType(OpType.Peng,false);
			if (peng[0] >= 0) {
				opTypeList.add(OpType.Peng);
				removeOpType(OpType.Peng,true);
				
				int[] chi = removeOpType(OpType.Chi,false);
				if (peng[0] == chi[0]) {
					opTypeList.add(OpType.Chi);
					removeOpType(OpType.Chi,true);
				}
				return new NextOpType(opTypeList, peng[0]);
			} 
		}
		
				
		int[] chi = removeOpType(OpType.Chi,false);
		if (chi[0] >= 0) {
			opTypeList.add(OpType.Chi);
			removeOpType(OpType.Chi,true);
			return new NextOpType(opTypeList, chi[0]);

		} 

		
		
		return null;
		
	}
	
	
	
	/**
	 * 检查金雀
	 * @param curOpPos
	 * @param curCardID
	 */
	private void check_otherJinQue(int curOpPos, int curCardID) {
		if (set.getRoom().RoomCfg(FZMJCfg.JinQueNotPingHu))
			return;
		
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(curCardID, OpType.JinQue)) {
				List<Integer> list = new ArrayList<Integer>();
				list.add(nextPos);
				hMapOpType.put(OpType.JinQue, list);
				return;
			}
		}
	}
	
	/**
	 * 检查金龙
	 * @param curOpPos
	 * @param curCardID
	 */
	private void check_otherJinLong(int curOpPos, int curCardID) {
		for (int i = 1; i < this.set.getRoom().getPlayerNum(); i++) {
			int nextPos = (curOpPos + i) % this.set.getRoom().getPlayerNum();
			AbsMJSetPos setPos = this.set.getMJSetPos(nextPos);
			if (setPos.checkOpType(curCardID, OpType.JinLong)) {
				List<Integer> list = new ArrayList<Integer>();
				list.add(nextPos);
				hMapOpType.put(OpType.JinLong, list);
				return;
			}
		}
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
			if (arr[0] == qiangJin[0]) {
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
		for (int i = 0; i < this.set.getPlayerNum(); i++) {
			int nextPos = (1 + i) % this.set.getPlayerNum();
			AbsMJSetPos pos =  this.set.getMJSetPos(nextPos);
			if (pos.checkOpType(0, OpType.Hu)) {
				huList.add(nextPos);
				break;
			}
		}
		if (huList.size() > 0)
			hMapOpType.put(OpType.TianHu, huList);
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
