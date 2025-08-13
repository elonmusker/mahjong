package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerValueType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_CARD_TYPE;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_ROBCLOSE_STATUS;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;
import com.ddm.common.proto.c2s.iclass.pdk.CPDK_OpCard;
import com.ddm.common.proto.c2s.iclass.pdk.SPDK_OpCard;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;

import java.util.ArrayList;

/**
 * 跑得快一局游戏逻辑
 * 
 * @author zaf
 *
 */

public class PDKRoomSetSound {

	public PDKRoom<?> room = null;
	public PDKRoomSet set = null;
	private int m_OpPos = 0 ; //当前操作位置
	private int m_lastOpPos = 0;//最后一次操作位置
	private int m_lastOpPosBack = 0;//最后一次操作位置
	private int m_opCardType = PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value();  //PDK_CARD_TYPE 操作类型及牌的类型
	private int m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value();  //PDK_CARD_TYPE 操作类型及牌的类型
	private ArrayList<Byte> m_cardList = new ArrayList<Byte>();
	private boolean m_bTurnEnd = false;
	private boolean m_bSetEnd = false;
	
	private static final int INTERVAL = 60000;//时间间隔
	private static final int AVAULE = 0x0E;//a的值
	
	public PDKRoomSetSound( PDKRoomSet set) {
		this.set = set;
		this.room = set.room;
		m_lastOpPosBack = this.m_lastOpPos =  this.m_OpPos = set.getOpPos();
	}
	
	/**
	 *  尝试开始回合, 如果失败，则set结束
	 * @return
	 */
	public boolean tryStartRound() {

		return true;
	}
	
	public boolean update(int sec){
		if(m_bTurnEnd) return true;
		if(m_bSetEnd) return true;
		if(CommTime.nowMS() - this.set.startMS > INTERVAL){
			this.roomTrusteeship(m_OpPos);
		}
		return false;
	}
	
