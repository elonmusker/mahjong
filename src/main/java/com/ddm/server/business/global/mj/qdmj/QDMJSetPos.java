package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.common.cenum.mj.MJOpEnum.MJ_Ting;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.qdmj.SQDMJ_PosOpCardEx;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJRoundPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 青岛麻将 每一局每个位置信息
 * 
 * @author Huaxing
 *
 */

public class QDMJSetPos extends AbsMJSetPos {
	private QDMJCalcPosEnd qCalcPosEnd;
	private ReturnHuEnum returnHuEnum = ReturnHuEnum.Not;
	private int outCardJinSize = 0;
//	private HashMap<Integer, ReturnHuEnum> huEnumMap = new HashMap<>();
	private QDMJRoomSet nRoomSet;
//	private List<HBYX_CalcEnum> hCalcEnums = new ArrayList<HBYX_CalcEnum>();
//	private boolean isTwoJin = false;
	private QDMJRoom<?> hRoom;
	
	private ArrayList<OpType> m_HuOpTypeList = new ArrayList<>();
	
	private boolean isKouTing = false;

//	// 听金牌数量
//	private int tingJin_CardNum = 0;
//	// 听金牌时打出金的数量
//	private int tingJin_CardOutNum = 0;
	
	private ArrayList<Integer> m_LouHuList = new ArrayList<>();

	@SuppressWarnings("rawtypes")
	public QDMJSetPos(int posID, RoomPos roomPos, AbsMJSetRoom set) {
		setmSetOp(new QDMJSetOp());
		setmSetPos(new MJSetPos(posID, roomPos, set, MJ_Ting.Ting_QDMJ.value()));
		this.qCalcPosEnd = (QDMJCalcPosEnd) setCalcPosEnd(new QDMJCalcPosEnd(this.mSetPos));
		this.set = set;
		this.nRoomSet = (QDMJRoomSet) this.set;
		this.hRoom = (QDMJRoom<?>) this.set.getRoom();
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
		boolean isDo = mSetOp.doOpType(this.getmSetPos(), cardID, opType);
		return isDo;
	}

	@Override
	public boolean checkOpType(int cardID, OpType opType) {
		return mSetOp.checkOpType(this.getmSetPos(), cardID, opType);
	}

