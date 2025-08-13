package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_Set;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.zjh.ZJH_define.ZJH_OpType;
import com.ddm.common.proto.c2s.cclass.zjh.ZJH_define.ZJH_StatusType;
import com.ddm.common.proto.c2s.iclass.zjh.*;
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
import java.util.HashMap;
import java.util.List;

/**
 * 炸金花一局游戏逻辑
 * @author zaf
 *
 */

public class ZJHRoomSet {

	public ZJHRoom<?> room = null;
	public long m_startMS = 0;
	public ZJHSetCard setCard = null;
	public ZJHRoom_SetEnd setEnd = new ZJHRoom_SetEnd();
	public GameSetBO bo = null;
	private int m_backerPos = -1 ; 			//庄家  -1:标识没有庄家
	protected int m_opPos = -1;				//操作位置
	public int m_bottomPoint = -1; 			//底注
	public SetState state = SetState.Init;	// 牌局状态
	public List<Integer> cardTypeList = new ArrayList<Integer>();   	//牌类型
	public List<Boolean> playingList  = new ArrayList<Boolean>();		//每局玩家
	public ArrayList<Integer> addScoreList = new ArrayList<Integer>(); //押注
	public ArrayList<Integer> statusCardList = new ArrayList<Integer>(); //比牌状态
	protected HashMap<Integer,List<Byte>> hMap = new HashMap<Integer, List<Byte>>();
	protected HashMap<Integer,ArrayList<Victory> > m_RecordHMap =new HashMap<Integer,ArrayList<Victory> >() ; //记录比牌输赢
	protected static final int MINSURPLUSPLAYERNUM = 2;//剩余人数结束当前局
	protected static final int ONEPLAYERPLAYINGTIME = 15000;// 每个玩家操作时间
	protected static final int INITTIME = 12000;// 初始化时间
	protected static final int WAITTRUSTEESHIPTIME = 3000;//托管延迟2s
//	protected static final int MAXTURNS = 30;//最大轮数
	protected static final int ENDSETINVALIT = 2000;//最大轮数
	protected int m_currTurns = 1;// 当前轮数
	protected int m_currTurnOpPos = -1;//当前轮其实操作位置
	protected int m_QuanYaPos = -1;//全压
	protected Victory  m_refund = new Victory();//全压退款
	protected long m_startMSGlod = 0;
	@SuppressWarnings("rawtypes")
	public ZJHRoomSet( ZJHRoom room) {
		this.room = room;
		
		for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
			this.playingList.add( false);
			this.addScoreList.add(0);
			this.cardTypeList.add(-1);
			this.statusCardList.add(0);
			this.m_RecordHMap.put(i, new ArrayList<Victory>());
		}
		