	/**
	 * 托管
	 * @param pos
	 */
	@SuppressWarnings("unchecked")
	public void roomTrusteeship(int pos) {
		if(this.room.getPrizeType() != PrizeType.Gold)
			return;
		
		if(m_bSetEnd) return;
		
		
		if(this.m_OpPos != pos){
			return;
		}
		
		if(CommTime.nowMS()  - this.set.startMS <= 3000 ){
			return;
		}
		
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(pos);
		
		if(roomPos.getPrivateCards().size() <= 0){
			this.checkEndSet(pos);
			return;
		}
		
		ArrayList<Byte> tempCard = (ArrayList<Byte>) roomPos.privateCards.clone();
		tempCard.sort(BasePockerLogic.sorter);
		
		ArrayList<Byte> outList = new ArrayList<Byte>();
		int daiNum = 0;
		
//		if (!roomPos.isRobot() ) {
			if (CommTime.nowMS()  - this.set.startMS > INTERVAL ) {
				int opCardType  = PDK_CARD_TYPE.PDK_CARD_TYPE_BUCHU.value();
				if(m_opCardType == PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value()){
					daiNum = this.getNomarlTypeCard(pos, outList, tempCard);
					if (outList.size() > 0) {
						opCardType = m_opCardTypeBackUp;
					}
				}
				
				this.onOpCard(null, CPDK_OpCard.make(this.room.getRoomID(), pos, opCardType, outList, daiNum));
//				if (!flag) {
//					CommLogD.error("oomTrusteeship is not robot roomID =  "+ this.room.getRoomID() +",posCardList = " + tempCard.toString() +", m_opCardType"+ m_opCardType + ", m_cardList=" + m_cardList.toString());
//				}
				return;
			}
			
//		}
//		int daiNum = 0;
		int opCardType = m_opCardType;
		m_opCardTypeBackUp = m_opCardType;
		switch (PDK_CARD_TYPE.valueOf(m_opCardType)) {
		case PDK_CARD_TYPE_DUIZI:  			//对子
			{
				outList = this.getSameCard(tempCard, 2, 0, PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		case PDK_CARD_TYPE_3BUDAI:  		//3不带
			{
				outList = this.getSameCard(tempCard, 3, 0, PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case PDK_CARD_TYPE_3DAI1: 			//3带1
			{
				daiNum = 1;
				outList = this.getSameCard(tempCard, 3, 1, PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case PDK_CARD_TYPE_3DAI2:  			//3带2
			{
				daiNum = 2;
				outList = this.getSameCard(tempCard, 3, 2, PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case PDK_CARD_TYPE_4DAI1:  			//4带1
			{
				daiNum = 1;
				outList = this.getSameCard(tempCard, 4, 1, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case PDK_CARD_TYPE_4DAI2:  			//4带2
			{
				daiNum = 2;
				outList = this.getSameCard(tempCard, 4, 2, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case PDK_CARD_TYPE_4DAI3:  			//4带3
			{
				daiNum = 3;
				outList = this.getSameCard(tempCard, 4, 3, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case 	PDK_CARD_TYPE_ZHADAN:  			//炸弹
			{
				outList = this.getSameCard(tempCard, 4, 0, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case PDK_CARD_TYPE_SHUNZI:  		//顺子
			{
				outList = this.getShunZi(tempCard);
			}
			break;
		case 	PDK_CARD_TYPE_FEIJI3:  			//飞机
			{
				daiNum = PDKRoomSet.DEFAULTDAINUM;
				outList = this.getLianDui(tempCard, 3, daiNum, PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case 	PDK_CARD_TYPE_FEIJI4:  //飞机带翅膀
			{
				daiNum = PDKRoomSet.DEFAULTDAINUM+1;
				outList = this.getLianDui(tempCard, 4, daiNum, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case 	PDK_WANFA_LIANDUI:  //联队
			{
				outList = this.getLianDui(tempCard, 2, 0, PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		case 	PDK_WANFA_SINGLECARD:
			{
				if(m_cardList.size() <= 0){
					CommLogD.error("aaaaa");
				}
				outList = this.getSinglecard(tempCard, 1, m_cardList.size() > 0 ? m_cardList.get(0) : (byte) 0);
				if (null != outList && outList.size() > 0 && tempCard.size() > 0 ) {
					if (!this.checkNextIsOneCard(pos, outList.get(0))) {
						tempCard.sort(BasePockerLogic.sorter);
						outList.clear();
						if(tempCard.size() > 0) outList.add(tempCard.get(0));
					}
				}	
			}
			break;
		case PDK_CARD_TYPE_NOMARL:
			{
				daiNum = this.getNomarlTypeCard(pos,outList,  tempCard);
			}
			break;
		default:
			CommLogD.error("not find opTYpe ="+m_opCardType +","+ PDK_CARD_TYPE.valueOf(m_opCardType));
			break;
		}
		opCardType = m_opCardTypeBackUp;
		if (PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() != opCardType) {
			if ( null == outList || outList.size() <=0) {
				
				ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
				int count = BasePockerLogic.getSameCardByType(opOutList, tempCard, PockerValueType.POCKER_VALUE_TYPE_BOMB);
				
				if(count > 0){
					opCardType = PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value();
					outList.addAll(opOutList.get(0));
				}
			}
		}
		
		if (null == outList || outList.size() <= 0) {
			opCardType = PDK_CARD_TYPE.PDK_CARD_TYPE_BUCHU.value();
		}
	
//		CommLogD.info("roomTrusteeship roomID =  "+ this.room.getRoomID() +", pos = " + pos + ", opCardType = " + opCardType + ", outList = "+ outList.toString() + ", daiNum = " + daiNum);
		
		this.onOpCard(null, CPDK_OpCard.make(this.room.getRoomID(), pos, opCardType, outList, daiNum));
	}
	
	public boolean onOpCard(WebSocketRequest request, CPDK_OpCard opCard){
		if(opCard.pos != m_OpPos){
			if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error: not current pos op oppos: "+m_OpPos);
			return false;
		}
		
		if( PDK_CARD_TYPE.PDK_CARD_TYPE_BUCHU.value() == opCard.opCardType ){
			if( PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value() == this.m_opCardType &&  PDK_CARD_TYPE.PDK_CARD_TYPE_BUCHU.value() == opCard.opCardType){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:optype do not op,because you first op do not don`t out:");
				return false;
			}
		}else if(PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() == opCard.opCardType){
			
			if(!this.checkIsMyCard(opCard)){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card is not myself");
				return false;
			}
			
			if(this.checkBomb(opCard.opCardType, opCard.cardList)){
				this.set.addRoomDouble(opCard.pos,PDKRoomSet.BOMBDOUBLE);
			}else{
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card checkBomb fail");
				return false;
			}
		}else if (PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() != opCard.opCardType ) {
			
			if( PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value() != this.m_opCardType &&  this.m_opCardType != opCard.opCardType){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:optype do not op,this last opType:"+ this.m_opCardType+",your optype:"+opCard.opCardType);
				return false;
			}
			
			if(!this.checkIsMyCard(opCard)){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card is not myself");
				return false;
			}
			
			if(!this.checkCardList(opCard)){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card check fail");
				return false;
			}
			
			if (PDK_CARD_TYPE.PDK_WANFA_SINGLECARD.value() == opCard.opCardType && !this.checkNextIsOneCard(opCard.pos, opCard.cardList.get(0)) ) {
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:you must op max card");
				return false;
			}
		}
		
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_4DAIFAN)){
			if(PDK_CARD_TYPE.PDK_CARD_TYPE_FEIJI4.value() == opCard.opCardType || PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI1.value() == opCard.opCardType || PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI2.value() == opCard.opCardType || PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI3.value() == opCard.opCardType){
				this.set.addRoomDouble(opCard.pos, PDKRoomSet.FOURDAIFANDOUBLE);
			}
		}
		
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(opCard.pos);
		if(opCard.cardList.size() > 0 && !roomPos.deleteCard(opCard.cardList)){
			if(null != request) request.error(ErrorCode.NotAllow, "card delete error : your cards:"+opCard.cardList.toString() + ", posCard:" + roomPos.getPrivateCards().toString());
			return false;
		}
		
		if(null != request) request.response();
		
		this.set.setFirstOp(false);
		
		if(opCard.opCardType == PDK_CARD_TYPE.PDK_CARD_TYPE_BUCHU.value()){
			
			this.addOpPos();
			this.set.getRoomPlayBack().playBack2All(SPDK_OpCard.make(opCard.roomID, opCard.pos, opCard.opCardType, m_OpPos, opCard.cardList, m_bTurnEnd, opCard.daiNum, m_bSetEnd));
			
			return true;
		}
		
		if(PDK_CARD_TYPE.PDK_CARD_TYPE_NOMARL.value() == this.m_opCardType){
			this.m_opCardType = opCard.opCardType;
		}
		if(PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() == opCard.opCardType){
			this.m_opCardType = opCard.opCardType;
		}
		
		if(!this.set.isRobCloseCalc()){
			//设置抢关门是否成功
			if (this.set.getRobClosePos() >= 0 &&  this.set.getRobClosePos() != opCard.pos && this.set.getRobCloseNum() == PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value()) {
				this.set.setRobCloseNum(PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_FAIL.value());
			}
			
			//设置反关门是否成功
			if (-1 == this.set.getReverseRobClosePos() && this.set.getFirstOpPos() != opCard.pos) {
				this.set.setReverseRobClosePos(opCard.pos);
				this.set.setReverseRobCloseNum(PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value());
			}
			else if ( -1 != this.set.getReverseRobClosePos() && this.set.getReverseRobClosePos() != opCard.pos) {
				this.set.setReverseRobCloseNum(PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_FAIL.value());
			}
		}
		
		
		m_lastOpPosBack = this.m_lastOpPos = opCard.pos;
		this.m_cardList = opCard.cardList;
		
		if (m_cardList.size() <= 0) {
			CommLogD.error("cardList.size<=0");
		}
		
		if (this.set.getFirstOpPos() != opCard.pos && this.set.getFirstOpNum() == PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_NOMAL.value()) {
			PDKRoomPos<?> firstRoomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(this.set.getFirstOpPos());
			this.set.setFirstOpNum(firstRoomPos.getPrivateCards().size());
		}
	
		this.addOpPos();
		PDKRoomPosMgr<?> roomPosMgr = (PDKRoomPosMgr<?>) this.room.getPosMgr();
		
		this.checkEndSet(opCard.pos);
		
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (0 == i) {
				this.set.getRoomPlayBack().playBack2Pos(i, SPDK_OpCard.make(opCard.roomID, opCard.pos, opCard.opCardType, m_OpPos, opCard.cardList, m_bTurnEnd, opCard.daiNum, m_bSetEnd), roomPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, SPDK_OpCard.make(opCard.roomID, opCard.pos, opCard.opCardType, m_OpPos, opCard.cardList, m_bTurnEnd, opCard.daiNum, m_bSetEnd));
			}
		}
		return true;
	}
	
	/**
	 * 检查是否结束
	 * **/
	public void checkEndSet(int pos){
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(pos);
		
		if(roomPos.privateCards.size() <= 0 && !this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_XUEZHANDAODI)){
			//this.set.endSet();
			this.m_bSetEnd = true;
		}else if(roomPos.privateCards.size() <= 0 && this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_XUEZHANDAODI)){
			this.set.resultCalcEx();
		}
		if (this.getPlayerPlaying() <=  1) {
			//this.set.endSet();
			this.m_bSetEnd = true;
		}
	}
	
	/**
	 * 还有多少玩家
	 * **/
	public int getPlayerPlaying(){
		int count = 0;
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			if(roomPos.privateCards.size() > 0){
				count++;
			}
		}
		return count;
	}
	
	
	/**
	 * 验证是否是下载最后一张单牌
	 * **/
	@SuppressWarnings("unchecked")
	public boolean checkNextIsOneCard(int pos, byte card){
		int nextPos = pos;
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(nextPos);
		if (roomPos.getPrivateCards().size() == 1) {
			return true;
		}
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			nextPos = (++nextPos)%this.room.getPlayerNum();
			PDKRoomPos<?> tempRoomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(nextPos);
			int cardNum = tempRoomPos.getPrivateCards().size();
			if(cardNum > 0){
				if(cardNum == 1) {
					ArrayList<Byte> cardList = (ArrayList<Byte>) roomPos.getPrivateCards().clone();
					cardList.sort(BasePockerLogic.sorter);
					if (BasePocker.getCardValue( card ) != BasePocker.getCardValue(cardList.get(0))) {
						return false; 
					}
				}
				break;
			}
		}
		
		return true;
	}
	
	/**
	 * 验证是否是自己的牌
	 * */
	public boolean checkIsMyCard(CPDK_OpCard opCard){
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(opCard.pos);
		for (Byte byte1 : opCard.cardList) {
			if (!roomPos.privateCards.contains(byte1)) {
				return false;
			}
		}
		return true;
	}
	
	/**
	 * 牌验证 
	 * **/
	public boolean  checkCardList(CPDK_OpCard opCard) {
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(opCard.pos);
		
		boolean flag = false;
		PDK_CARD_TYPE cardType = PDK_CARD_TYPE.valueOf(opCard.opCardType);
		switch (cardType) {
		case PDK_CARD_TYPE_DUIZI:  			//对子
			{
				flag = this.checkSameCard(cardType, opCard.cardList, 2, 0, PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		case PDK_CARD_TYPE_SHUNZI:  		//顺子
			{
				flag = this.checkShunZi(cardType, opCard.cardList);
			}
			break;
		case PDK_CARD_TYPE_3BUDAI:  		//3不带
			{
				if (m_opCardType != opCard.opCardType &&  !this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_3BUDAI)  && roomPos.getPrivateCards().size() != 3) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 3, 0, PockerValueType.POCKER_VALUE_TYPE_THREE);
				}
			}
			break;
		case PDK_CARD_TYPE_3DAI1: 			//3带1
			{
				if (m_opCardType != opCard.opCardType && !this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_3DAI1)  && roomPos.getPrivateCards().size() != 4 ) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 3, 1, PockerValueType.POCKER_VALUE_TYPE_THREE);
				}
			}
			break;
		case PDK_CARD_TYPE_3DAI2:  			//3带2
			{
				if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_3DAI2)  ) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 3, 2, PockerValueType.POCKER_VALUE_TYPE_THREE);
				}
			}
			break;
		case PDK_CARD_TYPE_4DAI1:  			//4带1
			{
				if (m_opCardType != opCard.opCardType && !this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_4DAI1)  && roomPos.getPrivateCards().size() != 5 ) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 4, 1, PockerValueType.POCKER_VALUE_TYPE_BOMB);
				}
			}
			break;
		case PDK_CARD_TYPE_4DAI2:  			//4带2
			{
				if (m_opCardType != opCard.opCardType && !this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_4DAI2)  && roomPos.getPrivateCards().size() != 6 ) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 4, 2, PockerValueType.POCKER_VALUE_TYPE_BOMB);
				}
			}
			break;
		case PDK_CARD_TYPE_4DAI3:  			//4带3
			{
				if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_4DAI3)  ) {
					flag = false;
				} else {
					flag = this.checkSameCard(cardType, opCard.cardList, 4, 3, PockerValueType.POCKER_VALUE_TYPE_BOMB);
				}
			}
			break;
		case 	PDK_CARD_TYPE_ZHADAN:  			//炸弹
			{
				flag = this.checkSameCard(cardType, opCard.cardList, opCard.cardList.size(), 0, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case 	PDK_CARD_TYPE_FEIJI3:  			//飞机
			{
				flag = this.checkLianDui(cardType, opCard.cardList, 3, opCard.daiNum, PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case 	PDK_CARD_TYPE_FEIJI4:  //飞机带翅膀
			{
				flag = this.checkLianDui(cardType, opCard.cardList, 4, opCard.daiNum, PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case 	PDK_WANFA_LIANDUI:  //联队
			{
				flag = this.checkLianDui(cardType, opCard.cardList, 2, 0, PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		case 	PDK_WANFA_SINGLECARD:
			{
				flag = this.checkSingleCard(cardType, opCard.cardList);
			}
			break;
		default:
			break;
		}
		return flag;
	}
	
	
	/**
	 * 顺子的牌
	 * @param cardType
	 * @param cardList
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public boolean checkShunZi(PDK_CARD_TYPE cardType, ArrayList<Byte> cardList){
		if (cardList.size() < 5) {
			return false;
		}
		
		
		boolean isNomarlOpCard = true;
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
		}
		
		ArrayList<Byte> tempList = (ArrayList<Byte>) cardList.clone();
		//从大到小
		tempList.sort(BasePockerLogic.sorter);
		
		boolean isLaiZi = this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_LAIZI);
		
		if (isLaiZi) {
			ArrayList<Byte> List = this.getShunZiByList(tempList);
			if (List == null) {
				return false;
			}
			if(isNomarlOpCard) return true;
			ArrayList<Byte> mCardList = this.getShunZiByList(this.m_cardList);
			if (mCardList == null) {
				CommLogD.error("checkShunZi error: m_cardList do not get shun zi");
				return false;
			}else{
				return this.compareOneCard(List.get(0), mCardList.get(0));
			}
		} else {
			for (int i = 0 ; i < tempList.size() -1; i++) {
				if(Math.abs( BasePocker.getCardValue( tempList.get(i) )  - BasePocker.getCardValue( tempList.get(i+1) ) ) != 1){
					return false;
				}
			}
		}
		
		this.m_cardList.sort(BasePockerLogic.sorter);		
		return isNomarlOpCard ? true : this.compareOneCard(tempList.get(0), this.m_cardList.get(0));
	}
	
	/**
	 * 相同的牌
	 * */
	public boolean  checkSameCard (PDK_CARD_TYPE cardType, ArrayList<Byte> cardList, int sameNum, int daiNum, PockerValueType pockerType) {
		if (cardList.size() !=  sameNum + daiNum) {
			return false;
		}
		
		ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
		int count = BasePockerLogic.getSameCardByType(opOutList, cardList, pockerType);
		
		boolean isLaiZi = this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_LAIZI);
		boolean isNomarlOpCard = true;
		
		ArrayList<ArrayList<Byte>> mCardList = this.getSameCardByList(this.m_cardList, sameNum);
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
			
			if(mCardList == null ||(null != mCardList && mCardList.size() <= 0)){
				CommLogD.error("checkSameCard error: m_cardList do not get same card sameNum = "+sameNum + ", m_cardList="+ m_cardList.toString());
				return false; 
			}
		}
		
		
		
		
		if(!isLaiZi){
			if(count <= 0) return false;
			return isNomarlOpCard ? true : this.compare(opOutList, mCardList);
		}
		
		ArrayList<ArrayList<Byte>> outlist = this.getSameCardByList(cardList, sameNum);
		if(outlist == null || outlist.size() <= 0) return false; 
		
		return isNomarlOpCard ? true : this.compare(outlist, mCardList);
	}

	/**
	 * 根据list获取联队list
	 * */
	public ArrayList<ArrayList<Byte>> getLianDuiList(ArrayList<ArrayList<Byte>> list, int size) {
		ArrayList<ArrayList<Byte>> tempList = new ArrayList<ArrayList<Byte>>();
		int count  = list.size();
		if (list == null || count < 2) {
			return tempList;
		}
		ArrayList<Byte> opList = new ArrayList<Byte>();;
		for (int i = 0; i < count; i++) {
			opList.add(list.get(i).get(0));
		}

		ArrayList<Byte> tempOpList = this.getShunZiByListEx(opList, size );
		if(tempOpList == null ){
			return tempList;
		}

		ArrayList< ArrayList<Byte> >  lianDuiList = new ArrayList< ArrayList<Byte> >();
		for (Byte byte1 : tempOpList) {
			for (int i = 0; i < count; i++) {
				if (BasePocker.getCardValue(byte1) == BasePocker.getCardValue(list.get(i).get(0))) {
					lianDuiList.add(list.get(i));
					break;
				}
			}
		}
		return lianDuiList;
	}

	/**
	 * 联队
	 * */
	public boolean  checkLianDui (PDK_CARD_TYPE cardType, ArrayList<Byte> cardList, int sameNum, int daiNum, PockerValueType pockerType) {
		ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
		int count = BasePockerLogic.getSameCardByType(opOutList, cardList, pockerType);
		int size = (cardList.size() - daiNum)/sameNum ;
		ArrayList<ArrayList<Byte>> mCardList = this.getLianDuiList( this.getSameCardByList(this.m_cardList, sameNum), size);

		boolean isNomarlOpCard = true;
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
			
			if(mCardList == null || mCardList.size() < 2){
				CommLogD.error("checkLianDui error: m_cardList do not get same card sameNum = "+sameNum +",m_cardList"+ m_cardList.toString());
				return false; 
			}
		}
		
		if (!isNomarlOpCard && cardList.size() <  m_cardList.size() ) {
			return false;
		}
		
		boolean isLaiZi = this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_LAIZI);
		
		if(!isLaiZi){

			ArrayList< ArrayList<Byte> >  lianDuiList = this.getLianDuiList(opOutList,size);
			if (null == lianDuiList || lianDuiList.size() < 2) {
				return false;
			}
			return isNomarlOpCard ? true : this.compare(lianDuiList, mCardList);
		}
		
		opOutList.clear();
		opOutList = this.getSameCardByList(cardList, sameNum);
		if(opOutList == null || opOutList.size() < 2) return false; 
		
		count = opOutList.size();
		
		ArrayList<Byte> opList = new ArrayList<Byte>();;
		for (int i = 0; i < count; i++) {
			opList.add(opOutList.get(i).get(0));
		}
		
		ArrayList<Byte> tempOpList = this.getShunZiByList(opList);
		if(tempOpList == null ){
			return false;
		}
		
		return isNomarlOpCard ? true :  this.compare(opOutList, mCardList);
	}
	
	/**
	 * 单牌
	 * */
	public boolean  checkSingleCard (PDK_CARD_TYPE cardType,  ArrayList<Byte> cardList) {
		if (cardList.size() !=  1 ) {
			return false;
		}
		boolean isNomarlOpCard = true;
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
		}
		return isNomarlOpCard ? true :  this.compareOneCard(cardList.get(0), m_cardList.get(0));
	}
	
	
	/**
	 * 比较牌的大小
	 * */
	public boolean compare(ArrayList< ArrayList<Byte> > leftList, ArrayList< ArrayList<Byte> > RightList) {	
		if(leftList.size() != RightList.size()) return false;	
		
		int num =  leftList.size() ;
		
		ArrayList<Byte> soundList = new ArrayList<Byte>();
		ArrayList<Byte> opList = new ArrayList<Byte>();
		for (int i = 0; i < num; i++) {
			if(RightList.size() > i) soundList.add(RightList.get(i).get(0));
			if(leftList.size() > i) opList.add(leftList.get(i).get(0));
		}
		
		ArrayList<Byte> tempLeft = this.getShunZiByList(opList);
		ArrayList<Byte> tempRight = this.getShunZiByList(soundList);
		
		tempLeft.sort(BasePockerLogic.sorter);
		tempRight.sort(BasePockerLogic.sorter);
		
		return this.compareOneCard(tempLeft.get(0), tempRight.get(0));
	}
	
	
	/**
	 * 比较一张牌的大小
	 * **/
	public boolean compareOneCard(Byte leftCard, Byte rightCard) {
		byte cbLeftMaxValue= BasePocker.getCardValue(leftCard);
		byte cbRightMaxValue= BasePocker.getCardValue(rightCard);
		return cbLeftMaxValue > cbRightMaxValue;
	}
	
	/**
	 * 获取单牌
	 * @param card
	 * **/
	public ArrayList<Byte> getSinglecard(ArrayList<Byte> cardList, int daiNum, byte card){
		ArrayList<Byte> temp = new ArrayList<Byte>();
		for (int i = PockerValueType.POCKER_VALUE_TYPE_SINGLE.value(); i <= PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
			int count = BasePockerLogic.getSameCardByTypeEx(opOutList, cardList, PockerValueType.valueOf(i));
			
			if(count <= 0) continue;
			if(i == PockerValueType.POCKER_VALUE_TYPE_BOMB.value()){
				temp.addAll(opOutList.get(count - 1));
//				if(0 != card ){
					m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value();
//				}
				return temp;
			}else {
				for (int j = 0; j < count; j++) {
					for (int j2 = 0; j2 < opOutList.get(j).size(); j2++) {
						byte tempCard = opOutList.get(j).get(j2);
						if (0 != card && BasePockerLogic.getCardValue(card) < BasePockerLogic.getCardValue(tempCard))  {
							temp.add(tempCard);
						} else if(card == 0){
							temp.add(tempCard);
						}
						
						if(temp.size() >= daiNum)
							return temp;
					}
				}
			}
		}
		return temp;
	}
	
	/**
	 * 相同的牌
	 * */
	public ArrayList<Byte>   getSameCard (ArrayList<Byte> cardList, int sameNum, int daiNum, PockerValueType pockerType) {
		if (cardList.size() <  sameNum + daiNum) {
			return new ArrayList<Byte>();
		}
		
		cardList.sort(BasePockerLogic.sorter);
		
		ArrayList<ArrayList<Byte>> mCardList = this.getSameCardByList(this.m_cardList, sameNum);
		boolean isNomarlOpCard = true;
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
			
			if(mCardList == null || mCardList.size() <= 0){
				CommLogD.info("getSameCard error: m_cardList do not get same card "+sameNum+", m_cardList"+m_cardList.toString());
				return new ArrayList<Byte>();
			}
		}
		
		
		
		for (int i = pockerType.value(); i < PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
			ArrayList<Byte> temp = new ArrayList<Byte>();
			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
			int count = BasePockerLogic.getSameCardByTypeEx(opOutList, cardList, PockerValueType.valueOf(i));
			
			if(count <= 0) continue;
			
			if(PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() != m_opCardType && PockerValueType.POCKER_VALUE_TYPE_BOMB.value() == i ){
				temp.addAll(opOutList.get(count - 1 ));
				m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value();
				return temp;
			}
			
			for (int j = 0; j < count; j++) {
				ArrayList<Byte> list = opOutList.get(j);
				if(isNomarlOpCard || ( !isNomarlOpCard && BasePockerLogic.getCardValue( list.get(0)) > BasePockerLogic.getCardValue(mCardList.get(0).get(0)))){
					for (int k = 0; k < sameNum; k++) {
						if(k < list.size()) temp.add(list.get(k));
					}
					break;
				}
			}
			if(temp.size() <= 0) continue;
			cardList.removeAll(temp);
			
			if (daiNum > 0) {
				temp.addAll(this.getSinglecard(cardList, daiNum, (byte) 0));
			}
			
			if(temp.size() == sameNum + daiNum) return temp;
			else temp.clear();
		}
		
		return new ArrayList<Byte>();
	}
	
	
	/***
	 * 顺子的牌
	 * @param cardList
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<Byte> getShunZi(ArrayList<Byte> cardList){
		if (cardList.size() < 5) {
			return new ArrayList<Byte>();
		}
		
		ArrayList< ArrayList<Byte> > outList = new ArrayList< ArrayList<Byte> > ();
		BasePockerLogic.getShunZiByCount(outList, cardList, m_cardList.size());
		
		boolean isNomarlOpCard = true;
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
			
			if(outList.size() <= 0) return new ArrayList<Byte>();
		}
		
		ArrayList<Byte> mCardList = (ArrayList<Byte>) m_cardList.clone();
		mCardList.sort(BasePockerLogic.sorter);
		for(int i = outList.size() - 1 ; i >= 0 ; i--){
			ArrayList<Byte> temp = (ArrayList<Byte>) outList.get(i).clone();
			//判断是否有2
			if(temp.indexOf(new Byte((byte) 0x0F)) >= 0 || temp.indexOf(new Byte((byte) 0x1F))>= 0 || temp.indexOf(new Byte((byte) 0x2F))>= 0 || temp.indexOf(new Byte((byte) 0x3F))>= 0) continue;
			temp.sort(BasePockerLogic.sorter);
			if( isNomarlOpCard || ( !isNomarlOpCard && this.compareOneCard(temp.get(0), mCardList.get(0))))
				return temp;
		}
		return new ArrayList<Byte>();
	}
	
	/**
	 * 联队
	 * */
	public ArrayList<Byte>   getLianDui (ArrayList<Byte> cardList, int sameNum, int daiNum, PockerValueType pockerType) {
		if (cardList.size() <  m_cardList.size() ) {
			return new ArrayList<Byte>();
		}
		
		ArrayList<ArrayList<Byte>> mCardList = this.getSameCardByList(this.m_cardList, sameNum);
		if(mCardList == null || mCardList.size() < 2){
			CommLogD.error("getLianDui error: m_cardList do not get same card"+sameNum+", m_cardList"+m_cardList.toString());
			return new ArrayList<Byte>();
		}
		
		ArrayList<Byte> mShunZiList = new ArrayList<Byte>();
		for (int j = 0; j < mCardList.size(); j++) {
			mShunZiList.add(mCardList.get(j).get(0));
		}
		
		ArrayList<Byte> tempMShunZilist = this.getShunZiByList(mShunZiList);
		
		if(tempMShunZilist == null || tempMShunZilist.size() < 2){
			CommLogD.error("getLianDui error: m_cardList do not get same card "+sameNum+", mShunZiList="+mShunZiList.toString());
			return new ArrayList<Byte>();
		}
		
		tempMShunZilist.sort(BasePockerLogic.sorter);
		byte minCard = 0;
		if (tempMShunZilist.size() > 0) {
			minCard = BasePocker.getCardValue(tempMShunZilist.get(tempMShunZilist.size() -1));
		}
		
		ArrayList<Byte> temp = new ArrayList<Byte>();
			
		cardList.sort(BasePockerLogic.sorter);
		
		for (int i = pockerType.value(); i < PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
			int count = BasePockerLogic.getSameCardByType(opOutList, cardList, PockerValueType.valueOf(i));
			
			if(count < 2) continue;
			
			ArrayList< ArrayList<Byte> >  lianDuiList = this.getLianDuiList(opOutList,mCardList.size());
			if (lianDuiList == null || lianDuiList.size() < 2) {
				continue;
			}
			
			ArrayList<Byte> opList = new ArrayList<Byte>();
			for (int j = 0; j < lianDuiList.size(); j++) {
				if(BasePocker.getCardValue(lianDuiList.get(j).get(0)) > minCard)
					opList.add(lianDuiList.get(j).get(0));
			}
			
			ArrayList<Byte> tempShunZilist = this.getShunZiByList(opList);
			if(null == tempShunZilist ||  (null != tempShunZilist && tempShunZilist.size() < mCardList.size())) continue;
			
			for (int j = tempShunZilist.size() ; j >=0; j--) {
				if(j >= tempShunZilist.size()) continue;
				if (BasePocker.getCardValue(tempShunZilist.get(j)) > BasePocker.getCardValue(tempMShunZilist.get(tempMShunZilist.size() - 1 ))) {
					
					ArrayList<Byte> sameCardList = BasePockerLogic.getSameCard(cardList, tempShunZilist.get(j), true);
					while (sameCardList.size() > sameNum) {
						sameCardList.remove(0);
					}
					temp.addAll(sameCardList);
				}
				
				if(temp.size() == sameNum * mCardList.size()) break;
			}
			
			if(temp.size() == sameNum * mCardList.size()){ 
				cardList.removeAll(temp);
				
				if (daiNum > 0) {
					int num = this.m_cardList.size() - temp.size();
					temp.addAll(this.getSinglecard(cardList, num, (byte) 0));
				}
				
				if(temp.size() == sameNum * mCardList.size()) return temp;
			}
		}
		
		return new ArrayList<Byte>();
	}
	
	/**
	 * 判断是不是炸弹
	 * **/
	public boolean checkBomb(int opCardType, ArrayList<Byte> list){
		if(PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value() != opCardType){
			return false;
		}
		
		
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_3AZHA) && list.size() == 3){
			for (Byte byte1 : list) {
				if (BasePocker.getCardValue(byte1) != AVAULE) {
					return false;
				}
			}
		}else if(list.size() >= 4){
			byte cardValue = BasePocker.getCardValue(list.get(0));
			for (Byte byte1 : list) {
				if (BasePocker.getCardValue(byte1) != cardValue) {
					return false;
				}
			}
		}
		
		if(m_opCardType == opCardType){
			if (m_cardList.size() > 0 && list.size() == m_cardList.size() &&  BasePocker.getCardValue(m_cardList.get(0)) > BasePocker.getCardValue(list.get(0))) {
				return false;
			}else if(list.size() < m_cardList.size()){
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * 操作位改变
	 * */
	public void addOpPos(){		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			m_OpPos = (++m_OpPos)%this.room.getPlayerNum();
			PDKRoomPos<?> tempRoomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(m_OpPos);
			if(tempRoomPos.getPrivateCards().size() > 0){
				break;
			}
		}
		this.set.startMS = CommTime.nowMS();
		this.set.setOpPos(m_OpPos);
		
		int tempLastOpPos = m_lastOpPos;
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(m_lastOpPos);
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_XUEZHANDAODI) && roomPos.privateCards.size() <= 0) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				m_lastOpPos = (++m_lastOpPos)%this.room.getPlayerNum();
				PDKRoomPos<?> tempRoomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(m_lastOpPos);
				if(tempRoomPos.getPrivateCards().size() > 0){
					break;
				}
			}
		}
		if(tempLastOpPos != m_lastOpPos) return;
		if(m_OpPos == m_lastOpPos){
			m_bTurnEnd = true;
		}
	}
	
	
	/**
	 * 首出 或新一轮首出
	 * @return 带牌数量
	 * **/
	@SuppressWarnings("unchecked")
	public int   getNomarlTypeCard (int pos , ArrayList<Byte> outList,ArrayList<Byte> intList){
		int daiNum = 0;
		if(intList.size() <= 0) return daiNum;
		ArrayList<Byte> tempInlist = (ArrayList<Byte>) intList.clone();
		tempInlist.sort(BasePockerLogic.sorter);
		
		int index = Math.max( tempInlist.size() - 1, 0);
		int size = tempInlist.size();
		for(int a = 0 ; a < size; a++) {
			byte card = tempInlist.get(index);
			int count = BasePockerLogic.getCardCount(tempInlist, card, true);
			if (1 == count) {
				if (!this.checkNextIsOneCard(pos, card)) {
					index = Math.max(index - 1, 0);
				}else{
					outList.add(card);
					m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_WANFA_SINGLECARD.value();
					break;
				}
			} else if(2 == count){
				outList.add(card);
				outList.add(tempInlist.get(index - 1));
				m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_DUIZI.value();
				break;
			}else if(3 == count){
				if (tempInlist.size() == 3) {
					outList.addAll(tempInlist);
					m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_3BUDAI.value();
				} else {
					outList.add(tempInlist.remove(index));
					outList.add(tempInlist.remove(index - 1));
					outList.add(tempInlist.remove(index - 2));
					if (tempInlist.size() < PDKRoomSet.DEFAULTDAINUM) {
						if(tempInlist.size() == PDKRoomSet.DEFAULTDAINUM-1) {
							m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_3DAI1.value();
//							outList.addAll(intList);
							daiNum = PDKRoomSet.DEFAULTDAINUM-1;
						}else if(tempInlist.size() == 0){
							m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_3BUDAI.value();
						}
						for (int i = 0; i < daiNum; i++) {
							outList.add(tempInlist.remove(i));
						}
					} else {
						outList.addAll(this.getSinglecard(tempInlist, PDKRoomSet.DEFAULTDAINUM, (byte) 0));
						m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_3DAI2.value();
						daiNum = PDKRoomSet.DEFAULTDAINUM;
					}
				}
				break;
			}else if(4 ==  count && this.set.isFirstOp()){
				outList.add(tempInlist.remove(index));
				outList.add(tempInlist.remove(index - 1));
				outList.add(tempInlist.remove(index - 2));
				outList.add(tempInlist.remove(index - 3));
				
				if (tempInlist.size() < PDKRoomSet.DEFAULT4DAINUM) {
					if(tempInlist.size() == PDKRoomSet.DEFAULT4DAINUM-1) {
						m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI2.value();
//						outList.addAll(intList);
						daiNum = PDKRoomSet.DEFAULT4DAINUM-1;
					} else if(tempInlist.size() == PDKRoomSet.DEFAULT4DAINUM-2) {
						m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI1.value();
//						outList.addAll(intList);
						daiNum = PDKRoomSet.DEFAULT4DAINUM-2;
					}else if(tempInlist.size() == 0) {
						m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_ZHADAN.value();
					}
					for (int i = 0; i < daiNum; i++) {
						outList.add(tempInlist.remove(i));
					}
				} else {
					outList.addAll(this.getSinglecard(tempInlist, PDKRoomSet.DEFAULT4DAINUM, (byte) 0));
					m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_CARD_TYPE_4DAI3.value();
					daiNum = PDKRoomSet.DEFAULT4DAINUM;
				}
				break;
			}else{
				index = Math.max(index - count, 0);
			}
			
		} ;
		
		if(outList.size() <= 0 && intList.size() > 0){
			outList.add(intList.get(0));
			daiNum = 0;
			m_opCardTypeBackUp = PDK_CARD_TYPE.PDK_WANFA_SINGLECARD.value();
		}
		
		return daiNum;
	}
	
	/**
	 * 获取赖子牌
	 * */
	public ArrayList<Byte> getLaiZiList(ArrayList<Byte> cardList){
		if(!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_LAIZI)){
			CommLogD.info("getLaiZiList error: is not laizi wanfa");
			return null;
		}
		ArrayList<Byte> list = new ArrayList<Byte>();
		byte razzValue = BasePocker.getCardValue(this.set.getRazz());
		for (Byte byte1 : cardList) {
			if(BasePocker.getCardValue(byte1) == razzValue){
				list.add(byte1);
			}
		}
		return list;
	}
	
	/**
	 * 在有赖子的情况的 没有考虑没有赖子的
	 * 根据传入的牌返回顺子
	 * **/
	@SuppressWarnings("unchecked")
	public ArrayList<Byte> getShunZiByList(ArrayList<Byte> cardList){
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();
		ArrayList<Byte> laiziList = getLaiZiList(list);
		if(null != laiziList && laiziList.size() > 0 ) list.removeAll(laiziList);
		list.sort(BasePockerLogic.sorter);
		for (int i = 0; i < cardList.size() - 1; i++) {
			if( Math.abs( BasePocker.getCardValue( list.get(i) )  - BasePocker.getCardValue( list.get(i+1) ) ) != 1){
				if(laiziList == null || laiziList.size() <= 0){ 
					return null;
				}
				byte card = laiziList.remove(0);
				card = (byte) (BasePocker.getCardColor(list.get(i)) - 1);
				list.add(i+1, card);
			}
		}
		if(list.size() == cardList.size()){
			list.sort(BasePockerLogic.sorter);
			return list;
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	public ArrayList<Byte> getShunZiByListEx(ArrayList<Byte> cardList, int size){
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();
		ArrayList<Byte> laiziList = this.getLaiZiList(list);
		if(null != laiziList && laiziList.size() > 0 ) {
			list.removeAll(laiziList);
		}
		list.sort(BasePockerLogic.sorter);
		ArrayList<Byte> tempList = new ArrayList<Byte>();
		tempList.add(list.get(0));
//		for (int j = 0; j < size; j++) {
			for (int i = 0; i < cardList.size() - 1; i++) {
				if( Math.abs( BasePocker.getCardValue( list.get(i) )  - BasePocker.getCardValue( list.get(i+1) ) ) != 1){
					if(laiziList == null || laiziList.size() <= 0){
						tempList.clear();
						tempList.add(list.get(i+1));
						continue;
//						return null;
					}
					byte card = laiziList.remove(0);
					card = (byte) (BasePocker.getCardColor(list.get(i)) - 1);
					list.add(i+1, card);
				}else{
					tempList.add(list.get(i+1));
				}
				if (tempList.size() == size) {
					tempList.sort(BasePockerLogic.sorter);
					return tempList;
				}
			}
//		}

//		if(list.size() == cardList.size()){
//			list.sort(BasePockerLogic.sorter);
//			return list;
//		}
		return null;
	}

	/**
	 * 在有赖子的情况的 没有考虑没有赖子的
	 * 根据传入的牌返回顺子
	 * **/
	@SuppressWarnings("unchecked")
	public ArrayList<ArrayList<Byte>> getSameCardByList(ArrayList<Byte> cardList, int sameNum){
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();
		ArrayList<Byte> laiziList = getLaiZiList(list);
		if(laiziList != null && laiziList.size() > 0) list.removeAll(laiziList);
		ArrayList<ArrayList<Byte>> outList = new ArrayList<ArrayList<Byte>>();
		int count = BasePockerLogic.getPockerEqualValue(outList, list);
		for (int i = 0; i < count; ) {
			if (i >= outList.size()) {
				break;
			}
			int size = outList.get(i).size();
			
			if(size > sameNum){
//				outList.remove(i);
				while (outList.get(i).size() > sameNum) {
					outList.get(i).remove(0);
				}
				i++;
			}
//			else if (sameNum >  size && (null == laiziList || (null != laiziList && laiziList.size() <= 0) )) {
//				outList.remove(i);
//			} 
			else {
				for (int j = 0; j < sameNum - size; j++) {
					if(laiziList == null || laiziList.size() <= 0) break;
					laiziList.remove(0);
					outList.get(i).add(BasePocker.getCardValue(outList.get(i).get(0)));
				}
				
				if (sameNum < outList.get(i).size()) {
					outList.remove(i);
				}else  if(sameNum > outList.get(i).size()) {
					while (outList.get(i).size() > sameNum) {
						outList.get(i).remove(0);
					}
					i++;
				}else{
					i++;
				}
			}
		}
		if (null != laiziList &&  laiziList.size() >= sameNum) {
			int num = laiziList.size() / sameNum;
			for (int i = 0; i < num; i++) {
				ArrayList<Byte> temp = new ArrayList<Byte>();
				for (int j = 0; j < sameNum; j++) {
					temp.add(laiziList.remove(j));
				}
				outList.add(temp);
			}
		}
		
		for (int i = 0; i < count; ) {
			if(outList.size() > i &&  outList.get(i).size() < sameNum){
				outList.remove(i);
			}else{
				i++;
			}
		}
		return outList;
	}

	/**
	 * @return m_OpPos
	 */
	public int getOpPos() {
		return m_OpPos;
	}

	/**
	 * @return m_lastOpPos
	 */
	public int getLastOpPos() {
		return m_lastOpPosBack;
	}

	/**
	 * @return m_opCardType
	 */
	public int getOpCardType() {
		return m_opCardType;
	}

	/**
	 * @return m_cardList
	 */
	public ArrayList<Byte> getCardList() {
		return m_cardList;
	}

	/**
	 * @return m_bSetEnd
	 */
	public boolean isSetEnd() {
		return m_bSetEnd;
	}
}