	/**
	 * 每次拿到牌的检查
	 * */
	@Override
	public List<OpType> recieveOpTypes() {
		cleanOpCardType();
		this.m_HuOpTypeList.clear();
		List<OpType> opTypes = new ArrayList<OpType>();
		if (checkOpType(0, OpType.DDHu)) {
			if (checkOpType(0, OpType.QYS_HHDDHu)) {
				addHuOpType(OpType.QYS_HHDDHu);
			} else if (checkOpType(0, OpType.HHDDHu)) {
				addHuOpType(OpType.HHDDHu);
			}else{
				addHuOpType(OpType.DDHu);
			}
			opTypes.add(OpType.DDHu);
		} 
		if (checkOpType(0, OpType.SiJinDao)) {
			opTypes.add(OpType.SiJinDao);
			addHuOpType(OpType.SiJinDao);
		}
		
		if(checkOpType(0,OpType.DaDuiPeng)){
			opTypes.add(OpType.DaDuiPeng);
			addHuOpType(OpType.DaDuiPeng);
		}
		if(checkOpType(0,OpType.DanDiao)){
			opTypes.add(OpType.DanDiao);
			addHuOpType(OpType.DanDiao);
		}
		if(checkOpType(0,OpType.QingYiSe)){
			opTypes.add(OpType.QingYiSe);
			addHuOpType(OpType.QingYiSe);
		}
		if(checkOpType(0,OpType.HunYiSe)){
			opTypes.add(OpType.HunYiSe);
			addHuOpType(OpType.HunYiSe);
		}
		if(checkOpType(0,OpType.SanAnKe)){
			opTypes.add(OpType.SanAnKe);
			addHuOpType(OpType.SanAnKe);
		}

		
		if(checkOpType(0,OpType.QingLong)){
			opTypes.add(OpType.QingLong);
			addHuOpType(OpType.QingLong);
		}
		
		if (checkOpType(0, OpType.Hu)) {
			opTypes.add(OpType.Hu);
			addHuOpType(OpType.Hu);
		} 
		QDMJSetPosMgr mPosMgr = (QDMJSetPosMgr) this.set.getSetPosMgr();

		
		if (opTypes.size() > 0) {
			// 检查 天胡
			if (this.set.isAtFirstHu()) {
				opTypes.add(OpType.TianHu); 
				addHuOpType(OpType.TianHu);
				
			}
			
			// 检查 地胡
			if (mPosMgr.checkDiHu(mSetPos.getPosId())) {
				opTypes.add(OpType.DiHu);
				addHuOpType(OpType.DiHu);
			} 
			
			QDMJSetOp hSetOp = (QDMJSetOp) this.mSetOp;
			
			if(checkOpType(0,OpType.BuQiuR)){
				opTypes.add(OpType.BuQiuR);
				addHuOpType(OpType.BuQiuR);
			}
			if (this.nRoomSet.isHaiDi()) {
				opTypes.add(OpType.HaiDiLao);
				addHuOpType(OpType.HaiDiLao);
			}
			if (hSetOp.isGangHua()) {
				opTypes.add(OpType.GSKH);
				addHuOpType(OpType.GSKH);
			}
			this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
			
		}
		
		
		
		if (!nRoomSet.isHaiDi()) {
			
			if (!isKouTing()) {
				if (!this.nRoomSet.isHaiDi()) {
					if (checkOpType(0, OpType.AnGang))
						opTypes.add(OpType.AnGang);
					if (checkOpType(0, OpType.Gang))
						opTypes.add(OpType.Gang);
				}
				opTypes.add(OpType.Out);
			}else if(isKouTing()  ){
				if (! this.mSetPos.jinTypes().contains(this.mSetPos.getHandCard().type)) {
					opTypes.add(OpType.Out);
				}
			}
			
			///
			
			if (checkOpType(0, OpType.Ting)) {
				opTypes.add(OpType.Ting);
			}
			
			if(checkOpType(0, OpType.NiuPai)){
				opTypes.add(OpType.NiuPai);
			}
		}

		return opTypes;
	}

