package com.ddm.server.business.global.pk.nn;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.nn.NNRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Set;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.nn.NN_define.NN_GameStatus;
import com.ddm.common.proto.c2s.iclass.nn.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.database.game.bo.GameSetBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * 牛牛一局游戏逻辑
 * 
 * @author zaf
 *
 */

public abstract class NNRoomSet<T> {

	public NNRoom<?> room = null;
	public long startMS = 0;
	protected NN_GameStatus status = NN_GameStatus.NN_GAME_STATUS_HOG;
	public NNSetCard setCard = null;
	public NNRoom_SetEnd setEnd = new NNRoom_SetEnd();
	public GameSetBO bo = null;
	private int m_backerPos = -1 ; //庄家  -1:标识没有庄家
	public boolean m_isRandBackPos = false;//是否随机庄家

	public List<Integer> betList ; //下注分数
	public List<Boolean> checkCardList ;  	//亮牌玩家
	public List<Boolean> openCardList ;  	//开牌玩家
	public List<Boolean> playingList  ;		//每局玩家
	public List<Victory> callbackerList ;		//是否抢过庄   victory：pos:抢庄位置 num 抢庄陪数  
	public List<Integer> crawTypeList ;//牛牛类型
	public ArrayList<Integer> pointList; //得分
	HashMap<Integer,List<Byte>> hMap = new HashMap<Integer, List<Byte>>();
	protected static final int TUIZHUSETID = 3;
//	protected static final int MAXBETNUM = 10;//推注为底分的最大陪数
	protected static final int WAITTRUSTEESHIPTIME = 3000;//托管延迟2s
	protected static final int TUIZHULIST[] = {0, 5, 10};
	
	@SuppressWarnings("rawtypes")
	public NNRoomSet( NNRoom room) {
		this.room = room;
		
		this.checkCardList = new ArrayList<Boolean>(Collections.nCopies(this.room.getMaxPlayerNum(), false));
		this.openCardList = new ArrayList<Boolean>(Collections.nCopies(this.room.getMaxPlayerNum(), false));
		this.playingList = new ArrayList<Boolean>(Collections.nCopies(this.room.getMaxPlayerNum(), false));
		this.callbackerList = new ArrayList<Victory>();
		this.betList = new ArrayList<Integer>(Collections.nCopies(this.room.getMaxPlayerNum(), 0));
		this.crawTypeList = new ArrayList<Integer>(Collections.nCopies(this.room.getMaxPlayerNum(), 0));
		this.pointList = new ArrayList<Integer>(Collections.nCopies(this.room.getMaxPlayerNum(), 0));
		
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}
	
	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 */
	public abstract boolean update(int sec);
	
	/*
	 * 开始状态
	 * **/
	public abstract NN_GameStatus getStartStatus();
	
	/*
	 * 设置默认庄家位置
	 * **/
	public abstract void  setDefeault();
	
	/**
	 * 结算
	 * */
	public abstract void resultCalc();
	
	//获取发牌的数目
	public abstract int getSendCardNumber();
	
	//叫庄
	public void onCallBacker(WebSocketRequest request, CNN_CallBacker Backer){
		if(this.getStatus() != NN_GameStatus.NN_GAME_STATUS_HOG){
			request.error(ErrorCode.NotAllow, "onAddScore is not NN_GameStatus.NN_GAME_STATUS_HOG error " + this.getStatus());
			return;
		}
		
		if(this.getCallbackerNum(Backer.pos) >= 0){
			request.error(ErrorCode.NotAllow, "onAddScore is alary callbacker error " + Backer.pos);
			return;
		}
		request.response();
		this.setCallBacker(Backer.pos, Backer.callBackerNum);
		
		this.room.notify2All(SNN_CallBacker.make(Backer.roomID, Backer.pos, Backer.callBackerNum));
		
		if(this.getPlayingCount() == this.callbackerList.size()){
			this.onHogEnd();
		}
	}

