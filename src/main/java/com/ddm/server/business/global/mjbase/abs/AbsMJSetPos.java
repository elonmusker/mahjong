package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.MJSetPosRobot;

import java.util.ArrayList;
import java.util.List;

public abstract class AbsMJSetPos {
	protected MJSetPos mSetPos;
	protected AbsMJSetOp mSetOp;
	protected AbsMJSetRoom set;
	protected AbsCalcPosEnd calcPosEnd;
	private List<Integer> opCardTypeList = new ArrayList<Integer>();// 打牌类型

	protected int lianZhuangNum = 0;
	
	public AbsMJSetRoom getSet() {
		return set;
	}

	public MJSetPos getmSetPos() {
		return mSetPos;
	}

	public void setmSetPos(MJSetPos mSetPos) {
		this.mSetPos = mSetPos;
	}

	public AbsMJSetOp getmSetOp() {
		return mSetOp;
	}

	public void setmSetOp(AbsMJSetOp mSetOp) {
		this.mSetOp = mSetOp;
	}

	public abstract void calcPosPoint();

	public abstract BaseMJRoom_PosEnd<?> calcPosEnd();

	public BaseMJSet_Pos getNotify(int pos) {
		boolean isSelf = pos == this.mSetPos.getPosId();
		return getNotify(isSelf);
	}

	public BaseMJSet_Pos getNotify(long pid) {
		boolean isSelf = pid == this.mSetPos.getPid();
		return getNotify(isSelf);
	}

	public abstract BaseMJSet_Pos getNotify(boolean isSelf);


	public BaseMJSet_Pos getPlayBackNotify() {

		BaseMJSet_Pos ret = new BaseMJSet_Pos();
		ret.posID = this.getmSetPos().getPosId();
		// 是自己
		int length = getmSetPos().sizePrivateCard();
		for (int i = 0; i < length; i++) {
			ret.shouCard.add(getmSetPos().getPCard(i).cardID);
			ret.huCard = this.getmSetPos().getHuCardTypes(); // 可胡牌的 type 和
																// 番数；私人独享
		}
		if (this.getmSetPos().getHandCard() != null) {
			ret.handCard = this.getmSetPos().getHandCard().cardID;
		}

		ret.outCard = new ArrayList<>(this.getmSetPos().getOutCardIDs()); // 打出的牌，这里不过虑被人接收的
		ret.publicCardStrs = this.getmSetPos().getPublicCardList().toString();
		return ret;
	}
	
	public abstract boolean doOpType(int cardID, OpType opType);

	public abstract boolean checkOpType(int cardID, OpType opType);

	public abstract OpType checkPingHu(int cardID);
	
	public abstract List<OpType> recieveOpTypes();
	

	public MJSetPosRobot getSetPosRobot() {
		return new MJSetPosRobot(this.mSetPos);
	}

	public AbsCalcPosEnd getCalcPosEnd() {
		return calcPosEnd;
	}

	public AbsCalcPosEnd setCalcPosEnd(AbsCalcPosEnd calcPosEnd) {
		this.calcPosEnd = calcPosEnd;
		return this.calcPosEnd;
	}
		
	public void calcResults() {
		BaseMJResults lResults = (BaseMJResults) this.mSetPos.getResults();
		if (null == lResults)
			lResults = new BaseMJResults();
		
		if (!(HuType.NotHu.equals(this.mSetPos.getHuType()) || HuType.DianPao.equals(this.mSetPos.getHuType()))) {
			lResults.setHuCnt(this.mSetPos.pidHuCntEnd());
			lResults.addHuTypes(this.mSetPos.getHuType());
		}
		lResults.setPoint(this.mSetPos.pidSumPointEnd());
		lResults.addDianPaoPoint(this.mSetPos.getHuType());
		lResults.addLianZhuangPoint(this.lianZhuangNum);
		lResults.setPid(this.mSetPos.getPid());
		lResults.setPosId(this.mSetPos.getPosId());
		this.mSetPos.setResults(lResults);
	}
	
	public void setLianZhuangNum(int lianZhuangNum) {
		if (lianZhuangNum == 1) {
			this.lianZhuangNum += 1;
		}
	}
	
	
	
	/**
	 * 是否重复牌类型
	 * 
	 * @param opCardType
	 * @return
	 */
	public boolean isOpCardType(int opCardType) {
		if (this.opCardTypeList.contains(opCardType)) {
			return true;
		}
		return false;
	}

	public void setOpCardType(int opCardType) {
		this.opCardTypeList.add(opCardType);
	}
	
	public void cleanOpCardType() {
		this.opCardTypeList.clear();
	}


}
