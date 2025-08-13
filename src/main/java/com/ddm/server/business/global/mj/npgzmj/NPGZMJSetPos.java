package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpAType;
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
 * 南平光泽麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class NPGZMJSetPos extends AbsMJSetPos {
	private NPGZMJCalcPosEnd qCalcPosEnd;
	private NPGZMJRoomSet nRoomSet;
	@SuppressWarnings("rawtypes")
	public NPGZMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new NPGZMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.NPGZMJ.value()));
		this.qCalcPosEnd = (NPGZMJCalcPosEnd) setCalcPosEnd(new NPGZMJCalcPosEnd());
		this.set = set;
		this.nRoomSet = (NPGZMJRoomSet) this.set;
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

	public void calcYaPosPoint () {
		this.qCalcPosEnd.yaZhong(this.nRoomSet,this.mSetPos);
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
		this.mSetPos.cleanOpType();
		List<OpType> opTypes = new ArrayList<OpType>();
		if (checkOpType(0, OpType.Check_QYS)) {
			if (checkOpType(0, OpType.DaSanYuan)) {
				this.mSetPos.setOpType(OpAType.DaSanYuan);
			} else if (checkOpType(0, OpType.DanDiao)) {
				this.mSetPos.setOpType(OpAType.DanDiao);
			} else if (checkOpType(0, OpType.QYS_HHDDHu)) {
				this.mSetPos.setOpType(OpAType.QYS_HHDDHu);
			} 
			if (this.mSetPos.getOpType() != OpAType.Not)
				opTypes.add(OpType.QingYiSe);
		} 
		if (opTypes.size() <= 0) {
			if (checkOpType(0, OpType.DaSanYuan)) {
				this.mSetPos.setOpType(OpAType.DaSanYuan);
				opTypes.add(OpType.DaSanYuan);
			} else if (checkOpType(0, OpType.QYS_DDHu)) {
				this.mSetPos.setOpType(OpAType.QYS_DDHu);
				opTypes.add(OpType.QingYiSe);
			} else if (checkOpType(0, OpType.Check_QYS) && checkOpType(0, OpType.DaDuiPeng)) {
				this.mSetPos.setOpType(OpAType.QYS_DaDuiPeng);
				opTypes.add(OpType.QingYiSe);
			} else if (checkOpType(0, OpType.DanDiao)) {
				this.mSetPos.setOpType(OpAType.DanDiao);
				opTypes.add(OpType.DanDiao);
			} else if (checkOpType(0, OpType.HHDDHu)) {
				this.mSetPos.setOpType(OpAType.HHDDHu);
				opTypes.add(OpType.DDHu);
			} else if (checkOpType(0,OpType.QingYiSe)) {
				this.mSetPos.setOpType(OpAType.QingYiSe);
				opTypes.add(OpType.QingYiSe);
			} else if (checkOpType(0,OpType.DDHu)) {
				this.mSetPos.setOpType(OpAType.DDHu);
				opTypes.add(OpType.DDHu);
			} else if (checkOpType(0,OpType.DaDuiPeng)) {
				this.mSetPos.setOpType(OpAType.DaDuiPeng);
				opTypes.add(OpType.DaDuiPeng);
			} else if (checkOpType(0, OpType.Hu)) {
				this.mSetPos.setOpType(OpAType.Hu);
				opTypes.add(OpType.Hu);
			}
		}
		if (opTypes.size() > 0) {
			this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);	
		}
		
		
		if(this.mSetPos.getPosId() == this.set.getDPos() && this.mSetPos.sizeOutCardIDs() == 0) {
			opTypes.add(OpType.Out);
		} else {
			if (checkOpType(0, OpType.Ting))
				opTypes.add(OpType.Ting);
			if (checkOpType(0, OpType.AnGang))
				opTypes.add(OpType.AnGang);
			if (checkOpType(0, OpType.Gang))
				opTypes.add(OpType.Gang);
			opTypes.add(OpType.Out);
		}
		
		return opTypes;
	}

	@Override
	public BaseMJRoom_PosEnd<NPGZMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<NPGZMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<NPGZMJCalcPosEnd>();
		this.qCalcPosEnd.calcPosPoint(this.mSetPos);
		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_NPGZMJ, GameType.NPGZMJ);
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
		this.mSetPos.cleanOpType();
		if (checkOpType(cardID, OpType.Check_QYS)) {
			if (checkOpType(cardID, OpType.DaSanYuan)) {
				this.mSetPos.setOpType(OpAType.QYS_DaSanYuan);
			} else if (checkOpType(cardID, OpType.DanDiao)) {
				this.mSetPos.setOpType(OpAType.QYS_DanDiao);
			} else if (checkOpType(cardID, OpType.QYS_HHDDHu)) {
				this.mSetPos.setOpType(OpAType.QYS_HHDDHu);
			} 
			if (this.mSetPos.getOpType() != OpAType.Not)
				opType = (OpType.QingYiSe);
		} 
		
		if (OpType.Not.equals(opType)) {
			if (checkOpType(cardID, OpType.DaSanYuan)) {
				this.mSetPos.setOpType(OpAType.DaSanYuan);
				opType = (OpType.DaSanYuan);
			} else if (checkOpType(cardID, OpType.QYS_DDHu)) {
				this.mSetPos.setOpType(OpAType.QYS_DDHu);
				opType = (OpType.QingYiSe);
			} else if (checkOpType(cardID, OpType.Check_QYS) && checkOpType(cardID, OpType.DaDuiPeng)) {
				this.mSetPos.setOpType(OpAType.QYS_DaDuiPeng);
				opType = (OpType.QingYiSe);
			} else if (checkOpType(cardID, OpType.DanDiao)) {
				this.mSetPos.setOpType(OpAType.DanDiao);
				opType = (OpType.DanDiao);
			} else if (checkOpType(cardID, OpType.HHDDHu)) {
				this.mSetPos.setOpType(OpAType.HHDDHu);
				opType = (OpType.DDHu);
			} else if (checkOpType(cardID,OpType.QingYiSe)) {
				this.mSetPos.setOpType(OpAType.QingYiSe);
				opType = (OpType.QingYiSe);
			} else if (checkOpType(cardID,OpType.DDHu)) {
				this.mSetPos.setOpType(OpAType.DDHu);
				opType = (OpType.DDHu);
			} else if (checkOpType(cardID,OpType.DaDuiPeng)) {
				this.mSetPos.setOpType(OpAType.DaDuiPeng);
				opType = (OpType.DaDuiPeng);
			} 	
		}
		
		if (!OpType.Not.equals(opType)) {
			NPGZMJSetPosMgr mPosMgr = (NPGZMJSetPosMgr) this.set.getSetPosMgr();
			if (mPosMgr.checkDiHu()) {
				opType = OpType.DiHu;
			} 
			this.mSetPos.setmHuOpType(MJHuOpType.PingHu);
			
		}
		return opType;
	}

	
}