	//下注
	public void onAddBet(WebSocketRequest request, CNN_AddBet addBet){
		if(this.getStatus() != NN_GameStatus.NN_GAME_STATUS_BET){
			request.error(ErrorCode.NotAllow, "onAddScore is not NN_GameStatus.NN_GAME_STATUS_BET error " + this.getStatus());
			return;
		}
		if (this.getBackerPos() == addBet.pos) {
			request.error(ErrorCode.NotAllow, "onAddScore callbacker do not addbet  " + this.getBackerPos());
			return;
		}
		NNRoomPos<?> roomPos  = (NNRoomPos<?>) this.room.getPosMgr().getPos(addBet.pos);
		int endPoint = this.room.endPointList[this.room.cfg.endPoints];
		ArrayList<Integer> scoreList = new ArrayList<Integer>();
		scoreList.add(endPoint/2);
		scoreList.add(endPoint);
		int point = this.getTuZhuPoint(roomPos.pid);
		if(point > 0) scoreList.add(point);
		
		if(!scoreList.contains(addBet.addBet)) {
			request.error(ErrorCode.NotAllow, "onAddScore not find score error "+ addBet.addBet);
			return;
		}
		
		if(this.betList.get(addBet.pos) > 0 ){
			request.error(ErrorCode.NotAllow, "onAddScore is alary exeit error "+ addBet.pos);
			return;
		}
		if(endPoint != addBet.addBet && endPoint/2 != addBet.addBet) 
			roomPos.setTuiZhu(this.room.getCurSetID()-1, true);
		request.response();
		this.betList.set(addBet.pos, addBet.addBet);
	
		this.room.notify2All(SNN_AddBet.make(this.room.getRoomID(), addBet.pos, addBet.addBet));
		
		if(this.cheakAllBet()){
			this.onBetEnd();
		}
	}

	//下庄
	public void onShimosho(WebSocketRequest request, CNN_Shimosho addBet){
		request.error(ErrorCode.NotAllow, "onShimosho error do not ");
	}
	
	
	//抢庄结束
	public abstract void onHogEnd();
		
	/*
	 * 设置状态
	 * */
	public void setStatus(NN_GameStatus state){
		if(this.status == state) return;
		this.status = state;
		this.startMS = CommTime.nowMS();
	}
	
	/*
	 * 获取状态
	 * */
	public NN_GameStatus getStatus(){
		return this.status;
	}
	
	
	/**
	 * 开始设置
	 */
	public void startSet() {
		//是否开启神牌模式
		if (Config.DE_DEBUG())
			godCard();
		
		//设置参与游戏的玩家
		for(RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList){
			NNRoomPos<?> roomPos = (NNRoomPos<?>) pos;
			if((pos.isReady && this.room.getCurSetID() == 1) || (this.room.getCurSetID() > 1 && pos.pid != 0)){
				this.setPosPlaying(pos.posID, true);
				roomPos.setPlayTheGame(true);
			}
		}
		
		// 洗底牌
		this.setCard = new NNSetCard(this);
		for (int i = 0; i < this.room.geXiPaiPidList().size(); i++) {
			this.setCard.onXiPai();
		}
		this.room.clearXiPaiPidList();
		
		//对每个位置的人设置牌
		int index = this.room.getCurSetID();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			index = (index+1)%this.room.getPlayerNum();
//			if(!this.playingList.get(index)) continue;
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(index);
			//如果是DEBUG模式发送神牌
			if (Config.DE_DEBUG()) {
				roomPos.init(hMap.get(index),null,0);
			} else {
				roomPos.init(this.setCard.popList(this.room.maxCardCount));   
			}
		}
		
		this.status = getStartStatus();
		this.startMS = CommTime.nowMS();
		this.setDefeault();

