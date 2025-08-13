package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerValueType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFL_define.YGLFL_CARD_TYPE;
import com.ddm.common.proto.c2s.iclass.yglfl.CYGLFL_OpCard;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_OpCard;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * 余干六副里一局游戏逻辑
 * 
 * @author zaf
 *
 */

public class YGLFLRoomSetSound {

	public YGLFLRoom<?> room = null;
	public YGLFLRoomSet set = null;
	private int m_OpPos = 0 ; //当前操作位置
	private int m_lastOpPos = 0;//最后一次操作位置
	private int m_lastOpPosBack = 0;//最后一次操作位置
	private int m_opCardType = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value();  //YGLFL_CARD_TYPE 操作类型及牌的类型
	private int m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value();  //YGLFL_CARD_TYPE 操作类型及牌的类型
	private ArrayList<Byte> m_cardList = new ArrayList<Byte>();
	private boolean m_bTurnEnd = false;
	private boolean m_bSetEnd = false;
	protected int m_score = 0;//当前轮分数
	
	private static final int INTERVAL = 60000;//时间间隔
	
	private ArrayList<SYGLFL_OpCard> m_turnOpList = new ArrayList<>();
	
	public YGLFLRoomSetSound( YGLFLRoomSet set) {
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
		
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(pos);
		if (roomPos == null) {
			return;
		}
		
		if(roomPos.getPrivateCards().size() <= 0){
			this.checkEndSet();
			return;
		}
		
		ArrayList<Byte> tempCard = YGLFLRoomSetSound.cardSwap((ArrayList<Byte>) roomPos.privateCards.clone());
		tempCard.sort(BasePockerLogic.sorter);
		
		ArrayList<Byte> outList = new ArrayList<Byte>();
		
		if (CommTime.nowMS()  - this.set.startMS > INTERVAL ) {
			int opCardType  = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_BUCHU.value();
			if(m_opCardType == YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value()){
				this.getNomarlTypeCard(pos, outList, tempCard);
				if (outList.size() > 0) {
					opCardType = m_opCardTypeBackUp;
				}
			}
			reverseSwap(outList, pos);
			this.onOpCard(null, CYGLFL_OpCard.make(this.room.getRoomID(), pos, opCardType, outList));
			return;
		}
			
		int opCardType = m_opCardType;
		m_opCardTypeBackUp = m_opCardType;
		switch (YGLFL_CARD_TYPE.valueOf(m_opCardType)) {
		case YGLFL_CARD_TYPE_DUIZI:  			//对子
			{
				outList = this.getSameCard(tempCard, 2,  PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		case YGLFL_CARD_TYPE_THREE:  		//3不带
			{
				outList = this.getSameCard(tempCard, 3,  PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		case 	YGLFL_CARD_TYPE_ZHADAN:  			//炸弹
			{
				outList = this.getBomb(tempCard,  m_cardList.size() ,  PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		case 	YGLFL_WANFA_SINGLECARD:
			{
				//outList = this.getSinglecard(tempCard,  m_cardList.size() > 0 ? m_cardList.get(0) : 0);
				outList = this.getSinglecard(tempCard, m_cardList.size() > 0 ? m_cardList.get(0) : (byte) 0);
				if (null != outList && outList.size() > 0 && tempCard.size() > 0 ) {
					if (!this.checkNextIsOneCard(pos, outList.get(0))) {
						tempCard.sort(BasePockerLogic.sorter);
						outList.clear();
						if(tempCard.size() > 0) outList.add(tempCard.get(0));
					}
				}	
			}
			break;
		case YGLFL_CARD_TYPE_NOMARL:
			{
				this.getNomarlTypeCard(pos,outList,  tempCard);
			}
			break;
		default:
			CommLogD.error("not find opTYpe ="+m_opCardType +","+ YGLFL_CARD_TYPE.valueOf(m_opCardType));
			break;
		}
		opCardType = m_opCardTypeBackUp;
		if (YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() != opCardType) {
			if ( null == outList || outList.size() <=0) {
				
				ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
				int count = BasePockerLogic.getSameCardByType(opOutList, tempCard, PockerValueType.POCKER_VALUE_TYPE_BOMB);
				
				if(count > 0){
					opCardType = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value();
					outList.addAll(opOutList.get(0));
				}
			}
		}
		
		if (null == outList || outList.size() <= 0) {
			opCardType = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_BUCHU.value();
		}
		reverseSwap(outList, pos);
		this.onOpCard(null, CYGLFL_OpCard.make(this.room.getRoomID(), pos, opCardType, outList));
	}
	
	public boolean onOpCard(WebSocketRequest request, CYGLFL_OpCard opCard){
		if(opCard.pos != m_OpPos){
			if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error: not current pos op oppos: "+m_OpPos);
			return false;
		}
		
		if( YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_BUCHU.value() == opCard.opCardType ){
			if( YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value() == this.m_opCardType &&  YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_BUCHU.value() == opCard.opCardType){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:optype do not op,because you first op do not don`t out:");
				return false;
			}
		}else if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() == opCard.opCardType){
			
			if(!this.checkIsMyCard(opCard)){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card is not myself");
				return false;
			}
			
			if(this.checkBomb(opCard.opCardType, opCard.cardList)){
//				this.set.addRoomDouble(opCard.pos,YGLFLRoomSet.BOMBDOUBLE);
			}else{
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:card checkBomb fail");
				return false;
			}
		}else if (YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() != opCard.opCardType ) {
			
			
			
			if( YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value() != this.m_opCardType &&  this.m_opCardType != opCard.opCardType){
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
			
			if (YGLFL_CARD_TYPE.YGLFL_WANFA_SINGLECARD.value() == opCard.opCardType && !this.checkNextIsOneCard(opCard.pos, opCard.cardList.get(0)) ) {
				if(null != request) request.error(ErrorCode.NotAllow, "onOpCard error:you must op max card");
				return false;
			}
		}
		
	
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(opCard.pos);
		if(opCard.cardList.size() > 0 && !roomPos.deleteCard(opCard.cardList)){
			if(null != request) request.error(ErrorCode.NotAllow, "card delete error : your cards:"+opCard.cardList.toString() + ", posCard:" + roomPos.getPrivateCards().toString());
			return false;
		}
		
		if(null != request) request.response();
		
		this.set.setFirstOp(false);
		
		if(opCard.opCardType == YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_BUCHU.value()){
			this.addOpPos();
			this.checkEndSet();
			SYGLFL_OpCard tempOpCard = SYGLFL_OpCard.make(opCard.roomID, opCard.pos, opCard.opCardType, m_OpPos, opCard.cardList, m_bTurnEnd,  m_bSetEnd, m_score, m_lastOpPosBack);
			this.set.getRoomPlayBack().playBack2All(tempOpCard);
			this.addTurnOpList(tempOpCard);
			return true;
		}
		
		if(roomPos.getPrivateCards().size() <= 0){
			if(this.set.finishOrder.size() < this.room.getPlayerNum() - 1) 
				this.set.addFinishOrder(opCard.pos);
		}
		
		if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_NOMARL.value() == this.m_opCardType){
			this.m_opCardType = opCard.opCardType;
		}
		if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() == opCard.opCardType){
			this.m_opCardType = opCard.opCardType;
			
			this.set.setRootNumberList(opCard.pos, opCard.cardList);
		}
		
		this.setScoreList(opCard.cardList);
		
		m_lastOpPosBack = this.m_lastOpPos = opCard.pos;
		this.m_cardList = opCard.cardList;
		
		if (m_cardList.size() <= 0) {
			CommLogD.error("cardList.size<=0");
		}
		
		if (roomPos.getPrivateCards().size() <= 0 && this.set.getFirstOutPos() == -1) {
			this.set.setFirstOutPos(opCard.pos);
		}
	
		this.addOpPos();
		this.checkEndSet();
		
		YGLFLRoomPosMgr<?> roomPosMgr = (YGLFLRoomPosMgr<?>) this.room.getPosMgr();
		
		SYGLFL_OpCard tempOpCard = SYGLFL_OpCard.make(opCard.roomID, opCard.pos, opCard.opCardType, m_OpPos, opCard.cardList, m_bTurnEnd,  m_bSetEnd, m_score, m_lastOpPosBack);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (0 == i) {
				this.set.getRoomPlayBack().playBack2Pos(i, tempOpCard, roomPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, tempOpCard);
			}
		}
		this.addTurnOpList(tempOpCard);
		return true;
	}
	
	/**
	 * 检查是否结束
	 * **/
	public void checkEndSet(){
		if (getPlayerPlaying() == this.room.getPlayerNum()) {
			return;
		}
		if (this.set.finishOrder.size() <= 0) {
			return;
		}
		int iFirstPos  = this.set.finishOrder.get(0);
		boolean isRedFirstFinishOrder = this.set.m_redPosList.contains(iFirstPos);
		
		int fourFinishOrder = -1;
		
		if (this.set.finishOrder.size() == this.room.getPlayerNum() - 1) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (!this.set.finishOrder.contains(i)) {
					fourFinishOrder = i;
				}
			}
		}
		boolean isRedFourFinishOrder = this.set.m_redPosList.contains(fourFinishOrder);
		
		int redScore = 0;
		int blueScore = 0;
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (isRedFirstFinishOrder && !isRedFourFinishOrder && fourFinishOrder == i) {
				redScore += set.m_scoreList.get(i);
				continue;
			}else if(!isRedFirstFinishOrder && isRedFourFinishOrder && fourFinishOrder == i){
				blueScore += set.m_scoreList.get(i);
				continue;
			}
			if (this.set.m_redPosList.contains(i)) {
				redScore += set.m_scoreList.get(i);
			} else {
				blueScore += set.m_scoreList.get(i);
			}
		}
		CommLogD.info("scorelsit="+set.m_scoreList.toString()+", finishorder="+set.finishOrder.toString());
		if (this.set.finishOrder.size() >= 2 && this.set.finishOrder.size() <= 3  ) {
			for (int i = 1; i < this.set.finishOrder.size(); i++) {
				if(i >= this.set.finishOrder.size()) continue;
				int pos = this.set.finishOrder.get(i);
				if (set.m_scoreList.get(pos) >= YGLFLRoomSet.SECONDWINSCORE) {
					if (this.set.m_redPosList.contains(pos)) {
						this.m_bSetEnd = true;
						this.set.setIsRedWin(true);
						return;
					} else {
						this.m_bSetEnd = true;
						this.set.setIsRedWin(false);
						return;
					}
				}
			}
		}
		
		if (this.set.finishOrder.size() == 1) {
			if (isRedFirstFinishOrder) {
				if (redScore >= YGLFLRoomSet.FIRSTWINSCORE ) {
					this.m_bSetEnd = true;
					this.set.setIsRedWin(true);
				}
			} else {
				if (blueScore >= YGLFLRoomSet.FIRSTWINSCORE  ) {
					this.m_bSetEnd = true;
					this.set.setIsRedWin(false);
				}
			}
			return;
		}else if (this.set.finishOrder.size() == 2) {
			boolean isRedSecondFinishOrder = this.set.m_redPosList.contains( this.set.finishOrder.get(1));
			if (isRedFirstFinishOrder && isRedSecondFinishOrder) {
				this.m_bSetEnd = true;
				this.set.setIsRedWin(true);
			} else if(!isRedFirstFinishOrder && !isRedSecondFinishOrder){
				this.m_bSetEnd = true;
				this.set.setIsRedWin(false);
			}
			return;
		}
		
		
		if (isRedFirstFinishOrder) {
			if (redScore >= YGLFLRoomSet.FIRSTWINSCORE ) {
				this.m_bSetEnd = true;
				this.set.setIsRedWin(true);
			}else if (blueScore >= YGLFLRoomSet.SECONDWINSCORE  ) {
				this.m_bSetEnd = true;
				this.set.setIsRedWin(false);
			}
		} else {
			if (redScore >= YGLFLRoomSet.SECONDWINSCORE ) {
				this.m_bSetEnd = true;
				this.set.setIsRedWin(true);
			}
			else if (blueScore >= YGLFLRoomSet.FIRSTWINSCORE  ) {
				this.m_bSetEnd = true;
				this.set.setIsRedWin(false);
			}
		}
		
		if (getPlayerPlaying() <= 1) {
			this.m_bSetEnd = true;
		}
	}
	
	/**
	 * 还有多少玩家
	 * **/
	public int getPlayerPlaying(){
		int count = 0;
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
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
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(nextPos);
		if (roomPos.getPrivateCards().size() == 1) {
			return true;
		}
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			nextPos = (++nextPos)%this.room.getPlayerNum();
			YGLFLRoomPos<?> tempRoomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(nextPos);
			int cardNum = tempRoomPos.getPrivateCards().size();
			if(cardNum > 0){
				if(cardNum == 1) {
					ArrayList<Byte> cardList = (ArrayList<Byte>) roomPos.getPrivateCards().clone();
					cardList.sort(BasePockerLogic.sorter);
					if (YGLFLRoomSet.getCardValue( card ) != YGLFLRoomSet.getCardValue(cardList.get(0))) {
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
	public boolean checkIsMyCard(CYGLFL_OpCard opCard){
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(opCard.pos);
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
	public boolean  checkCardList(CYGLFL_OpCard opCard) {
		boolean flag = false;
		ArrayList<Byte> tempList = this.cardSwap(opCard.cardList);
		
		YGLFL_CARD_TYPE cardType = YGLFL_CARD_TYPE.valueOf(opCard.opCardType);
		switch (cardType) {
		case YGLFL_CARD_TYPE_DUIZI:  			//对子
			{
				flag = this.checkSameCard(cardType, tempList, 2,  PockerValueType.POCKER_VALUE_TYPE_SUB);
			}
			break;
		
		case YGLFL_CARD_TYPE_THREE:  		//3不带
			{
				flag = this.checkSameCard(cardType, tempList, 3,  PockerValueType.POCKER_VALUE_TYPE_THREE);
			}
			break;
		
		case 	YGLFL_CARD_TYPE_ZHADAN:  			//炸弹
			{
				flag = this.checkSameCard(cardType, tempList, tempList.size(),  PockerValueType.POCKER_VALUE_TYPE_BOMB);
			}
			break;
		
		case 	YGLFL_WANFA_SINGLECARD:
			{
				flag = this.checkSingleCard(cardType, tempList);
			}
			break;
		default:
			break;
		}
		return flag;
	}
	
	
	
	/**
	 * 相同的牌
	 * */
	public boolean  checkSameCard (YGLFL_CARD_TYPE cardType, ArrayList<Byte> cardList, int sameNum,  PockerValueType pockerType) {
		if (cardList.size() !=  sameNum ) {
			return false;
		}
		
		ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
		int count = BasePockerLogic.getSameCardByType(opOutList, cardList, pockerType);
		
		boolean isNomarlOpCard = true;
		
		ArrayList<ArrayList<Byte>> mCardList = this.getSameCardByList(this.m_cardList, sameNum);
		if(m_cardList.size() > 0){
			isNomarlOpCard = false;
			
			if(mCardList == null ||(null != mCardList && mCardList.size() <= 0)){
				CommLogD.error("checkSameCard error: m_cardList do not get same card sameNum = "+sameNum + ", m_cardList="+ m_cardList.toString());
				return false; 
			}
		}
		
		if(count <= 0) return false;
		return isNomarlOpCard ? true : this.compare(opOutList, mCardList);
	}
	
	/**
	 * 单牌
	 * */
	public boolean  checkSingleCard (YGLFL_CARD_TYPE cardType,  ArrayList<Byte> cardList) {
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
		byte cbLeftMaxValue= YGLFLRoomSet.getCardValue(leftCard);
		byte cbRightMaxValue= YGLFLRoomSet.getCardValue(rightCard);
		return cbLeftMaxValue > cbRightMaxValue;
	}
	
	/**
	 * 获取单牌
	 * @param card
	 * **/
	public ArrayList<Byte> getSinglecard(ArrayList<Byte> cardList,  byte card){
		ArrayList<Byte> temp = new ArrayList<Byte>();
		for (int i = PockerValueType.POCKER_VALUE_TYPE_SINGLE.value(); i <= PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
			int count = BasePockerLogic.getSameCardByTypeEx(opOutList, cardList, PockerValueType.valueOf(i));
			
			if(count <= 0) continue;
			if(i == PockerValueType.POCKER_VALUE_TYPE_BOMB.value()){
				opOutList.sort(Comparator.comparingInt(ArrayList::size));
				temp.addAll(opOutList.get(0));
				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value();
				return temp;
			}else {
				for (int j = 0; j < count; j++) {
					for (int j2 = 0; j2 < opOutList.get(j).size(); j2++) {
						byte tempCard = opOutList.get(j).get(j2);
						if (0 != card && YGLFLRoomSet.getCardValue(card) < YGLFLRoomSet.getCardValue(tempCard))  {
							temp.add(tempCard);
						} else if(card == 0){
							temp.add(tempCard);
						}
						
						if(temp.size() > 0)
							return temp;
					}
				}
			}
		}
		return temp;
	}
	
	/**
	 * 获取炸弹
	 * **/
	public ArrayList<Byte>   getBomb (ArrayList<Byte> cardList, int sameNum,  PockerValueType pockerType)  {
		if (cardList.size() <  sameNum ) {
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
		
		ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
		int count = BasePockerLogic.getSameCardByTypeEx(opOutList, cardList, PockerValueType.POCKER_VALUE_TYPE_BOMB);
		
		opOutList.sort(Comparator.comparingInt(ArrayList::size));
		
		for (int j = 0; j < count; j++) {
			ArrayList<Byte> list = opOutList.get(j);
			if(list.size() < this.m_cardList.size()) continue;
			ArrayList<Byte> temp = new ArrayList<Byte>();
			if (list.size() > this.m_cardList.size()) {
				temp.addAll(list);
			} else {
				if(isNomarlOpCard || ( !isNomarlOpCard && YGLFLRoomSet.getCardValue( list.get(0)) > YGLFLRoomSet.getCardValue(mCardList.get(0).get(0)))){
					temp.addAll(list);
				}
			}
			if(temp.size() >= sameNum ) return temp;
			else temp.clear();
		}
		
		
		
		return new ArrayList<Byte>();
	}
	
	/**
	 * 相同的牌
	 * */
	public ArrayList<Byte>   getSameCard (ArrayList<Byte> cardList, int sameNum,  PockerValueType pockerType) {
		if (cardList.size() <  sameNum ) {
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
		
		for (int i = pockerType.value(); i <= PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
			ArrayList<Byte> temp = new ArrayList<Byte>();
			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
			int count = BasePockerLogic.getSameCardByTypeEx(opOutList, cardList, PockerValueType.valueOf(i));
			
			if(count <= 0) continue;
			
			if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() != m_opCardType && PockerValueType.POCKER_VALUE_TYPE_BOMB.value() == i ){
				opOutList.sort(Comparator.comparingInt(ArrayList::size));
				temp.addAll(opOutList.get(count - 1 ));
				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value();
				return temp;
			}
			
			for (int j = 0; j < count; j++) {
				ArrayList<Byte> list = opOutList.get(j);
//				if(list.size() < this.m_cardList.size()) continue;
				if(isNomarlOpCard || ( !isNomarlOpCard && YGLFLRoomSet.getCardValue( list.get(0)) > YGLFLRoomSet.getCardValue(mCardList.get(0).get(0)))){
					for (int k = 0; k < sameNum; k++) {
						if(k < list.size()) temp.add(list.get(k));
					}
					break;
				}
			}
			if(temp.size() <= 0) continue;
			cardList.removeAll(temp);
			
			if(temp.size() == sameNum ) return temp;
			else temp.clear();
		}
		
		return new ArrayList<Byte>();
	}

	/**
	 * 判断是不是炸弹
	 * **/
	public boolean checkBomb(int opCardType, ArrayList<Byte> list){
		if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() != opCardType){
			return false;
		}
		
		byte cardValue = YGLFLRoomSet.getCardValue(list.get(0));
		for (Byte byte1 : list) {
			if (YGLFLRoomSet.getCardValue(byte1) != cardValue) {
				return false;
			}
		}
		
		if(m_opCardType == opCardType){
			if (m_cardList.size() > 0 && list.size() == m_cardList.size() &&  YGLFLRoomSet.getCardValue(m_cardList.get(0)) > YGLFLRoomSet.getCardValue(list.get(0))) {
				return false;
			}else if(list.size() < m_cardList.size()){
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * 根据当前出牌的位置获取下一个出牌的位置
	 * */
	public int  getNextOpPos(int pos) {
		int opPos = pos;
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			int numPos = this.set.m_opPosList.get(i);
			if (numPos == opPos) {
				return this.set.m_opPosList.get((i+1)%this.room.getPlayerNum());
			}
		}
		return opPos;
	}
	
	/**
	 * 操作位改变
	 * */
	public void addOpPos(){	
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			m_OpPos = this.getNextOpPos(m_OpPos);
			YGLFLRoomPos<?> tempRoomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(m_OpPos);
			if(null !=tempRoomPos && tempRoomPos.getPrivateCards().size() > 0){
				break;
			}
		}
		this.set.startMS = CommTime.nowMS();
		this.set.setOpPos(m_OpPos);
		
		int tempLastOpPos = m_lastOpPos;
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(m_lastOpPos);
		if(roomPos.privateCards.size() <= 0) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				m_lastOpPos = this.getNextOpPos(m_lastOpPos);
				YGLFLRoomPos<?> tempRoomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(m_lastOpPos);
				if(tempRoomPos.getPrivateCards().size() > 0){
					break;
				}
			}
		}
		if(tempLastOpPos != m_lastOpPos) return;
		if(m_OpPos == m_lastOpPos){
			m_bTurnEnd = true;
			this.set.setScoreList(m_lastOpPosBack, m_score);
			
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
		
		ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
		int count = BasePockerLogic.getSameCardByType(opOutList, intList);
		if (count > 0) {
			outList.addAll(opOutList.get(0 ));
			if (outList.size() == 1) {
				m_opCardTypeBackUp =  YGLFL_CARD_TYPE.YGLFL_WANFA_SINGLECARD.value() ;
			} else if(outList.size() == 2){
				m_opCardTypeBackUp =  YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_DUIZI.value() ;
			}else if(outList.size() == 3){
				m_opCardTypeBackUp =  YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_THREE.value() ;
			}else{
				m_opCardTypeBackUp =  YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() ;
			}
		}
		
//		for (int i = PockerValueType.POCKER_VALUE_TYPE_SINGLE.value(); i <= PockerValueType.POCKER_VALUE_TYPE_BOMB.value(); i++) {
//			ArrayList< ArrayList<Byte> > opOutList = new ArrayList< ArrayList<Byte> > ();
//			int count = BasePockerLogic.getSameCardByTypeEx(opOutList, intList, PockerValueType.valueOf(i));
//			
//			if(count <= 0) continue;
//			outList.addAll(opOutList.get(count - 1 ));
//			m_opCardTypeBackUp = i + YGLFL_CARD_TYPE.YGLFL_WANFA_SINGLECARD.value() - PockerValueType.POCKER_VALUE_TYPE_SINGLE.value();
//			return daiNum;
//			if(YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value() != m_opCardType && PockerValueType.POCKER_VALUE_TYPE_BOMB.value() == i ){
//				temp.addAll(opOutList.get(count - 1 ));
//				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value();
//				return temp;
//			}
//			
//			for (int j = 0; j < count; j++) {
//				ArrayList<Byte> list = opOutList.get(j);
////				if(list.size() < this.m_cardList.size()) continue;
//				if(isNomarlOpCard || ( !isNomarlOpCard && YGLFLRoomSet.getCardValue( list.get(0)) > YGLFLRoomSet.getCardValue(mCardList.get(0).get(0)))){
//					for (int k = 0; k < sameNum; k++) {
//						if(k < list.size()) temp.add(list.get(k));
//					}
//					break;
//				}
//			}
//			if(temp.size() <= 0) continue;
//			cardList.removeAll(temp);
//			
//			if(temp.size() == sameNum ) return temp;
//			else temp.clear();
//		}
		
//		int index = Math.max( tempInlist.size() - 1, 0);
//		
//		for(int i = 0 ; i < tempInlist.size() ; i++){
//			byte card = tempInlist.get(index);
//			int count = BasePockerLogic.getCardCount(tempInlist, card, true);
//			if (1 == count) {
//				if (!this.checkNextIsOneCard(pos, card)) {
//					index = Math.max(index - 1, 0);
//				}else{
//					outList.add(card);
//					m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_WANFA_SINGLECARD.value();
//					break;
//				}
//			} else if(2 == count){
//				outList.add(card);
//				outList.add(tempInlist.get(index - 1));
//				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_DUIZI.value();
//				break;
//			}else if(3 == count){
//				outList.add(tempInlist.remove(index));
//				outList.add(tempInlist.remove(index - 1));
//				outList.add(tempInlist.remove(index - 2));
//				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_THREE.value();
//				break;
//			}else if(4 <=  count ){
//				if (tempInlist.size() == count) {
//					outList.addAll(tempInlist);
//				} else {
//					index = Math.max(index - count, 0);
//				}
//				m_opCardTypeBackUp = YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_ZHADAN.value();
//				break;
//			}else{
//				index = Math.max(index - count, 0);
//			}
//			
//		} 
		
		return daiNum;
	}
	

	/**
	 * 在有赖子的情况的 没有考虑没有赖子的
	 * 根据传入的牌返回顺子
	 * **/
	@SuppressWarnings("unchecked")
	public ArrayList<Byte> getShunZiByList(ArrayList<Byte> cardList){
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();
		list.sort(BasePockerLogic.sorter);
		for (int i = 0; i < cardList.size() - 1; i++) {
			if( Math.abs( YGLFLRoomSet.getCardValue( list.get(i) )  - YGLFLRoomSet.getCardValue( list.get(i+1) ) ) != 1){
				return null;
			}
		}
		if(list.size() == cardList.size()){
			list.sort(BasePockerLogic.sorter);
			return list;
		}
		return null;
	}
	
	/**
	 * 在有赖子的情况的 没有考虑没有赖子的
	 * 根据传入的牌返回顺子
	 * **/
	@SuppressWarnings("unchecked")
	public ArrayList<ArrayList<Byte>> getSameCardByList(ArrayList<Byte> cardList, int sameNum){
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();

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
			else {
				
				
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

	public void setScoreList(ArrayList<Byte> cardList) {
		Integer cardValue = (int) YGLFLRoomSet.getCardValue(cardList.get(0));
		if (!this.room.getConfigMgr().getScoreCardList().contains(cardValue)) {
			return;
		}
		m_score += this.set.GetCardLogicValue(cardList.get(0)) * cardList.size();
	}

	/**
	 * @return m_score
	 */
	public int getScore() {
		return m_score;
	}

	/**
	 * @return m_turnOpList
	 */
	public ArrayList<SYGLFL_OpCard> getTurnOpList() {
		return m_turnOpList;
	}


	public void addTurnOpList(SYGLFL_OpCard Op) {
		if (m_turnOpList.size() >= this.room.getPlayerNum() - 1) {
			m_turnOpList.remove(0);
		}
		m_turnOpList.add(Op);
	}
	
	
	
	/**
	 * 牌型转换
	 * */
	public static ArrayList<Byte> cardSwap(ArrayList<Byte> cardList) {
		ArrayList<Byte> tempCard = new ArrayList<>();
		for (Byte byte1 : cardList) {
			if (0x41 == byte1 || 0x42 == byte1 ) {
				tempCard.add((byte) 0x0F);
			} else {
				tempCard.add(byte1);
			}
		}
		return tempCard;
	}
	
	/**
	 * 还原大小王
	 * **/
	@SuppressWarnings("unchecked")
	public boolean reverseSwap(ArrayList<Byte> cardList, int pos){
		YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(pos);
		ArrayList<Byte> tempList = (ArrayList<Byte>) roomPos.privateCards.clone();
		ArrayList<Byte> list = (ArrayList<Byte>) cardList.clone();
		for (Byte byte1 : list) {
			if (byte1.equals((byte)0x0F) ) {
				if (tempList.contains((byte)0x41)) {
					cardList.remove(byte1);
					cardList.add((byte)0x41);
					BasePockerLogic.deleteSameCard(tempList, (byte)0x41, false);
				} else if (tempList.contains((byte)0x42)) {
					cardList.remove(byte1);
					cardList.add((byte)0x42);
					BasePockerLogic.deleteSameCard(tempList, (byte)0x42, false);
				}
			} 
		}
		return true;
	}
}
