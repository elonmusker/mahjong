package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg;
import com.ddm.common.cenum.mj.MJCEnum.HBYXMJCfg.HBYXMJWf;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJCalcEnum.HBYX_CalcEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetCard;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.ArrayList;
import java.util.List;

/**
 * 湖北阳新麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class HBYXMJSetPos extends AbsMJSetPos {
	private HBYXMJCalcPosEnd qCalcPosEnd;
	private HBYXMJRoomSet nRoomSet;
	private List<HBYX_CalcEnum> hCalcEnums = new ArrayList<HBYX_CalcEnum>();
	private boolean isTwoJin = false;
	private HBYXMJRoom<?> hRoom;
	
	private int zhongPoint = 0;
	private int faPoint = 0;
	private List<List<Integer>> chiList = new ArrayList<List<Integer>>();

	@SuppressWarnings("rawtypes")
	public HBYXMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new HBYXMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.HBYXMJ.value()));
		this.qCalcPosEnd = (HBYXMJCalcPosEnd) setCalcPosEnd(new HBYXMJCalcPosEnd(this.mSetPos));
		this.set = set;
		this.nRoomSet = (HBYXMJRoomSet) this.set;
		this.hRoom = (HBYXMJRoom<?>) this.set.getRoom();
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
			ret.handCard = isSelf ? this.getmSetPos().getHandCard().cardID
					: 5000;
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
	
	public void calcEnd () {
		this.qCalcPosEnd.calcPosPoint(this.mSetPos);
	}
	

	@Override
	public boolean doOpType(int cardID, OpType opType) {
		int cardType = cardID /100;
		boolean isDo = mSetOp.doOpType(this.getmSetPos(), cardID, opType);
		if (this.isTwoJin && isDo) {
			if (this.getmSetPos().jinTypes().contains(cardType)) {
				switch (opType) {
				case AnGang:
				case Gang:
				case JieGang:
					this.isTwoJin = false;
					break;
				default:
					break;
				}
			}			
		}
		return isDo;
	}

	@Override
	public boolean checkOpType(int cardID, OpType opType) {
		return mSetOp.checkOpType(this.getmSetPos(), cardID, opType);
	}

	@Override
	public List<OpType> recieveOpTypes() {
		cleanOpCardType();
		this.hCalcEnums.clear();
		List<OpType> opTypes = new ArrayList<OpType>();
		if (checkOpType(0, OpType.DDHu)) {
			if (checkOpType(0, OpType.QYS_HHDDHu)) {
				this.hCalcEnums.add(HBYX_CalcEnum.QYS);
				this.hCalcEnums.add(HBYX_CalcEnum.HHDDHu);
			} else if (checkOpType(0, OpType.HHDDHu)) {
				this.hCalcEnums.add(HBYX_CalcEnum.HHDDHu);
			}
			opTypes.add(OpType.DDHu);
		} else if (checkOpType(0, OpType.MenZi)) {
			opTypes.add(OpType.MenZi);
		} else if (checkOpType(0, OpType.Hu)) {
			opTypes.add(OpType.Hu);
		} 
		
		if (opTypes.size() > 0) {
			HBYXMJSetOp hSetOp = (HBYXMJSetOp) this.mSetOp;
			if (hSetOp.isGangHua() && this.hRoom.isWf(HBYXMJWf.YX, HBYXMJCfg.GSKH)) {
				this.hCalcEnums.add(HBYX_CalcEnum.HGang);
			}
			if (this.nRoomSet.isHaiDi()) {
				this.hCalcEnums.add(HBYX_CalcEnum.HDLY);
			}
			this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
		}

		if (checkOpType(0, OpType.Ting)) {
			opTypes.add(OpType.Ting);
		}
		if (!this.nRoomSet.isHaiDi()) {
			if (checkOpType(0, OpType.AnGang))
				opTypes.add(OpType.AnGang);
			if (checkOpType(0, OpType.Gang))
				opTypes.add(OpType.Gang);
		}
		opTypes.add(OpType.Out);

		return opTypes;
	}

	@Override
	public BaseMJRoom_PosEnd<HBYXMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<HBYXMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<HBYXMJCalcPosEnd>();
		
		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_HBYXMJ, GameType.HBYXMJ);
		ret.point = this.mSetPos.getEndPoint(); // 本局积分变更
		ret.endPoint = this.qCalcPosEnd;
		for (MJCard card : this.mSetPos.getPrivateCard())
			ret.shouCard.add(card.cardID); // 手牌，公开， 如果个数是3n+2,则独立显示手牌
		ret.handCard = this.mSetPos.getHandCard() == null ? 0 : this.mSetPos
				.getHandCard().cardID;
		ret.publicCardList = this.mSetPos.getPublicCardList();
		ret.huaList = this.mSetPos.getHuaList();
		mSetPos.pidPointEnd();

		calcResults();
		return ret;
	}

	@Override
	public OpType checkPingHu(int cardID) {
		OpType opType = OpType.Not;
		this.hCalcEnums.clear();

		
		if (checkOpType(cardID, OpType.DDHu)) {
			if (checkOpType(cardID, OpType.QYS_HHDDHu)) {
				this.hCalcEnums.add(HBYX_CalcEnum.QYS);
				this.hCalcEnums.add(HBYX_CalcEnum.HHDDHu);
			} else if (checkOpType(cardID, OpType.HHDDHu)) {
				this.hCalcEnums.add(HBYX_CalcEnum.HHDDHu);
			}
			this.hCalcEnums.add(HBYX_CalcEnum.DDHu);
			opType = OpType.DDHu;			
		} else if (checkOpType(cardID, OpType.Hu) && !isTwoJin()) {
			this.hCalcEnums.add(HBYX_CalcEnum.Hu);
			opType = OpType.Hu;
		} 

		if (!OpType.Not.equals(opType)) {
			int cardType = cardID /100;
			if (isOpCardType(cardType)) {
				return OpType.Not;
			}
			setOpCardType(cardType);
			this.mSetPos.setmHuOpType(MJHuOpType.PingHu);
		}
		return opType;
	}





	public boolean isTwoJin() {
		return isTwoJin;
	}

	public void setTwoJin(boolean isTwoJin) {
		this.isTwoJin = isTwoJin;
	}

	public List<HBYX_CalcEnum> gethCalcEnums() {
		return hCalcEnums;
	}

	public int getZhongPoint() {
		return zhongPoint;
	}
	
	public int getFaPoint() {
		return faPoint;
	}

	/**
	 * 痞子
	 */
	public boolean addPiZiPoint (int cardId) {
		int cardType = cardId/100;
		boolean isAddPiZiPoint = false;
		if (this.hRoom.isGameWF(HBYXMJWf.Hong)) {
			if (AbsMJSetCard.ZHONG == cardType) {
				this.zhongPoint +=1;
				isAddPiZiPoint = true;
			} else if (this.set.getMJSetCard().Jins().contains(cardType)) {
				isAddPiZiPoint = true;
			}
		} else if (this.hRoom.isGameWF(HBYXMJWf.Fa)) {
			if (AbsMJSetCard.ZHONG == cardType) {
				this.zhongPoint +=1;
				isAddPiZiPoint = true;
			} else if (AbsMJSetCard.FA == cardType) {
				this.faPoint +=1;
				isAddPiZiPoint = true;
			} else if (this.set.getMJSetCard().Jins().contains(cardType)) {
				isAddPiZiPoint = true;
			}
		}
		return isAddPiZiPoint;
	}
		

	public List<List<Integer>> getChiList() {
		return chiList;
	}

	public void setChiList(List<List<Integer>> chiList) {
		if (null == chiList)
			return;
		this.chiList = chiList;
	}
	
	
}