		//开始发牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			this.room.notify2Pos(i, SNN_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
		}
		this.room.getPosMgr().setAllLatelyOutCardTime();
		this.room.getTrusteeship().setTrusteeshipState(TrusteeshipState.Normal);
	}

	

	/**
	 * 局结束
	 */
	public void endSet() {
		
		if (this.status == NN_GameStatus.NN_GAME_STATUS_RESULT)
			return;
		
		this.setStatus(NN_GameStatus.NN_GAME_STATUS_RESULT);
		
		this.calcPoint();
		
		ArrayList<ArrayList<Byte>> cards = new ArrayList<ArrayList<Byte>> ();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			
				NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
				cards.add(roomPos.getNotifyCard(roomPos.pid));
			
		}
		// 广播
		this.room.notify2All(SNN_SetEnd.make(this.room.getRoomID(), this.status.value(), this.startMS, this.crawTypeList, this.pointList, cards));
	}
	
	
	//设置所有玩家都准备进行下一场游戏
	public void setAllGameReady(boolean flag) {
		if(this.room.getCurSetID() >= this.room.cfg.setCount) return;
		for (RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList) {
			if (pos.pid != 0) {
				pos.setGameReady(flag);
				if(flag) pos.clearLatelyOutCardTime();
			}
		}
	}
	
	/**
	 * 结算积分
	 */
	public void calcPoint(){
		HashMap<String, Object> map = new HashMap<String,  Object>();
		map.put("roomID", room.getRoomID());
		map.put("setID", this.room.getCurSetID());
		GameSetBO gameSetBO =  BM.getBM(GameSetBO.class).findOne(map);
		this.bo = gameSetBO == null ? new GameSetBO() : gameSetBO;
		if(gameSetBO == null){
			bo.setRoomID(room.getRoomID());
			bo.setSetID(this.room.getCurSetID());
		}
		
		this.resultCalc();
		
		
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			NNRoom_PosEnd posEnd = roomPos.calcPosEnd();
			goldEnd(i, this.pointList.get(i));
			
			this.setEnd.posResultList.add(posEnd);
		}
		
		room.getPosMgr().setAllLatelyOutCardTime();
		
		
		this.setEnd.endTime = CommTime.nowSecond();
		
		NNRoom_SetEnd lSetEnd = this.getNotify_setEnd();
		
		String gsonSetEnd = new Gson().toJson(lSetEnd);
		bo.setDataJsonRes(gsonSetEnd);
		bo.setEndTime(setEnd.endTime);
		if (gameSetBO != null) {
			bo.saveAll_sync();
		} else {
			bo.insert_sync();
		}
		
	}
	
	
	/**
	 * 练习场结算
	 */
	private void goldEnd (int posID,int shui) {
		if (room.getPrizeType() == PrizeType.Gold) {
			NNRoomPos<?> pos =   (NNRoomPos<?>) this.room.getPosMgr().getPos(posID);
			if (!RobotMgr.getInstance().isRobot((int) pos.pid)) {
				Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
				player.getFeature(PlayerCurrency.class).goldRoomEnd(shui,room.getBaseMark(),ItemFlow.CreateRoom_NN,GameType.NN.value());
			} else {
				RobotMgr.getInstance().freeRobot((int) pos.pid);
			}
		}
	}
	


	/**
	 * 获取通知设置
	 * @param pid 用户ID
	 * @return
	 */
	public NNRoom_Set getNotify_set(long pid) {
		NNRoom_Set ret = new NNRoom_Set();
		ret.setID = this.room.getCurSetID();
		ret.startTime = this.startMS;
		ret.sendCardNumber  = this.getSendCardNumber();
		// 每个玩家的牌面
		ret.posInfo = new ArrayList<>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			BaseRoom_Pos room_Pos = this.room.getPosMgr().getNotify_PosList().get(i);
			NNRoomSet_Pos roomSet_Pos = new NNRoomSet_Pos();
			roomSet_Pos.posID = room_Pos.pos;
			roomSet_Pos.pid = room_Pos.pid;
			roomSet_Pos.cards = roomPos.getNotifyCard(pid);
			roomSet_Pos.checkCard = this.checkCardList.get(i);
			roomSet_Pos.openCard = this.openCardList.get(i);
			roomSet_Pos.addBet = this.betList.get(i);
			roomSet_Pos.isPlaying = this.playingList.get(i);
			roomSet_Pos.crawType = this.crawTypeList.get(i);
			roomSet_Pos.point = this.pointList.get(i);
			
			ret.posInfo.add(roomSet_Pos);
		}
		ret.maxBet = this.getTuZhuPoint(pid);
		ret.backerPos = this.getBackerPos();
		ret.isRandBackerPos = this.isRandBackPos();
		ret.callbackerList= this.callbackerList;
		ret.state = this.status.value();
		return ret;
	}
	
	/**
	 * 获取通知设置结束
	 * @return
	 */
	public NNRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	
	
	//设置那些玩家在游戏中
	public void setPosPlaying(int pos, boolean flag){
		playingList.set(pos, flag);
	}
	
	//托管
	public void roomTrusteeship(int pos) {
		
		if(!this.room.getPosMgr().notAllTrusteeship() && CommTime.nowMS() - this.startMS >= WAITTRUSTEESHIPTIME) 
			return;
		
		if(!this.playingList.get(pos)) return;
		
		NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(pos);
		if(!(roomPos.isTrusteeship() || roomPos.isRobot())) return;
		
		switch (this.status) {
		case NN_GAME_STATUS_HOG:
				
			if(this.getCallbackerNum(pos) < 0) {
				int callBackNum = 0;
				if(roomPos.isRobot() && this.room.getPrizeType() ==  PrizeType.Gold) 
					callBackNum = (int) ((this.room.cfg.maxNum + 2) * Math.random());
				this.setCallBacker(pos, callBackNum);
				this.room.notify2All(SNN_CallBacker.make(this.room.getRoomID(), pos, callBackNum));
			}
				
			
			if(this.getPlayingCount() == this.callbackerList.size()){
				this.onHogEnd();
			}
			break;	
		case NN_GAME_STATUS_BET:
			int endPoint = this.room.endPointList[this.room.cfg.endPoints];
			
			if(this.getBackerPos() == pos) break;
			if(this.betList.get(pos) > 0 ) break;
			
			int addBet = endPoint/2;
			
			if(roomPos.isRobot() && this.room.getPrizeType() ==  PrizeType.Gold) 
				addBet = Math.random() > 0.5f ? endPoint : endPoint/2;
			
			
			this.betList.set(pos, addBet);
			
			this.room.notify2All(SNN_AddBet.make(this.room.getRoomID(), pos, addBet));
				
			if(this.cheakAllBet()){
				this.onBetEnd();
			}
			break;
		case NN_GAME_STATUS_SENDCARD_SECOND:
			
			if(!this.checkCardList.get(pos)) this.checkCardList.set(pos, true);
			if(!this.openCardList.get(pos)){
				this.openCardList.set(pos, true);
				this.room.notify2All(SNN_OpenCard.make(this.room.getRoomID(), pos, false, new  ArrayList<Byte>()));
			}
				
			if(this.cheakAllOpenCard()){
				this.onSendCardEnd();
			}
			break;
		case NN_GAME_STATUS_RESULT:
			
			if(!roomPos.isGameReady()){
				roomPos.setGameReady(true);
				roomPos.clearLatelyOutCardTime();
			}
			
			break;
		default:
			break;
		}
	}
	
		
	//翻牌
	public void onOpenCard(WebSocketRequest request, CNN_OpenCard openCard){
		if(this.getStatus() != NN_GameStatus.NN_GAME_STATUS_SENDCARD_SECOND){
			request.error(ErrorCode.NotAllow, "onAddScore is not NN_GameStatus.NN_GAME_STATUS_SendCard error " + this.getStatus());
			return;
		}
		
		if(this.openCardList.get(openCard.pos)){
			request.error(ErrorCode.NotAllow, "onAddScore is alary opend  error " + openCard.pos);
			return;
		}
		
		request.response();
		this.openCardList.set(openCard.pos, true);
		
		if (openCard.isSelectCard) {
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(openCard.pos);
			if(this.checkCardList(openCard.pos, openCard.cardList)) 
				roomPos.init(openCard.cardList);
		}
		
		this.room.notify2All(SNN_OpenCard.make(this.room.getRoomID(), openCard.pos, openCard.isSelectCard, openCard.cardList));
		if(this.cheakAllOpenCard()){
			this.onSendCardEnd();
		}
	}

	//翻牌
	public void onCheckCard(WebSocketRequest request, CNN_CheckCard checkCard){
		if(this.getStatus() != NN_GameStatus.NN_GAME_STATUS_SENDCARD_SECOND){
			request.error(ErrorCode.NotAllow, "onAddScore is not NN_GameStatus.NN_GAME_STATUS_SendCard error " + this.getStatus());
			return;
		}
		
		if(this.checkCardList.get(checkCard.pos)){
			request.error(ErrorCode.NotAllow, "onAddScore is alary checkCard  error " + checkCard.pos);
			return;
		}
		request.response();
		this.checkCardList.set(checkCard.pos, true);
	}	
	
	//当前几个人在玩
	public int getPlayingCount(){
		int count = 0;
		for(boolean flag : this.playingList){
			if(flag) count++;
		}
		return count;
	}
	
	//是否所有玩家都下注
	public boolean cheakAllBet(){
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if( i == this.getBackerPos() ) continue;
			if(this.playingList.get(i) && this.betList.get(i) <= 0){
				return false;
			}
		}
		return true;
	}
	
	//是否所有玩家都开牌
	public boolean cheakAllOpenCard(){
		for(int i = 0; i < this.room.getMaxPlayerNum(); i++){
			if(this.playingList.get(i) && !this.openCardList.get(i)){
				return false;
			}
		}
		return true;
	}
	
	/*
	 * 设置是否抢庄
	 * */
	public void setCallBacker(int pos, int callBackerNum){
		boolean flag = false;
		try {
			if(this.callbackerList.size() > 0){
				for(Victory vic : this.callbackerList){
					if(null == vic) continue;
					if(pos == vic.getPos()){
						vic.setNum(callBackerNum);
						flag = true;
					}
				}
			}
			if(!flag){
				if(this.callbackerList == null) this.callbackerList = new ArrayList<Victory>();
				Victory vic = new Victory(pos, callBackerNum);
				this.callbackerList.add(vic);
			}
		} catch(Exception e){
			CommLogD.error("getCallbackerNum error:", e);
		}
		return ;
	}
	
	/*
	 * 抢庄倍数
	 * */
	@SuppressWarnings("finally")
	public int getCallbackerNum(int pos){
		int flag = -1;
		try {
			if(this.callbackerList.size() <= 0) return flag;
			for(Victory vic: this.callbackerList){
				if(null == vic) continue;
				if(vic.getPos() == pos){
					flag = vic.getNum();
					break;
				}
			}
//			CommLogD.info("getCallbackerNum num:%s ,pos:%s", flag, pos);
//			if(this.callbackerList.size() > 0) {
//				CommLogD.info("this.callbackerList.toString():%s", this.callbackerList.toString());
//			}
		} catch(Exception e){
			CommLogD.error("getCallbackerNum error:", e);
		} finally {
			return flag;
		}
	}
	
	//有没有抢庄的
	@SuppressWarnings("finally")
	public int getCallBackerCount(){
		int count = 0;
		try {
			if(this.callbackerList.size() <= 0) return count;
			for(Victory vic: this.callbackerList){
				if(null == vic) continue;
				if(vic.getNum() >= 1){
					count++;
				}
			}
		} catch(Exception e){
			CommLogD.error("getCallBackerCount error:", e);
		} finally {
			return count;
		}
	}
	
	//获取阶段时间
	public int getWaitTimeByStatus() {
		int waitTime  = 0;
		switch (this.status) {
		case NN_GAME_STATUS_SENDCARD_ONE:
			waitTime = 10000;
			break;
		case NN_GAME_STATUS_HOG:
			waitTime = 6000;
			break;
		case NN_GAME_STATUS_ONSURECALLBACKER:
			waitTime = 5000;
			break;
		case NN_GAME_STATUS_BET:
			waitTime = 5000;
			break;
		case NN_GAME_STATUS_SENDCARD_SECOND:
			waitTime = 15000;
			break;
		case NN_GAME_STATUS_RESULT:
			waitTime = 10000;
			break;
		default:
			break;
		}
		return waitTime;
	}
	
	/**
	 * @return backerPos
	 */
	public int getBackerPos() {
		return this.m_backerPos;
	}


	/**
	 * @param backerPos 要设置的 backerPos
	 */
	public void setBackerPos(int backerPos, boolean isRandBackerPos) {
		this.m_backerPos = backerPos;
		this.m_isRandBackPos = isRandBackerPos;
		
		if(this.getCallbackerNum(backerPos) <= 0) 
			this.setCallBacker(backerPos, 1);
	}
	
	/*
	 * 牌验证 
	 * **/
	public boolean  checkCardList(int pos, ArrayList<Byte> cardList) {
		NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(pos);
		for (Byte byte1 : cardList) {
			if (!roomPos.privateCards.contains(byte1)) {
				return false;
			}
		}
		return true;
	}
	
	
	
	//庄家确认结束
	public void  onSureCallbacker() {
		this.setStatus(NN_GameStatus.NN_GAME_STATUS_BET);
		this.sendTuZhuPoint();
	}
	
	//下注结束
	public void onBetEnd(){
		for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
			if(!this.playingList.get(i)) continue;
			if(this.getBackerPos() == i) continue;
			
			if(this.playingList.get(i) && this.betList.get(i) == 0){
				int bet = this.room.endPointList[this.room.cfg.endPoints]/2;
				this.betList.set(i, bet);
				this.room.notify2All(SNN_AddBet.make(this.room.getRoomID(), i, bet));
			}
		}
		this.setStatus(NN_GameStatus.NN_GAME_STATUS_SENDCARD_SECOND);
		
		this.room.notify2All(SNN_StatusChange.make(this.room.getRoomID(), this.getStatus().value(), this.startMS, this.getSendCardNumber(),  this.getBackerPos(), this.isRandBackPos(), 0, this.callbackerList));
	}
	
	//发牌结束
	public void onSendCardEnd(){
		for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
			if(this.playingList.get(i) && this.openCardList.get(i) == false){
				this.room.notify2All(SNN_OpenCard.make(this.room.getRoomID(), i, false, new ArrayList<Byte>()));
			}
		}
		this.endSet();
	}
	
	//在玩家中随机一个玩家位置出来
	public int getRandPos(){
		int randPos = (int) (Math.random() * this.room.getPlayingCount());
		if(!this.playingList.get(randPos)){
			for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
				randPos = (randPos+1)%this.room.getMaxPlayerNum();
				if (this.playingList.get(randPos)) {
					break;
				}
			}
		}
		return randPos;
	}
	
	//下发推注分数
	public void  sendTuZhuPoint() {
		for (int i = 0 ; i < this.room.getMaxPlayerNum(); i++) {
			NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPos(i);
			if(roomPos == null || roomPos.pid == 0) 
				continue;
			
			int point = this.getTuZhuPoint(roomPos.pid);
			
			this.room.notify2Pos(roomPos.posID, SNN_StatusChange.make(this.room.getRoomID(), this.getStatus().value(), this.startMS, 0,  this.getBackerPos(), this.isRandBackPos(), point, this.callbackerList));
		}
	}
	
	//获取推注分数
	public int getTuZhuPoint(long pid){
		int point = 0;
		NNRoomPos<?> roomPos = (NNRoomPos<?>) this.room.getPosMgr().getPosByPid(pid);
		int curSetID = this.room.getCurSetID();
//		CommLogD.info("this.room.cfg.isXianJiaTuiZhu:%s  this.getBackerPos():%d roomPos.posID:%d roomPos.point:%d  "
//				+ "!roomPos.isTuiZhu(curSetID - 1):%s curSetID:%d\n", this.room.cfg.isXianJiaTuiZhu, this.getBackerPos() , roomPos.posID , 
//				roomPos.point , !roomPos.isTuiZhu(curSetID - 1) , curSetID );
		if(this.room.cfg.isXianJiaTuiZhu > 0 && this.getBackerPos() != roomPos.posID && roomPos.point > 0  && curSetID > TUIZHUSETID
				&& !roomPos.isTuiZhu(curSetID - 1 - 1) ){
			if (this.isCanTuiZhu(roomPos.posID)) {
				int bet = this.room.endPointList[this.room.cfg.endPoints];
				point = Math.min(roomPos.point, bet * TUIZHULIST[this.room.cfg.isXianJiaTuiZhu] );
				if(point == bet || point == bet/2){
					point = 0;
				}
			}
		}
		return point;
	}
	
	
	/*
	 * 获取上一句是否是闲家 且是否赢了
	 * */
	public boolean isCanTuiZhu(int pos){
		boolean flag = false;
		NNRoomSet<?> set = this.room.getHisSet(this.room.getCurSetID() -1 -1);
		if(null == set){
			return flag;
		}
		int lastPoint = set.pointList.get(pos);
		if (set.m_backerPos != pos && lastPoint > 0) {
			flag = true;
		}
		return flag;
	}
	
	/**
	 * 设置神牌
	 */
	private void godCard () {
		List<Byte> cards1 = new ArrayList<Byte>(this.room.maxCardCount);
		cards1.add(new Byte((byte) 0x1));
		cards1.add(new Byte((byte) 0x2));
		cards1.add(new Byte((byte) 0x11));
		cards1.add(new Byte((byte) 0x03));
		cards1.add(new Byte((byte) 0x12));
		
		List<Byte> cards2 = new ArrayList<Byte>(this.room.maxCardCount);
		cards2.add(new Byte((byte) 0x19));
		cards2.add(new Byte((byte) 0x29));
		cards2.add(new Byte((byte) 0x33));
		cards2.add(new Byte((byte) 0x1a));
		cards2.add(new Byte((byte) 0x37));
		
		
		
		List<Byte> card5 = new ArrayList<Byte>(this.room.maxCardCount);
		card5.add(new Byte((byte) 0x13));
		card5.add(new Byte((byte) 0x24));
		card5.add(new Byte((byte) 0x31));
		card5.add(new Byte((byte) 0x1a));
		card5.add(new Byte((byte) 0x33));
		
		
		
		List<Byte> card6 = new ArrayList<Byte>(this.room.maxCardCount);
		card6.add(new Byte((byte) 0x26));
		card6.add(new Byte((byte) 0x15));
		card6.add(new Byte((byte) 0x24));
		card6.add(new Byte((byte) 0x03));
		card6.add(new Byte((byte) 0x04));
		
		List<Byte> card7 = new ArrayList<Byte>(this.room.maxCardCount);
		card7.add(new Byte((byte) 0x0C));
		card7.add(new Byte((byte) 0x0D));
		card7.add(new Byte((byte) 0x07));
		card7.add(new Byte((byte) 0x22));
		card7.add(new Byte((byte) 0x32));
		
		List<Byte> cards3 = new ArrayList<Byte>(this.room.maxCardCount);
		cards3.add(new Byte((byte) 0x1c));
		cards3.add(new Byte((byte) 0x2d));
		cards3.add(new Byte((byte) 0x3b));
		cards3.add(new Byte((byte) 0x4d));
		cards3.add(new Byte((byte) 0x3d));
		
		List<Byte> cards8 = new ArrayList<Byte>(this.room.maxCardCount);
		cards8.add(new Byte((byte) 0x27));
		cards8.add(new Byte((byte) 0x25));
		cards8.add(new Byte((byte) 0x35));
		cards8.add(new Byte((byte) 0x26));
		cards8.add(new Byte((byte) 0x36));

		List<Byte> cards4 = new ArrayList<Byte>();
		cards4.add(new Byte((byte) 0x22));
		cards4.add(new Byte((byte) 0x32));
		cards4.add(new Byte((byte) 0x05));
		cards4.add(new Byte((byte) 0x18));
		cards4.add(new Byte((byte) 0x28));

		
		hMap.put(0, cards1);
		hMap.put(1, cards2);
		hMap.put(2, cards3);
		hMap.put(3, cards4);
		hMap.put(4, card5);
		hMap.put(5, card6);
		hMap.put(6, card7);
		hMap.put(7, cards8);
	}


	/**
	 * @return m_isRandBackPos
	 */
	public boolean isRandBackPos() {
		return m_isRandBackPos;
	}
}