	@Override
	public BaseMJRoom_PosEnd<QDMJCalcPosEnd> calcPosEnd() {
		BaseMJRoom_PosEnd<QDMJCalcPosEnd> ret = new BaseMJRoom_PosEnd<QDMJCalcPosEnd>();
		
		ret.pos = this.mSetPos.getPosId(); // 位置
		ret.huType = this.mSetPos.getHuType(); // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		this.mSetPos.goldEnd(true, ItemFlow.CreateRoom_QDMJ, GameType.QDMJ);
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
		this.m_HuOpTypeList.clear();

		if (checkOpType(cardID, OpType.DDHu)) {
			if (checkOpType(cardID, OpType.QYS_HHDDHu)) {
				addHuOpType(OpType.QYS_HHDDHu);
			} else if (checkOpType(cardID, OpType.HHDDHu)) {
				addHuOpType(OpType.HHDDHu);
			}else{
				addHuOpType(OpType.DDHu);
			}
			opType = OpType.DDHu;
		} 
		if (checkOpType(cardID, OpType.SiJinDao)) {
			opType =  OpType.SiJinDao;
			addHuOpType(OpType.SiJinDao);
		}
		
		if(checkOpType(cardID,OpType.DaDuiPeng)){
			opType =  OpType.DaDuiPeng;
			addHuOpType(OpType.DaDuiPeng);
		}
		if(checkOpType(cardID,OpType.DanDiao)){
			opType =  OpType.DanDiao;
			addHuOpType(OpType.DanDiao);
		}
		if(checkOpType(cardID,OpType.QingYiSe)){
			opType = OpType.QingYiSe;
			addHuOpType(OpType.QingYiSe);
		}
		if(checkOpType(cardID,OpType.HunYiSe)){
			opType = OpType.HunYiSe;
			addHuOpType(OpType.HunYiSe);
		}
		if(checkOpType(cardID,OpType.SanAnKe)){
			opType = OpType.SanAnKe;
			addHuOpType(OpType.SanAnKe);
		}

		if(checkOpType(cardID,OpType.QingLong)){
			opType = OpType.QingLong;
			addHuOpType(OpType.QingLong);
		}
		
		if (checkOpType(cardID, OpType.Hu)) {
			opType = OpType.PingHu;
			addHuOpType(OpType.PingHu);
		} 

		if (!OpType.Not.equals(opType)) {
			
			

			// 检查 天胡
			if (this.set.isAtFirstHu()) {
				if(checkOpType(0,OpType.BuQiuR)){
					opType =  OpType.BuQiuR;
					addHuOpType(OpType.BuQiuR);
				}
				
				opType = OpType.TianHu; 
				addHuOpType(OpType.TianHu);
				this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
				return opType;
			}
			QDMJSetPosMgr mPosMgr = (QDMJSetPosMgr) this.set.getSetPosMgr();
			
			
			if (this.nRoomSet.isHaiDi()) {
				if(checkOpType(0,OpType.BuQiuR)){
					opType =  OpType.BuQiuR;
					addHuOpType(OpType.BuQiuR);
				}
				
				opType = OpType.HaiDiLao;
				addHuOpType(OpType.HaiDiLao);
				this.mSetPos.setmHuOpType(MJHuOpType.ZiMo);
				return opType;
			}
			
			// 检查 地胡
			if (mPosMgr.checkDiHu(mSetPos.getPosId())) {
				opType = OpType.DiHu;
				addHuOpType(OpType.DiHu);
			} 
			
			int cardType = cardID /100;
			if (isOpCardType(cardType)) {
				return OpType.Not;
			}
			setOpCardType(cardType);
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
	 * 设置 胡的动作
	 */
	public void setOpCardType(int cardType) {
//		this.huEnumMap.put(cardType, this.returnHuEnum);
	}

	/**
	 * 清空胡的动作
	 */
	public void cleanOpHu () {
//		this.huEnumMap.clear();
		getmSetPos().cleanOpCardType();
	}

	
//	/**
//	 * 设置听得金牌数量
//	 * @param tingJin_CardNum
//	 */
//	public void setTingJinCardNum(int tingJin_CardNum) {
//		this.tingJin_CardNum = tingJin_CardNum;
//	}
//
//	
//	/**
//	 * 听金时是否打金
//	 * @param outCard
//	 */
//	public boolean isTingJinCardOut(int outCard) {
//		if (this.tingJin_CardOutNum >= this.tingJin_CardNum)
//			return false;
//		int cardType = outCard/100;
//		
//		// 如果牌类型 <= 0
//		if (cardType <= 0)
//			return false;
//		// 检查是否金牌类型。
//		if (this.set.getMJSetCard().getJin().type == cardType) {
//			this.tingJin_CardOutNum++;
//			return true;
//		} else {
//			return false;
//		}
//		
//	}
	
	
	/**
	 * 检测扭
	 * */
	private static ArrayList<List<Integer>> NIU_LIST = new ArrayList<List<Integer>>();
	static {
		NIU_LIST.add(Arrays.asList(41,42,43,44));
		NIU_LIST.add(Arrays.asList(45,46,47));
		NIU_LIST.add( Arrays.asList(41,42,21));
	}
	
	
	public  boolean check_niu(ArrayList<Integer> cardList) {
		ArrayList<Integer> laiziList = new ArrayList<>();
		ArrayList<Integer> tempList = new ArrayList<>();
		for (Integer integer : cardList) {
			if (isJinCard(integer) ) {
				laiziList.add(integer);
			} else {
				tempList.add(integer/100);
			}
		}
		
		if(laiziList.size() == cardList.size()) return true;
		
		if(tempList.size() <= 0) return false;
		
		
		for (List<Integer> list: NIU_LIST) {
			ArrayList<Integer> temp =  new ArrayList<>(list);
			if (!temp.contains(tempList.get(0))) {
				continue;
			}
			if (cardList.size() != temp.size()) {
				continue;
			}

			temp.removeAll(tempList);
			if (temp.size() == laiziList.size()) {
				return true;
			}
		}


		return false;
	}
	
//	/**
//	 * 是否所有的拍都是金
//	 * */
//	public boolean isAllJinCard(ArrayList<Integer> list) {
//		for (Integer integer : list) {
//			if (!getmSetPos().jinTypes().contains(integer)) {
//				return false;
//			}
//		}
//		return true;
//	}
	
	/**
	 * 是否是金牌
	 * */
	public boolean isJinCard(Integer integer) {
		MJCard mjCard = new MJCard(integer);
		if (mjCard == null || getmSetPos().jinTypes() == null)
			return false;
		if (getmSetPos().jinTypes().size() <= 0)
			return false;
		if (getmSetPos().jinTypes().contains(mjCard.type)) {
			return true;
		}
		return false;
	}
	
	/**
	 * 扭操作
	 * */
	public boolean do_niu(ArrayList<Integer> cardList) {
		if (!check_niu(cardList)) {
			return false;
		}
		ArrayList<Integer> tempList = new ArrayList<>();
		tempList.add(OpType.NiuPai.value());
		tempList.add(getmSetPos().getPosId());
		tempList.add(getmSetPos().getMJSetRoom().getLastOutCard());
		tempList.addAll(cardList);
		getmSetPos().addPublicCard(tempList);
		ArrayList<MJCard> mjCards = new ArrayList<>();
		for(Integer integer: cardList){
			MJCard mjCard = new MJCard(integer);
			if(null != mjCard)
				mjCards.add(mjCard);
		}
		
		getmSetPos().addPrivateCard(getmSetPos().getHandCard());
		getmSetPos().cleanHandCard();
		getmSetPos().removeAllPrivateCard(mjCards);
		
		
				
		if(!check_DongNanXiBei()){
			getmSetPos().privateMoveHandCard();
		}
		
		
		AbsMJRoundPos pos =  this.set.getCurRound().getOpPosData();
		pos.setOpType(OpType.NiuPai, HuType.NotHu);
		
		pos.exeCardAction(OpType.NiuPai);
		pos.tryEndRound(false);
		
		int opPos = this.getmSetPos().getPosId();
		BaseMJSet_Pos posInfoTingCard = null;
		BaseMJSet_Pos posInfoOther = set.getMJSetPos(opPos).getNotify(false);
		BaseMJSet_Pos posInfoSelf = set.getMJSetPos(opPos).getNotify(true);
		this.set.getRoomPlayBack().playBack2Pos(
				opPos,
				SQDMJ_PosOpCardEx.make(hRoom.getRoomID(), opPos,
						posInfoSelf, OpType.NiuPai, cardList, false),
				set.getSetPosMgr().getAllPlayBackNotify());
		for (int i = 0; i < this.hRoom.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			posInfoTingCard = this.getNotify(i);
			if (null == posInfoTingCard) {
				posInfoTingCard = posInfoOther;
			}				
			hRoom.notify2Pos(i, SQDMJ_PosOpCardEx.make(hRoom.getRoomID(),
					opPos, posInfoTingCard, OpType.NiuPai, cardList, false));
		}
		return true;
	}

	/**
	 * @return m_HuOpTypeList
	 */
	public ArrayList<OpType> getHuOpTypeList() {
		return m_HuOpTypeList;
	}
	
	/**
	 * 添加胡的类型
	 * */
	public void  addHuOpType(OpType opType) {
		if (!m_HuOpTypeList.contains(opType)) {
			m_HuOpTypeList.add(opType);
		}
	}

	/**
	 * @return isKouTing
	 */
	public boolean isKouTing() {
		return isKouTing;
	}

	/**
	 * @param isKouTing 要设置的 isKouTing
	 */
	public void setKouTing(boolean isKouTing) {
		this.isKouTing = isKouTing;
	}
	
	/**
	 * 判断扭牌是否是东南西北
	 * */
	public boolean check_DongNanXiBei() {
		List<Integer> tempList = getmSetPos().getPublicCardList().get(getmSetPos().sizePublicCardList() - 1);
		if (tempList.get(0) == OpType.NiuPai.value() && tempList.size() == 7) {
			return true;
		}
		return false;
	}

	/**
	 * @return m_LouHuList
	 */
	public ArrayList<Integer> getLouHuList() {
		return m_LouHuList;
	}

	/**
	 * @param m_LouHuList 要设置的 m_LouHuList
	 */
	public void addLouHuCard(int card) {
		if (!this.m_LouHuList.contains(card/100)) {
			this.m_LouHuList.add(card/100);
		}
	}	
}