		this.m_bottomPoint =  this.room.getConfigMgr().getBottomPointList().get( this.room.cfg.dizhu);
		if(PrizeType.Gold == this.room.getPrizeType()){
			m_bottomPoint *= this.room.getBaseMark();
		}
		this.m_refund.setPos(-1);
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}
	
	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 */
	public boolean update(int sec){
		boolean isClose = false;
		
		if (this.state == SetState.Init) {
			if (CommTime.nowMS() > this.m_startMSGlod + INITTIME  && PrizeType.Gold == this.room.getPrizeType()) {
				this.state = SetState.Playing;
			}else if(PrizeType.Gold != this.room.getPrizeType()) {
				this.state = SetState.Playing;
			}
		} else if (this.state == SetState.Playing) {
			
			if (CommTime.nowMS() > this.m_startMS + ONEPLAYERPLAYINGTIME) {
				this.onPlayingTimeEnd();
			}		
			
			if(this.m_currTurns > this.room.getLunShuShangXian()){
				this.endSet();
			}
			
			if(this.getSurplusPlayerNum() < MINSURPLUSPLAYERNUM){
				this.endSet();
			}
		} else if (this.state == SetState.End) {
			//if (CommTime.nowMS() > this.m_startMS + ENDSETINVALIT) {
				isClose = true;
			//}
			
		}
		return isClose;
	}
	
	/*
	 * 时间到了操作
	 * */
	public void  onPlayingTimeEnd() {
		if(this.room.getPrizeType() != PrizeType.Gold)
			return;
		
		if(this.m_currTurns > this.room.getLunShuShangXian()){
			return;
		}
		
		if(this.getSurplusPlayerNum() < MINSURPLUSPLAYERNUM){
			return;
		}
		
		int tempPos = m_opPos;
		this.giveUp(tempPos);
		this.addOpPos();
		this.room.notify2All(SZJH_Op.make(this.room.getRoomID(), tempPos, ZJH_OpType.QiPai.value(), 0, 0, false, m_opPos, m_startMS, m_currTurns));
	}

	/*
	 * 设置默认庄家位置
	 * **/
	public  void  setDefeault(){
		if(this.room.getCurSetID() == 1){
			RoomPosDelegateAbstract<?> roomPos = this.room.getPosMgr().getPosByPid(this.room.getControllerID());
			if (null == roomPos) {
				CommLogD.error("setDefeault not find owner posinfo");
				m_backerPos = 0;
			} else {
				m_backerPos = roomPos.posID;
			}
		}else{
			m_backerPos = this.room.getCallBacker();
		}
		m_currTurnOpPos = m_opPos = m_backerPos;
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(!this.playingList.get(i)) continue;
			this.addScoreList.set(i, this.addScoreList.get(i) - this.m_bottomPoint);
		}
	}
	
	/**
	 * 结算
	 * */
	public  void resultCalc(){
		
		if(this.cardTypeList.get((int) (Math.random()*this.room.getMaxPlayerNum())) == -1){
			this.getCardTypeList();
		}
		
		for (int i = 0; i < this.room.getMaxPlayerNum() ; i++) {
			if(!this.playingList.get(i)) continue;
			if(this.cheakCardStatus(i, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value()) )
				continue;
			for (int j = 0; j < this.room.getMaxPlayerNum(); j++) {
				if(i == j) continue;
				if(!this.playingList.get(j)) continue;
				if(this.cheakCardStatus(j, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value()) )
					continue;
				
				ZJHRoomPos<?> roomPosi = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(i);
				ZJHRoomPos<?> roomPosj = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(j);
				
				if (ZJHGameLogic.CompareCard(roomPosi.privateCards, roomPosj.privateCards)) {
					this.setCardStatus(i, ZJH_StatusType.ComporeWin.value());
					this.setCardStatus(j, ZJH_StatusType.ComporeLose.value());
					
					
					this.m_RecordHMap.get(i).add(new Victory(j, ZJH_StatusType.ComporeWin.value()));
					this.m_RecordHMap.get(j).add(new Victory(i, ZJH_StatusType.ComporeLose.value()));
							
					roomPosj.addLose(1);
				}else{
					this.setCardStatus(j, ZJH_StatusType.ComporeWin.value());
					this.setCardStatus(i, ZJH_StatusType.ComporeLose.value());
					
					
					this.m_RecordHMap.get(i).add(new Victory(j, ZJH_StatusType.ComporeLose.value()));
					this.m_RecordHMap.get(j).add(new Victory(i, ZJH_StatusType.ComporeWin.value()));
							
					roomPosi.addLose(1);
				}
			}
		}
		
		for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
			if(!this.playingList.get(i)) continue;
			if(this.cheakCardStatus(i, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value()) )
				continue;
			this.addScoreList.set(i, 0);
			for (int j = 0; j <this.room.getMaxPlayerNum(); j++) {
				if(!this.playingList.get(j)) continue;
				if(i == j) continue;
				this.addScoreList.set(i, this.addScoreList.get(i) - this.addScoreList.get(j));
			}
			
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(i);
			roomPos.addWin(1);
			
			this.setCardStatus(i, ZJH_StatusType.OpenCard.value());
			
			this.room.setCallBacker(i);
			break;
		}
		
		if(this.room.cfg.xiqian){
			for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
				if(!this.playingList.get(i)) continue;
				if(!(this.cardTypeList.get(i) == ZJHGameLogic.ZJH_PAOZI || this.cardTypeList.get(i) == ZJHGameLogic.ZJH_SHUNJIN))
					continue;
				if(this.cheakCardStatus(i, ZJH_StatusType.GiveUp.value())) continue;
				int num =  this.room.getConfigMgr().getBottomPointList().get(this.room.cfg.dizhu)  * this.room.getConfigMgr().getXiQianBeiShuList().get(this.cardTypeList.get(i) - ZJHGameLogic.ZJH_SHUNJIN);
				for (int j = 0; j < this.room.getMaxPlayerNum(); j++) {
					if(!this.playingList.get(j)) continue;
					if(i == j) continue;
					this.addScoreList.set(i, this.addScoreList.get(i) + num);
					this.addScoreList.set(j, this.addScoreList.get(j) - num);
				}
			}
		}	
	}
	
	/*
	 * 获取牌型
	 * */
	public void getCardTypeList(){
		for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
			if(!this.playingList.get(i)) continue;
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(i);
			this.cardTypeList.set(i, ZJHGameLogic.GetCardType(roomPos.privateCards));
		}
		if(this.cardTypeList.size() > 0)
			CommLogD.info("getCardTypeList list:"+this.cardTypeList.toString());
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
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) pos;
			if((pos.isReady && this.room.getCurSetID() == 1) || (this.room.getCurSetID() > 1 && pos.pid != 0 && pos.isGameReady())){
				this.setPosPlaying(pos.posID, true);
				roomPos.setPlayTheGame(true);
			}
		}
		
		// 洗底牌
		this.setCard = new ZJHSetCard(this);
		// 洗底牌
		for (int i = 0; i < this.room.geXiPaiPidList().size(); i++) {
			this.setCard.onXiPai();
		}
		this.room.clearXiPaiPidList();
				
		//对每个位置的人设置牌
		int index = (int) (Math.random()*this.room.getPlayerNum());
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			index = (index+1)%this.room.getPlayerNum();
			//if(!this.playingList.get(index)) continue;
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(index);
			//如果是DEBUG模式发送神牌
			if (Config.DE_DEBUG()) {
				roomPos.init(hMap.get(index),null,0);
			} else {
				roomPos.init(this.setCard.popList(this.room.maxCardCount));   
			}
		}
		
		this.m_startMSGlod =  this.m_startMS = CommTime.nowMS();
		this.setDefeault();

		//开始发牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			this.room.notify2Pos(i, SZJH_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
		}
		this.room.getPosMgr().setAllLatelyOutCardTime();
		this.room.getTrusteeship().setTrusteeshipState(TrusteeshipState.Normal);
	}

	

	/**
	 * 局结束
	 */
	public void endSet() {
		if (this.state == SetState.End)
			return;
		this.state = SetState.End;

		this.calcPoint();
		
		ArrayList<ArrayList<Byte>> cards = new ArrayList<ArrayList<Byte>> ();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(i);
			cards.add(roomPos.getNotifyCard(roomPos.pid));
		}
		
		// 广播
		this.room.notify2All(SZJH_SetEnd.make(this.room.getRoomID(), this.state.value(), this.m_startMS, this.cardTypeList, this.addScoreList,this.statusCardList, this.m_RecordHMap, m_refund, cards));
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
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			ZJHRoomSet_Pos posEnd = roomPos.calcPosEnd();
			goldEnd(i, this.addScoreList.get(i));
			
			this.setEnd.posResultList.add(posEnd);
		}
		
		room.getPosMgr().setAllLatelyOutCardTime();
		
		
		this.setEnd.endTime = CommTime.nowSecond();
		
		ZJHRoom_SetEnd lSetEnd = this.getNotify_setEnd();
		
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
			ZJHRoomPos<?> pos =   (ZJHRoomPos<?>) this.room.getPosMgr().getPos(posID);
			if (!RobotMgr.getInstance().isRobot((int) pos.pid)) {
				Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
				player.getFeature(PlayerCurrency.class).goldRoomEnd(shui,room.getBaseMark(),ItemFlow.CreateRoom_ZJH,GameType.ZJH.value());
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
	public ZJHRoom_Set getNotify_set(long pid) {
		ZJHRoom_Set ret = new ZJHRoom_Set();
		ret.setID = this.room.getCurSetID();
		ret.startTime = this.m_startMS;
		ret.state = this.state.value();
		ret.backerPos = this.m_backerPos;
		ret.bottomPoint = this.m_bottomPoint;
		ret.opPos = this.m_opPos;
		ret.currTurns = this.m_currTurns;
		// 每个玩家的牌面
		ret.posInfo = new ArrayList<>();
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			ZJHRoomSet_Pos roomSet_Pos = this.getPosInfo(i, pid);
		
			ret.posInfo.add(roomSet_Pos);
		}
		return ret;
	}
	
	//获取每个位置信息
	public ZJHRoomSet_Pos getPosInfo(int pos, long pid){
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(pos);

		
		ZJHRoomSet_Pos posEnd =  new ZJHRoomSet_Pos();
		
		posEnd.posID = roomPos.posID;
		posEnd.pid = roomPos.pid;
		posEnd.cardList = roomPos.getNotifyCard(pid);
		posEnd.addBet = this.addScoreList.get(posEnd.posID);
		posEnd.isPlaying = this.playingList.get(posEnd.posID);
		posEnd.cardStatus = this.statusCardList.get(posEnd.posID);
		posEnd.recordList = this.m_RecordHMap.get(posEnd.posID);
		posEnd.isCallBacker = false;//this.getBackerPos() == posEnd.posID ? true : false;
		posEnd.crawType = this.cardTypeList.get(pos);
		posEnd.point = posEnd.addBet;
		return posEnd;
	}
	
	/**
	 * 获取通知设置结束
	 * @return
	 */
	public ZJHRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	
	/*
	 * 判断牌的状态
	 * **/
	public boolean cheakCardStatus(int pos , int statusType){
		int status = this.statusCardList.get(pos);
		return (status & statusType) > 0;
	}
	
	
	/*
	 * 设置牌的状态
	 * **/
	public void setCardStatus(int pos , int statusType){
		int status = this.statusCardList.get(pos);
		if(ZJH_StatusType.ComporeLose.value() == statusType  || ZJH_StatusType.ComporeWin.value() == statusType || ZJH_StatusType.GiveUp.value() == statusType){
			status = status & ZJH_StatusType.WinLoseGiveUp.value(); 
		}
		this.statusCardList.set(pos, status | statusType);
	}
	
	
	//设置那些玩家在游戏中
	public void setPosPlaying(int pos, boolean flag){
		playingList.set(pos, flag);
	}
	
	//托管
	public void roomTrusteeship(int pos) {
		if(this.room.getPrizeType() != PrizeType.Gold)
			return;
		
		if(CommTime.nowMS() <= this.m_startMS + WAITTRUSTEESHIPTIME)
			return;
		
		if(!this.playingList.get(pos)){
			return;
		}
		
		
		if(this.cheakCardStatus(pos, ZJH_StatusType.GiveUp.value() | ZJH_StatusType.ComporeLose.value())){
			return;
		}

		if (! this.cheakCardStatus(pos, ZJH_StatusType.KaiPai.value()) ) {
			if(Math.random()*100>this.room.getConfigMgr().getRobotOpenCard()){
				this.setCardStatus(pos, ZJH_StatusType.KaiPai.value());
				this.room.notify2All(SZJH_Op.make(this.room.getRoomID(), pos, ZJH_OpType.KanPai.value(), 0, 0, false, m_opPos, m_startMS, m_currTurns));
			}
		}
		
		if(pos != m_opPos){
			return;
		}
		
		if(this.m_currTurns > this.room.getLunShuShangXian()){
			return;
		}
		
		if(this.getSurplusPlayerNum() < MINSURPLUSPLAYERNUM){
			return;
		}
		
		
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(pos);
		if(!roomPos.isRobot()  ){
			this.onPlayingTimeEnd();
			return;
		}
		
		if(this.cardTypeList.get(pos) == -1){
			this.getCardTypeList();
		}
		
		int tempPos = this.randomPlayerPos();
		if(tempPos < 0){
			this.onPlayingTimeEnd();
		}else if(this.cardTypeList.get(pos) < this.cardTypeList.get(tempPos)  && Math.random()*100>this.room.getConfigMgr().getRobotQiPai()){
			this.onPlayingTimeEnd();
		}else {
			int opType = ZJH_OpType.GenZhu.value();
			int point = m_bottomPoint;
			int nextPoint = this.getNextJiaZhu() ;
			nextPoint = nextPoint > m_bottomPoint ? nextPoint : m_bottomPoint;
			boolean isKanPai = this.cheakCardStatus(pos, ZJH_StatusType.KaiPai.value());
			if(Math.random()*100 > this.room.getConfigMgr().getRobotJiaZhu() && nextPoint > m_bottomPoint){
				opType = ZJH_OpType.JiaZhu.value();
				
				point = isKanPai ? nextPoint * 2 : nextPoint;
				
				m_bottomPoint = nextPoint;
			}else{
				point = isKanPai ? m_bottomPoint * 2 : m_bottomPoint;
				
			}
			this.addScoreList.set(pos, (int) (this.addScoreList.get(pos)-point));
			this.addOpPos();
			this.room.notify2All(SZJH_Op.make(this.room.getRoomID(), pos, opType, point, 0, false, m_opPos, m_startMS, m_currTurns));
		}
	}
	
	
	//随机一个玩家的位置出来
	public int randomPlayerPos(){
		int pos  = (int) (Math.random() * this.room.getMaxPlayerNum());
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(pos);
		if(this.playingList.get(pos) && !roomPos.isRobot() && !this.cheakCardStatus(pos, ZJH_StatusType.GiveUp.value() | ZJH_StatusType.ComporeLose.value())) 
			return pos;
		for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
			pos = (pos+1)%this.room.getMaxPlayerNum();
			roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(pos);
			if(this.playingList.get(pos) && !roomPos.isRobot()&& !this.cheakCardStatus(pos, ZJH_StatusType.GiveUp.value() | ZJH_StatusType.ComporeLose.value())) 
				return pos;
		}
		return -1;
	}
	
	
	//获取下一个等级的加注
	public int getNextJiaZhu(){
		ArrayList<Integer> jiaZhuList = this.room.getConfigMgr().getRobotJiaZhuList();
		for (Integer integer : jiaZhuList) {
			if(integer * this.room.getBaseMark() > m_bottomPoint){
				return integer * this.room.getBaseMark();
			}
		}
		return  m_bottomPoint ;
	}
	
	//当前几个人在玩
	public int getPlayingCount(){
		int count = 0;
		for(boolean flag : this.playingList){
			if(flag) count++;
		}
		return count;
	}
	
	
	
	//这是该谁出牌
	public void addOpPos() {
		for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
			m_opPos = (m_opPos+1)%this.room.getMaxPlayerNum();
			if(this.playingList.get(m_opPos)  && !this.cheakCardStatus(m_opPos, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value()))
				break;
		}

		this.m_startMS = CommTime.nowMS();
		
		int tempPos = m_currTurnOpPos;	
