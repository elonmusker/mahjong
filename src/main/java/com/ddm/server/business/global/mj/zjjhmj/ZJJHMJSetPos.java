package com.ddm.server.business.global.mj.zjjhmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.server.business.global.mjbase.MJCalcEnum.ZJJH_CalcEnum;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.ArrayList;
import java.util.List;

/**
 * 浙江金华麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class ZJJHMJSetPos extends AbsMJSetPos {
	public List<Integer> maCardList = new ArrayList<>(); // 扎码的牌
	private ZJJHMJCalcPosEnd qCalcPosEnd = new ZJJHMJCalcPosEnd();
	private List<ZJJH_CalcEnum> overlyingOpType = new ArrayList<ZJJH_CalcEnum>();
	private int overlying  = 0;
	@SuppressWarnings("unused")
	private ZJJHMJRoom<?> zRoom;
	@SuppressWarnings("rawtypes")
	public ZJJHMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new ZJJHMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.ZJJHMJ.value()));
		this.set = set;
		this.zRoom = (ZJJHMJRoom<?>) set.getRoom();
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
		List<OpType> opTypes = new ArrayList<OpType>();
		cleanOverlying();
		opTypes = checkMiddle(0);

		if (this.set.getMJSetCard().getRandomCard().getSize() <= 34) {
			if (opTypes.size() > 0) {
				this.overlyingOpType.add(ZJJH_CalcEnum.HDLY);
				this.overlying +=1;

			}
		} 
		
		if (opTypes.size() > 0) {
			this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
		}
		
		
		if(this.mSetPos.getPosId() == this.set.getDPos() && this.mSetPos.sizeOutCardIDs() == 0) {
			if(opTypes.size() > 0) {
				this.overlyingOpType.add(ZJJH_CalcEnum.TianHu);
				this.overlying +=1;
			}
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

	//1、最底层 (1,2,3)
	/**
	 * 检查底层胡
	 * 碰碰胡，七对，完美七对，十三不可靠，乱风
	 * @return
	 */
	private List<OpType> checkBottom (int cardType) {
		List<OpType> opTypes = new ArrayList<OpType>();
		if (checkOpType(cardType, OpType.SC_Ke)) {
			this.overlying += 6;
			overlyingOpType.add(ZJJH_CalcEnum.Cai_Gui3);
			overlyingOpType.add(ZJJH_CalcEnum.SC_Ke);
			opTypes.add(OpType.SC_Ke);
			
		} else if (checkOpType(cardType, OpType.CS_Tou)) {
			this.overlying += 5;
			overlyingOpType.add(ZJJH_CalcEnum.Cai_Gui2);
			overlyingOpType.add(ZJJH_CalcEnum.CS_Tou);
			
			opTypes.add(OpType.CS_Tou);

		} else if (checkOpType(cardType, OpType.LuanFeng)) {	
			overlyingOpType.add(ZJJH_CalcEnum.LuanFeng);
			ReturnHuEnum(3,true);	
			opTypes.add(OpType.LuanFeng);

		} else if (checkOpType(cardType, OpType.HHDDHu)) {
			overlyingOpType.add(ZJJH_CalcEnum.HHDDHu);

			ReturnHuEnum(2,false);	

			opTypes.add(OpType.DDHu);

		} else if (checkOpType(cardType, OpType.DaDuiPeng)) {
			overlyingOpType.add(ZJJH_CalcEnum.DaDuiPeng);
			ReturnHuEnum(1,false);	
			opTypes.add(OpType.DaDuiPeng);

		} else if (checkOpType(cardType, OpType.DDHu)) {
			overlyingOpType.add(ZJJH_CalcEnum.DDHu);

			ReturnHuEnum(1,false);	
			opTypes.add(OpType.DDHu);

		} else if (checkOpType(cardType, OpType.SSBK)) {
			overlyingOpType.add(ZJJH_CalcEnum.SSBK);

			//平胡
			opTypes.add(OpType.SSBK);

		} else if (checkOpType(cardType, OpType.SSBK_Qing)) {
			overlyingOpType.add(ZJJH_CalcEnum.SSBK_Qing);
			ReturnHuEnum(1,false);		
			opTypes.add(OpType.SSBK_Qing);

		} else if (checkOpType(cardType, OpType.Hu)) {
			overlyingOpType.add(ZJJH_CalcEnum.Hu);
			opTypes.add(OpType.Hu);

		}
		return opTypes;
	}
	
	

	
	
	
	
	
	/**
	 * 中间层胡
	 * 敲响
	 * @return
	 */
	private List<OpType> checkMiddle (int cardType) {
		List<OpType> opTypes = new ArrayList<OpType>();
		ZJJHMJSetOp zSetOp = (ZJJHMJSetOp) this.mSetOp;
		if (zSetOp.isGangHua()) {
			opTypes = checkQiaoXiang(cardType);
			if (opTypes.size() > 0) {
				if (this.overlyingOpType.contains(ZJJH_CalcEnum.QiaoXiang)) {
					this.overlyingOpType.add(ZJJH_CalcEnum.GangBao);
					overlying += 2;

				} else {
					overlying += 1;
					this.overlyingOpType.add(ZJJH_CalcEnum.GSKH);

				}
			}
		} else {
			opTypes = checkQiaoXiang(cardType);
		}
		return opTypes;
	}
	
	/**
	 * 检查敲响
	 * @param cardType
	 * @return
	 */
	private List<OpType> checkQiaoXiang(int cardType) {
		List<OpType> opTypes = null;
		//检查是否敲响
		if (checkOpType(cardType, OpType.DanYou)) {
			//检查是否 敲响 和 全求人爆头
			if (mSetPos.sizePrivateCard() == 1) {
				opTypes = checkQYS(cardType);
				if (opTypes.size() > 0) {
					overlyingOpType.add(ZJJH_CalcEnum.QiaoXiang);
					overlyingOpType.add(ZJJH_CalcEnum.QQR);
					if (opTypes.contains(OpType.Hu)) {
						ReturnHuEnum(3,false);
						System.out.println(OpType.DanYou +"QQR:"+overlying);

					} else {
						RHuEnum(2,false);
						System.out.println(OpType.DanYou +"DanDiao:"+overlying);

					}
				}
			} else {
				//检查是否有 完美七对
				opTypes = checkQYS(cardType);
				if (opTypes.size() > 0) {
					overlyingOpType.add(ZJJH_CalcEnum.QiaoXiang);
					if (overlyingOpType.contains(ZJJH_CalcEnum.HHDDHu)) {
						RHuEnum(3,false);
						System.out.println(OpType.HHDDHu +"QiaoXiang:"+overlying);

					} else {
						RHuEnum(1,false);
						System.out.println(OpType.DanYou +":"+overlying);

					}
				}
			}
		} else {
			//不是敲响类型的牌
			opTypes = checkQYS(cardType);
		}
		return opTypes;
	}

	
	
	/**
	 * 检查是否清一色牌型
	 * @param cardType
	 * @return
	 */
	private List<OpType> checkQYS(int cardType) {
		List<OpType> bottoms = null;
		//叠加清一色
		if (checkOpType(cardType, OpType.QingYiSe)) {
			//检查底层
			bottoms = checkBottom(cardType);
			if (bottoms.size() > 0) {
				overlyingOpType.add(ZJJH_CalcEnum.QingYiSe);
				//如果最底层 只有 普通胡 算普通清一色
				if (overlyingOpType.contains(ZJJH_CalcEnum.Hu)) {
					ReturnHuEnum(1,false);
				} else {
					//胡牌基础上叠加清一色
					RHuEnum(1,false);

				}
			}
		} else {
			//不是清一色牌型
			bottoms = checkBottom(cardType);
		}
		return bottoms;
	}

	private void ReturnHuEnum (int point,boolean isJin) {
		if(ReturnHuEnum.Not.equals(mSetPos.getOpType()))
			return ;
		if (ReturnHuEnum.Not_Jin.equals(mSetPos.getOpType())) {
			if (isJin) {
				this.overlying +=(point);
				overlyingOpType.add(ZJJH_CalcEnum.Not_Jin);
			} else {
				this.overlying +=(point+1);
			}
		} else if (ReturnHuEnum.Cai_Gui1.equals(mSetPos.getOpType())) {
			overlyingOpType.add(ZJJH_CalcEnum.Cai_Gui1);
			this.overlying +=(point+1);
		} else if (ReturnHuEnum.Cai_Gui2.equals(mSetPos.getOpType())) {
			overlyingOpType.add(ZJJH_CalcEnum.Cai_Gui2);
			this.overlying +=(point+2);
		} else if (ReturnHuEnum.Cai_Gui3.equals(mSetPos.getOpType())) {
			overlyingOpType.add(ZJJH_CalcEnum.Cai_Gui3);
			this.overlying +=(point+3);
		} else if (ReturnHuEnum.Normal.equals(mSetPos.getOpType())) {
			this.overlying +=(point);
		}
	}

	private void RHuEnum (int point,boolean isJin) {
		if(ReturnHuEnum.Not.equals(mSetPos.getOpType()))
			return ;
		if (ReturnHuEnum.Not_Jin.equals(mSetPos.getOpType())) {
			if (isJin) {
				this.overlying +=(point);
			} else {
				this.overlying +=(point+1);
			}
		} else  {
			this.overlying +=(point);
		}
	}

	
	@Override
	public BaseMJRoom_PosEnd<ZJJHMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<ZJJHMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<ZJJHMJCalcPosEnd>();

		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_ZJJHMJ, GameType.ZJJHMJ);
		ret.point = this.mSetPos.getEndPoint(); // 本局积分变更
		ret.endPoint = this.qCalcPosEnd;
		for (MJCard card : this.mSetPos.getPrivateCard())
			ret.shouCard.add(card.cardID); // 手牌，公开， 如果个数是3n+2,则独立显示手牌
		ret.handCard = this.mSetPos.getHandCard() == null ? 0 : this.mSetPos.getHandCard().cardID;
		ret.publicCardList = this.mSetPos.getPublicCardList();
		ret.huaList = this.mSetPos.getHuaList();
		mSetPos.pidPointEnd();
		ZJJHMJRoom<?> xRoom = (ZJJHMJRoom<?>) set.getRoom();
		if (xRoom.isYiKao()) {
			if (this.mSetPos.pidSumPointEnd() <= 0)
				xRoom.SetcurSetID(xRoom.getCount());
		}
		calcResults();
		return ret;
	}


	public List<ZJJH_CalcEnum> getOverlyingOpType() {
		return overlyingOpType;
	}
	
	public int getOverlying() {
		return overlying;
	}


	@Override
	public OpType checkPingHu(int cardID) {
		OpType opType = OpType.Not;	
		
		List<OpType> opTypes = new ArrayList<OpType>();
		cleanOverlying();
		opTypes = checkMiddle(cardID);
		if (opTypes.size() > 0) {
			opType = opTypes.get(0);
		}

		if (!OpType.Not.equals(opType)) {
			ZJJHMJSetPosMgr mPosMgr = (ZJJHMJSetPosMgr) this.set.getSetPosMgr();
			if (mPosMgr.checkDiHu()) {
				opType = OpType.DiHu;
				this.overlying +=1;
				this.overlyingOpType.add(ZJJH_CalcEnum.DiHu);
			} 
			this.mSetPos.setmHuOpType(MJHuOpType.PingHu);
		}
		return opType;
	}
	private void cleanOverlying ( ) {
		this.overlyingOpType.clear();
		this.overlying = 0;
	}

	
	public void addOverlying (ZJJH_CalcEnum zEnum,int overlyingInt) {
		this.overlyingOpType.add(zEnum);
		this.overlying += overlyingInt;
	}
	
}
