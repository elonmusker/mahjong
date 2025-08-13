package com.ddm.server.business.global.mj.ygmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJResults;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.ArrayList;
import java.util.List;

/**
 *余干麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class YGMJSetPos extends AbsMJSetPos {
	private YGMJCalcPosEnd qCalcPosEnd = new YGMJCalcPosEnd();
	private ReturnHuEnum returnHuEnum = ReturnHuEnum.Not;
	private ReturnHuEnum paoHuEnum = ReturnHuEnum.Not;
	private int outCardJinSize = 0;
	private YGMJRoomSet ySet = null;
	// 听金牌数量
	private int tingJin_CardNum = 0;
	// 听金牌时打出金的数量
	private int tingJin_CardOutNum = 0;
	@SuppressWarnings("rawtypes")
	public YGMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new YGMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.YGMJ.value()));
		this.set = set;
		this.ySet = (YGMJRoomSet) set;
	}

	/**
	 * 听牌的人可以看所有人的牌
	 * @param pos
	 * @return
	 */
	public BaseMJSet_Pos getNotify(int pos) {
		Integer posInt = pos;
		// 检查位置玩家是否听牌
		boolean isTingCard = this.ySet.getTingCardMap().containsKey(posInt);
		//如果听牌，则可以看其他人的牌
		if (isTingCard)
			return getNotify(isTingCard);
		return null;
	}
	
	public BaseMJSet_Pos getNotify(long pid) {
		boolean isSelf = pid == this.mSetPos.getPid();
		if (!isSelf) {
			isSelf = this.ySet.getTingCardMap().containsValue(pid);
		}
		
		return getNotify(isSelf);
	}


	
	public BaseMJSet_Pos getNotify(boolean isSelf) {
		if (getmSetPos().isPublic() || getmSetPos().isRevealCard()) {
			isSelf = true;
		}
		BaseMJSet_Pos ret = new BaseMJSet_Pos();
		ret.posID = this.getmSetPos().getPosId();
		// 是自己
		int length = getmSetPos().sizePrivateCard();
		for (int i = 0; i < length; i++) {
			ret.shouCard.add(isSelf ? getmSetPos().getPCard(i).cardID : 0);
		}
		ret.huCard = isSelf ? this.getmSetPos().getHuCardTypes() : null; 
		if (this.getmSetPos().getHandCard() != null) {
			ret.handCard = isSelf ? this.getmSetPos().getHandCard().cardID : 5000;
		}
		ret.outCard = new ArrayList<>(this.getmSetPos().getOutCardIDs()); // 打出的牌，这里不过虑被人接收的
		ret.publicCardList = new ArrayList<>(this.getmSetPos()
				.getPublicCardList());
		return ret;
	}

	
	
	@Override
	public void calcPosPoint() {
		this.qCalcPosEnd.calcPosEnd(this.mSetPos);
	}

	@Override
	public boolean doOpType(int cardID, OpType opType) {
		return mSetOp.doOpType(this.getmSetPos(), cardID, opType);
	}

	@Override
	public boolean checkOpType(int cardID, OpType opType) {
		return mSetOp.checkOpType(this.getmSetPos(), cardID, opType);
	}

	@Override
	public List<OpType> recieveOpTypes() {
		//清空胡的动作
		cleanOpHu();
		List<OpType> opTypes = new ArrayList<OpType>();
		//1、单吊碰碰胡
		//2、德国七对、德国七星十三烂、德国碰碰胡
		//3、带宝七星十三烂、德国十三烂、普通单吊
		//4、带宝七对、德国平胡、带宝碰碰胡、带宝十三烂
		//5、带宝平胡
		if (checkOpType(0, OpType.DaDuiPeng)) {
			opTypes.add(OpType.DaDuiPeng);
		} else if (checkOpType(0, OpType.DDHu)) {
			opTypes.add(OpType.DDHu);
		} else if (checkOpType(0, OpType.SSBK)) {
			opTypes.add(OpType.SSBK);
		} else if (checkOpType(0, OpType.Hu)) {
			opTypes.add(OpType.Hu);
		}
		
		
		
		if (opTypes.size() > 0) {
			YGMJSetOp ygSetOp = (YGMJSetOp) this.mSetOp;
			// 检查 杠上开花
			if (ygSetOp.isGangHua()) {
				opTypes.set(0, OpType.GSKH);
				this.mSetPos.setmHuOpType(MJHuOpType.GSKH);
			} else {
				this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
			}
		}
	
		
		if (!isTingJin_CardNum()) {
			if (checkOpType(0, OpType.AnGang))
				opTypes.add(OpType.AnGang);
			if (checkOpType(0, OpType.Gang))
				opTypes.add(OpType.Gang);
		}
		opTypes.add(OpType.Out);
		return opTypes;
	}


	
	

	
	
	
	
	
	

	
	@Override
	public BaseMJRoom_PosEnd<YGMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<YGMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<YGMJCalcPosEnd>();
		this.qCalcPosEnd.calcPosPoint(this.mSetPos);

		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_YGMJ, GameType.YGMJ);
		ret.point = this.mSetPos.getEndPoint(); // 本局积分变更
		ret.endPoint = this.qCalcPosEnd;
		for (MJCard card : this.mSetPos.getPrivateCard())
			ret.shouCard.add(card.cardID); // 手牌，公开， 如果个数是3n+2,则独立显示手牌
		ret.handCard = this.mSetPos.getHandCard() == null ? 0 : this.mSetPos.getHandCard().cardID;
		ret.publicCardList = this.mSetPos.getPublicCardList();
		ret.huaList = this.mSetPos.getHuaList();
		mSetPos.pidPointEnd();

		calcResults();
		return ret;
	}




	@Override
	public OpType checkPingHu(int cardID) {
		OpType opType = OpType.Not;	
		List<OpType> opTypes = new ArrayList<OpType>();
		if (checkOpType(cardID, OpType.DaDuiPeng)) {
			opTypes.add(OpType.DaDuiPeng);
		} else if (checkOpType(cardID, OpType.DDHu)) {
			opTypes.add(OpType.DDHu);
		} else if (checkOpType(cardID, OpType.SSBK)) {
			opTypes.add(OpType.SSBK);
		} else if (checkOpType(cardID, OpType.Hu)) {
			opTypes.add(OpType.Hu);
		}		
		if (opTypes.size() > 0) {
			opType = opTypes.get(0);
		}

		if (!OpType.Not.equals(opType)) {
			
			// 检查 天胡
			if (this.set.isAtFirstHu()) {
				opType = OpType.TianHu;
				this.mSetPos.setmHuOpType(MJHuOpType.TianHu);
				return opType;
			}
			
			// 清空胡的动作
			if (!this.checkMaxHu()) {
				return OpType.Not;
			}
			
			YGMJSetPosMgr mPosMgr = (YGMJSetPosMgr) this.set.getSetPosMgr();
			// 检查 地胡
			if (mPosMgr.checkDiHu()) {
				opType = OpType.DiHu;
				this.mSetPos.setmHuOpType(MJHuOpType.DiHu);
				// 设置 胡的动作
				this.setOpCardType();
				return opType;
			} 
			// 设置 胡的动作
			this.setOpCardType();
			this.mSetPos.setmHuOpType(MJHuOpType.PingHu);
		}
		return opType;
	}

	
	/**
	 * 获取胡牌类型
	 * 小类型
	 * @return
	 */
	public ReturnHuEnum getReturnHuEnum() {
		return returnHuEnum;
	}

	/**
	 * 设置胡牌类型
	 * 小类型
	 * @param returnHuEnum
	 */
	public void setReturnHuEnum(ReturnHuEnum returnHuEnum) {
		if (this.returnHuEnum.equals(returnHuEnum))
			return;
		this.returnHuEnum = returnHuEnum;
	}

	/**
	 * 获取打出牌的数量
	 * @return
	 */
	public int getOutCardJinSize() {
		return outCardJinSize;
	}
	
	/**
	 * 添加打出金牌的数量
	 * @param outCardJinSize
	 */
	public void addOutCardJinSize(int cardID) {
		int cardType = cardID/100;
		// 如果牌类型 <= 0
		if (cardType <= 0)
			return;
		// 检查是否金牌类型。
		if (this.set.getMJSetCard().getJin().type == cardType) {
			this.outCardJinSize++;
		}
	}
	
	/**
	 * 杠宝，碰宝
	 * @param count
	 */
	public void addOutCardJinSize (int cardID,OpType opType) {
		int cardType = cardID/100;
		// 如果牌类型 <= 0
		if (cardType <= 0)
			return;
		if (this.set.getMJSetCard().getJin().type == cardType) {
			// 余干麻将，接杠，宝牌
			if (OpType.JieGang.equals(opType)) {
				// 算 3飞宝
				this.outCardJinSize += 3;
			} else if (OpType.Peng.equals(opType)) {
				// 碰宝
				// 算 2飞宝
				this.outCardJinSize += 2;
			} else if (OpType.Gang.equals(opType)) {
				// 补杠
				this.outCardJinSize += 1;
			}
		}
	}
	
	/**
	 * 设置 胡的动作
	 */
	public void setOpCardType() {
		this.paoHuEnum = this.getReturnHuEnum();
	}
	
	/**
	 * 检查最大的胡
	 */
	private boolean checkMaxHu () {
		if (ReturnHuEnum.Not.equals(this.paoHuEnum)){
			return true;
		}
		// 如果 上次是带宝对对胡
		if (!ReturnHuEnum.DD_Not.equals(this.paoHuEnum) && !ReturnHuEnum.QX_SSL_Not.equals(this.paoHuEnum)) {
			// 检查这次是否 无带宝 对对胡
			if (ReturnHuEnum.DD_Not.equals(this.returnHuEnum)) {
				return true;
			}  else if (ReturnHuEnum.QX_SSL_Not.equals(this.returnHuEnum)) {
				return true;
			}
		} 
		return false;
	}
	
	/**
	 * 清空胡的动作
	 */
	public void cleanOpHu () {
		getmSetPos().cleanOpCardType();
		this.paoHuEnum = ReturnHuEnum.Not;
	}

	
	/**
	 * 是否听牌看牌
	 * @return
	 */
	public boolean isTingJin_CardNum() {
		return this.tingJin_CardNum > 0;
	}

	/**
	 * 设置听得金牌数量
	 * @param tingJin_CardNum
	 */
	public void setTingJinCardNum(int tingJin_CardNum) {
		this.tingJin_CardNum = tingJin_CardNum;
	}

	
	/**
	 * 听金时是否打金
	 * @param outCard
	 */
	public boolean isTingJinCardOut(int outCard) {
		if (this.tingJin_CardOutNum >= this.tingJin_CardNum)
			return false;
		int cardType = outCard/100;
		
		// 如果牌类型 <= 0
		if (cardType <= 0)
			return false;
		// 检查是否金牌类型。
		if (this.set.getMJSetCard().getJin().type == cardType) {
			this.tingJin_CardOutNum++;
			return true;
		} else {
			return false;
		}
		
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
		lResults.addGangTypes(this.qCalcPosEnd.getGangTypes());
		lResults.setFeiBaoNum(this.qCalcPosEnd.getFeiBaoNum());
		lResults.setSbflNum(this.qCalcPosEnd.getSbflNum());
		this.mSetPos.setResults(lResults);
	}

	
	
}
