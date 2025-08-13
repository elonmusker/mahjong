package com.ddm.server.business.global.mj.xmmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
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
 * 厦门麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class XMMJSetPos extends AbsMJSetPos {
	public List<Integer> maCardList = new ArrayList<>(); // 扎码的牌
	private XMMJCalcPosEnd qCalcPosEnd = new XMMJCalcPosEnd();
	
	
	
	
	@SuppressWarnings("rawtypes")
	public XMMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new XMMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.BaiBan.value()));
		this.set = set;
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
		cleanOpCardType();
		getmSetPos().cleanOpCardType();

		List<OpType> opTypes = new ArrayList<OpType>();
		boolean isHu = true;
		if (getmSetPos().isJinCard() == 2)
			isHu = false;
		
		if (checkOpType(0, OpType.SanYou)) {
			opTypes.add(OpType.SanYou);
		} else if (checkOpType(0, OpType.ShuangYou)) {
			opTypes.add(OpType.ShuangYou);
		} else if (checkOpType(0, OpType.DanYou)) {
			opTypes.add(OpType.DanYou);
		} else if (checkOpType(0, OpType.SanJinDao)) {
			opTypes.add(OpType.SanJinDao);			
		} else if (isHu && checkOpType(0, OpType.Hu)) {
			opTypes.add(OpType.Hu);
		} 
		
		if (opTypes.size() > 0) {
			this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
		}		
	
		XMMJSetPosMgr xPosMgr = (XMMJSetPosMgr) this.set.getSetPosMgr();
		if (xPosMgr.isAllYou()) {
			XMMJSetOp xSetOp = (XMMJSetOp) this.mSetOp;
			if (xSetOp.isYou()) {
				if (checkOpType(0, OpType.TingYouJin)) {
					opTypes.add(OpType.TingYouJin);
					opTypes.add(OpType.Out);
				}
			}
			return opTypes;
		}
		
		
		if (checkOpType(0, OpType.TingYouJin)) {
			opTypes.add(OpType.TingYouJin);
		} else {
			if (isHu && checkOpType(0, OpType.Ting))
				opTypes.add(OpType.Ting);
		}
			
		if (checkOpType(0, OpType.AnGang))
			opTypes.add(OpType.AnGang);
		if (checkOpType(0, OpType.Gang))
			opTypes.add(OpType.Gang);
		opTypes.add(OpType.Out);
		
		return opTypes;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public BaseMJRoom_PosEnd<XMMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<XMMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<XMMJCalcPosEnd>();

		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_XMMJ, GameType.XMMJ);
		ret.point = this.mSetPos.getEndPoint(); // 本局积分变更
		ret.endPoint = this.qCalcPosEnd;
		for (MJCard card : this.mSetPos.getPrivateCard())
			ret.shouCard.add(card.cardID); // 手牌，公开， 如果个数是3n+2,则独立显示手牌
		ret.handCard = this.mSetPos.getHandCard() == null ? 0 : this.mSetPos.getHandCard().cardID;
		ret.publicCardList = this.mSetPos.getPublicCardList();
		ret.huaList = this.mSetPos.getHuaList();
		mSetPos.pidPointEnd();
		
		
		XMMJRoom xRoom = (XMMJRoom) set.getRoom();
		if (xRoom.isYiKao()) {
			if (this.mSetPos.pidSumPointEnd() <= 0)
				xRoom.SetcurSetID(100);
		}

		
		
		calcResults();
		return ret;
	}

	





	@Override
	public OpType checkPingHu(int cardID) {
		OpType opType = OpType.Not;	
		

		
		int jinNum = this.mSetPos.isJinCard();
	
		if (jinNum>0)
			return opType;			
		if (jinNum == 2)
			return opType;	
		
		if (checkOpType(cardID,OpType.Hu)) {
			opType = OpType.PingHu;
		}
		if (!OpType.Not.equals(opType)) {
			int cardType = cardID /100;
			if (isOpCardType(cardType)) {
				return  OpType.Not;
			}
			setOpCardType(cardType);
			this.mSetPos.setmHuOpType(MJHuOpType.PingHu);
		
		}
		return opType;
	}




}