//		while (this.cheakCardStatus(m_currTurnOpPos, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value())) {
//			m_currTurnOpPos = (m_currTurnOpPos+1)%this.room.getMaxPlayerNum();
//			while (!this.playingList.get(m_currTurnOpPos)) {
//				m_currTurnOpPos = (m_currTurnOpPos+1)%this.room.getMaxPlayerNum();
//			}
//		}
		
		if(this.cheakCardStatus(m_currTurnOpPos, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value())){
			for (int i = 0; i < this.room.getMaxPlayerNum(); i++) {
				m_currTurnOpPos = (m_currTurnOpPos+1)%this.room.getMaxPlayerNum();
				if(this.playingList.get(m_currTurnOpPos) && !this.cheakCardStatus(m_currTurnOpPos, ZJH_StatusType.ComporeLose.value() | ZJH_StatusType.GiveUp.value()))
					break;
			}
		}
		
		if(tempPos != m_currTurnOpPos) return;
		
		
		
		if(m_currTurnOpPos == m_opPos){
			m_currTurns++;
			m_currTurnOpPos = m_opPos;
		}
	}
	
	
	/**
	 * 操作
	 * */
	public void onOp(WebSocketRequest request, CZJH_Op data) {
		if(!this.playingList.get(data.pos)){
			request.error(ErrorCode.NotAllow, "do not playing pos:"+data.pos);
			return;
		}
		
		
		if(this.cheakCardStatus(data.pos, ZJH_StatusType.GiveUp.value() | ZJH_StatusType.ComporeLose.value() )){
			request.error(ErrorCode.NotAllow, "give up crad or comporelose pos:"+data.pos);
			return;
		}
		
//		if(m_QuanYaPos != -1 && data.opType != ZJH_OpType.QuanYa.value()){
//			request.error(ErrorCode.NotAllow, "you must quan ya");
//			return;
//		}
		
		boolean result = false;
		switch (ZJH_OpType.valueOf(data.opType)) {
		case QiPai:
			result =  this.onQiPai(request, data);
			break;
		case GenZhu:
		case JiaZhu:
			result =   this.onYaZhu(request, data);
			break;
		case QuanYa:
			result =   this.onQuanYa(request, data);
			break;
		case BiPai:
			result =  this.onBiPai(request, data);
			break;
		case KanPai:
			result =   this.onKanPai(request, data);
			break;
		default:
			request.error(ErrorCode.NotAllow, "do not find optype:" + data.opType);
			break;
		}
		
		request.response();
		if(!result) return;
		
		if(this.state == SetState.End) return;
		
		if(ZJH_OpType.KanPai.value() != data.opType  ) {
			if(!(m_QuanYaPos != -1 && m_QuanYaPos != data.pos ))
			this.addOpPos();
		}
		
		if(m_QuanYaPos != -1 && m_QuanYaPos != data.pos){
			this.room.notify2All(SZJH_Op.make(data.roomID, data.pos, data.opType, data.addBet, m_QuanYaPos, this.cheakCardStatus(data.pos, ZJH_StatusType.ComporeWin.value()), m_opPos, m_startMS, m_currTurns));
		}else{
			this.room.notify2All(SZJH_Op.make(data.roomID, data.pos, data.opType, data.addBet, data.comporePos, this.cheakCardStatus(data.pos, ZJH_StatusType.ComporeWin.value()), m_opPos, m_startMS, m_currTurns));
		}
		
		if(this.getSurplusPlayerNum() < MINSURPLUSPLAYERNUM){
			this.endSet();
		}
		if(this.m_currTurns > this.room.getLunShuShangXian()){
			this.endSet();
		}
		if(m_QuanYaPos != -1 && m_QuanYaPos != data.pos){
			this.endSet();
		}
	}
	
	
	/**
	 * 操作
	 * */
	public void onOpenCard(WebSocketRequest request, CZJH_OpenCard data) {
		if(!this.playingList.get(data.pos)){
			request.error(ErrorCode.NotAllow, "do not playing pos:"+data.pos);
			return;
		}
		
		if(this.cheakCardStatus(data.pos, ZJH_StatusType.OpenCard.value())){
			request.error(ErrorCode.NotAllow, "card open already pos:"+data.pos);
			return;
		}
		
		this.setCardStatus(data.pos, ZJH_StatusType.OpenCard.value());
		this.room.notify2All(SZJH_OpenCard.make(data.roomID, data.pos));
	}
	
	/*
	 * 全压
	 * */
	public boolean  onQuanYa(WebSocketRequest request, CZJH_Op data) {
		if(data.pos != m_opPos){
			request.error(ErrorCode.NotAllow, "Current position:"+m_opPos);
			return false;
		}
		
		if(this.getSurplusPlayerNum() != MINSURPLUSPLAYERNUM){
			request.error(ErrorCode.NotEnough_Currency, "player number not satisfy playernum:"+this.getSurplusPlayerNum());
			return false;
		}
		
		if(this.room.cfg.difen <= 0){
			request.error(ErrorCode.NotAllow, "difen is 0, do not quanya");
			return false;
		}
		
		boolean openCard = this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value());
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(data.pos);
		
		int point = 0;
		if (PrizeType.Gold == this.room.getPrizeType()) {
			int otherPos = this.getOtherPlayer(data.pos);
			ZJHRoomPos<?> otherRoomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(otherPos);
			
			boolean otherOpenCard = this.cheakCardStatus(otherPos, ZJH_StatusType.KaiPai.value());
			
			int myPoint = openCard ? roomPos.point/2 : roomPos.point;
			int otherPoint = otherOpenCard ? otherRoomPos.point/2 : otherRoomPos.point;
			
			point = myPoint > otherPoint ? otherPoint : myPoint;
			if(data.addBet > point){
				request.error(ErrorCode.NotEnough_Currency, "quan ya score error quanyaScore:"+point);
				return false;
			}
		} else {
			if(data.addBet != this.room.getDingZhu()  * this.room.getConfigMgr().getAddScoreAll() *(openCard ? 2 : 1)){
				request.error(ErrorCode.NotEnough_Currency, "quan ya score error quanyaScore:"+(this.room.getDingZhu()  * this.room.getConfigMgr().getAddScoreAll()));
				return false;
			}
		}
		
		
		if(m_QuanYaPos == -1){
			m_QuanYaPos = data.pos;
			m_bottomPoint = openCard ? data.addBet/2 :  data.addBet;
			m_refund.setNum(data.addBet);
		}else{
			int bottomPoint = openCard ? data.addBet/2 :  data.addBet;
			if (bottomPoint < m_bottomPoint) {
				m_refund.setPos(m_QuanYaPos);
				boolean otherOpenCard = this.cheakCardStatus(m_QuanYaPos, ZJH_StatusType.KaiPai.value());
				int num = otherOpenCard ? bottomPoint * 2 : bottomPoint;
				m_refund.setNum( m_refund.getNum() - num );
				
				this.addScoreList.set(m_QuanYaPos, this.addScoreList.get(m_QuanYaPos)+ m_refund.getNum() - num );
			}
			
			ZJHRoomPos<?> comporeRoomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(m_QuanYaPos);
			
			if (ZJHGameLogic.CompareCard(roomPos.privateCards, comporeRoomPos.privateCards)) {
				this.setCardStatus(data.pos, ZJH_StatusType.ComporeWin.value());
				this.setCardStatus(m_QuanYaPos, ZJH_StatusType.ComporeLose.value());
				
				
				this.m_RecordHMap.get(data.pos).add(new Victory(m_QuanYaPos, ZJH_StatusType.ComporeWin.value()));
				this.m_RecordHMap.get(m_QuanYaPos).add(new Victory(data.pos, ZJH_StatusType.ComporeLose.value()));
				
				comporeRoomPos.addLose(1);
			}else{
				this.setCardStatus(m_QuanYaPos, ZJH_StatusType.ComporeWin.value());
				this.setCardStatus(data.pos, ZJH_StatusType.ComporeLose.value());
				
				
				this.m_RecordHMap.get(data.pos).add(new Victory(m_QuanYaPos, ZJH_StatusType.ComporeLose.value()));
				this.m_RecordHMap.get(m_QuanYaPos).add(new Victory(data.pos, ZJH_StatusType.ComporeWin.value()));
								
				roomPos.addLose(1);
			}
		}
		
		this.addScoreList.set(data.pos, this.addScoreList.get(data.pos)-data.addBet);
		this.setCardStatus(data.pos, ZJH_StatusType.QuanYa.value());
		return true;
	}
	
	/*
	 * 跟注
	 * */
	public boolean  onYaZhu(WebSocketRequest request, CZJH_Op data) {
		if(data.pos != m_opPos){
			request.error(ErrorCode.NotAllow, "Current position:"+m_opPos);
			return false;
		}
		
		if(m_QuanYaPos != -1 ){
			request.error(ErrorCode.NotAllow, "you must quan ya");
			return false;
		}
		
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(data.pos);
		if(PrizeType.Gold == this.room.getPrizeType() &&  roomPos.point < data.addBet &&  this.room.cfg.difen > 0){
			request.error(ErrorCode.NotEnough_Currency, "Lack of money point:"+roomPos.point);
			return false;
		}
		
		boolean openCard = this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value());
		
		if(data.addBet > (openCard ? this.room.getDingZhu() * 2 : this.room.getDingZhu() ) ){
			request.error(ErrorCode.NotEnough_Currency, "add score than dingzhu :"+this.room.getDingZhu() );
			return false;
		}
		
		int bottomPoint = (int) (openCard ? m_bottomPoint * 2 : m_bottomPoint); 
		int num = this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value()) ? 2 : 1; 
		if(bottomPoint > data.addBet){
			if (PrizeType.Gold == this.room.getPrizeType() &&  roomPos.point + this.addScoreList.get(data.pos) < m_bottomPoint * num && data.addBet >= 0) {
				if(data.opType != ZJH_OpType.BiPai.value()){
					request.error(ErrorCode.NotEnough_Currency, "yazhu fail  addScore:"+data.addBet +",and bottomPoint:"+m_bottomPoint);
					return false;
				}
			} else if(PrizeType.RoomCard == this.room.getPrizeType() && this.room.cfg.difen > 0 && roomPos.point + this.addScoreList.get(data.pos) < m_bottomPoint * num && data.addBet >= 0){
				if(data.opType != ZJH_OpType.BiPai.value()){
					request.error(ErrorCode.NotEnough_Currency, "yazhu fail  addScore:"+data.addBet +",and bottomPoint:"+m_bottomPoint);
					return false;
				}
			} else {
				request.error(ErrorCode.NotEnough_Currency, "yazhu fail  addScore:"+data.addBet +",and bottomPoint:"+m_bottomPoint);
				return false;
			}
			
		}
		
		int point = openCard ? data.addBet/2 : data.addBet;
		if (point > m_bottomPoint) {
			m_bottomPoint = point;
		}
		
		this.addScoreList.set(data.pos, this.addScoreList.get(data.pos)-data.addBet);
		
		return true;
	}
	
	/*
	 * 比牌
	 * */
	public boolean  onBiPai(WebSocketRequest request, CZJH_Op data) {
		if(data.pos != m_opPos){
			request.error(ErrorCode.NotAllow, "Current position:"+m_opPos);
			return false;
		}
		
		if(m_QuanYaPos != -1 ){
			request.error(ErrorCode.NotAllow, "you must quan ya");
			return false;
		}
		
		if(data.pos == data.comporePos){
			request.error(ErrorCode.NotAllow, "do not compare owner ");
			return false;
		}
		
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(data.pos);
		
		int comporeCount = this.room.getConfigMgr().getComporeCountList().get( this.room.cfg.kebilunshu);
		int num = this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value()) ? 2 : 1; 
		if(m_currTurns < comporeCount ){
			if(PrizeType.Gold == this.room.getPrizeType()  && roomPos.point + this.addScoreList.get(data.pos) < m_bottomPoint * num ){
				if(data.opType != ZJH_OpType.BiPai.value()){
					request.error(ErrorCode.NotAllow, "do not bipai kebilunshu:"+comporeCount);
					return false;
				}
			} else if(PrizeType.RoomCard == this.room.getPrizeType() && this.room.cfg.difen > 0 && roomPos.point + this.addScoreList.get(data.pos) < m_bottomPoint * num){
				if(data.opType != ZJH_OpType.BiPai.value()){
					request.error(ErrorCode.NotAllow, "do not bipai kebilunshu:"+comporeCount);
					return false;
				}
			}else {
				request.error(ErrorCode.NotAllow, "do not bipai kebilunshu:"+comporeCount);
				return false;
			}
		}
		
		if(!this.onYaZhu(request, data)){
			return false;
		}
		
		
		ZJHRoomPos<?> comporeRoomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(data.comporePos);
		
		if (ZJHGameLogic.CompareCard(roomPos.privateCards, comporeRoomPos.privateCards)) {
			this.setCardStatus(data.pos, ZJH_StatusType.ComporeWin.value());
			this.setCardStatus(data.comporePos, ZJH_StatusType.ComporeLose.value());
			
			
			this.m_RecordHMap.get(data.pos).add(new Victory(data.comporePos, ZJH_StatusType.ComporeWin.value()));
			this.m_RecordHMap.get(data.comporePos).add(new Victory(data.pos, ZJH_StatusType.ComporeLose.value()));
					
			comporeRoomPos.addLose(1);
		}else{
			this.setCardStatus(data.comporePos, ZJH_StatusType.ComporeWin.value());
			this.setCardStatus(data.pos, ZJH_StatusType.ComporeLose.value());
			
			
			this.m_RecordHMap.get(data.pos).add(new Victory(data.comporePos, ZJH_StatusType.ComporeLose.value()));
			this.m_RecordHMap.get(data.comporePos).add(new Victory(data.pos, ZJH_StatusType.ComporeWin.value()));
					
			roomPos.addLose(1);
		}
		
		return true;
	}
	
	/*
	 * 看牌
	 * */
	public boolean  onKanPai(WebSocketRequest request, CZJH_Op data) {
		if(this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value())){
			request.error(ErrorCode.NotAllow, "card do not open  pos is :" + data.pos);
			return false;
		}
		
		this.setCardStatus(data.pos, ZJH_StatusType.KaiPai.value());
		
		return true;
	}
	/*
	 * 弃牌
	 * */
	public boolean  onQiPai(WebSocketRequest request, CZJH_Op data) {
		if(data.pos != m_opPos){
			request.error(ErrorCode.NotAllow, "Current position:"+m_opPos);
			return false;
		}
		
		if(!this.cheakCardStatus(data.pos, ZJH_StatusType.KaiPai.value())){
			request.error(ErrorCode.NotAllow, "card do not open  pos is :" + data.pos);
			return false;
		}
		
		this.giveUp(data.pos);
		
		return true;
	}
	
	/*
	 * 弃牌
	 * */
	public void giveUp(int pos){
		this.setCardStatus(pos, ZJH_StatusType.GiveUp.value());
		
		ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.room.getPosMgr().getPos(pos);
		roomPos.addLose(1);
	}
	
	//获取剩余玩家个数
	public int getSurplusPlayerNum(){
		int count = 0;
		for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
			if(!this.playingList.get(i)) continue;
			if(this.cheakCardStatus(i,  ZJH_StatusType.ComporeLose.value() |  ZJH_StatusType.GiveUp.value()))
				continue;
			count++;
		}
		return count;
	}
	
	
	/*
	 * 当只剩两个玩家的时候获取另外一个玩家
	 * */
	public int getOtherPlayer(int pos){
		int otherPos = -1;
		if(this.getSurplusPlayerNum() !=  MINSURPLUSPLAYERNUM) {
			CommLogD.error("getOtherPlayer error: have more than two player");
			return otherPos;
		}
		for(int i = 0 ; i < this.room.getMaxPlayerNum(); i++){
			if(!this.playingList.get(i)) continue;
			if(this.cheakCardStatus(i,  ZJH_StatusType.ComporeLose.value() |  ZJH_StatusType.GiveUp.value()))
				continue;
			if(pos == i) continue;
			otherPos = i;
		}
		return otherPos;
	}
	
	/**
	 * 设置神牌
	 */
	private void godCard () {
		List<Byte> cards1 = new ArrayList<Byte>(this.room.maxCardCount);
		cards1.add(new Byte((byte) 13));
		cards1.add(new Byte((byte) 58));
		cards1.add(new Byte((byte) 40));
		
		List<Byte> cards2 = new ArrayList<Byte>(this.room.maxCardCount);
		cards2.add(new Byte((byte) 26));
		cards2.add(new Byte((byte) 20));
		cards2.add(new Byte((byte) 18));
		
		List<Byte> cards3 = new ArrayList<Byte>(this.room.maxCardCount);
		cards3.add(new Byte((byte) 28));
		cards3.add(new Byte((byte) 6));
		cards3.add(new Byte((byte) 4));
		
		List<Byte> cards4 = new ArrayList<Byte>();
		cards4.add(new Byte((byte) 9));
		cards4.add(new Byte((byte) 36));
		cards4.add(new Byte((byte) 53));
		
		List<Byte> card5 = new ArrayList<Byte>(this.room.maxCardCount);
		card5.add(new Byte((byte) 24));
		card5.add(new Byte((byte) 30));
		card5.add(new Byte((byte) 43));
		
		List<Byte> card6 = new ArrayList<Byte>(this.room.maxCardCount);
		card6.add(new Byte((byte) 3));
		card6.add(new Byte((byte) 38));
		card6.add(new Byte((byte) 8));
		
		List<Byte> card7 = new ArrayList<Byte>(this.room.maxCardCount);
		card7.add(new Byte((byte) 60));
		card7.add(new Byte((byte) 5));
		card7.add(new Byte((byte) 12));
		
		List<Byte> cards8 = new ArrayList<Byte>(this.room.maxCardCount);
		cards8.add(new Byte((byte) 56));
		cards8.add(new Byte((byte) 46));
		cards8.add(new Byte((byte) 10));
		
		List<Byte> card9 = new ArrayList<Byte>(this.room.maxCardCount);
		card7.add(new Byte((byte) 50));
		card7.add(new Byte((byte) 59));
		card7.add(new Byte((byte) 23));
		
		List<Byte> cards10 = new ArrayList<Byte>(this.room.maxCardCount);
		cards8.add(new Byte((byte) 25));
		cards8.add(new Byte((byte) 29));
		cards8.add(new Byte((byte) 22));

		hMap.put(0, cards1);
		hMap.put(1, cards2);
		hMap.put(2, cards3);
		hMap.put(3, cards4);
		hMap.put(4, card5);
		hMap.put(5, card6);
		hMap.put(6, card7);
		hMap.put(7, cards8);
		hMap.put(8, card9);
		hMap.put(9, cards10);
	}

	/**
	 * @return m_backerPos
	 */
	public int getBackerPos() {
		return m_backerPos;
	}
}
