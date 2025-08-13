package com.ddm.server.business.global.club;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.club.*;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_CreateGameSetStatus;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.CardRoomMgr;
import com.ddm.server.business.global.room.RoomKeyMgr;
import com.ddm.server.business.global.room.UselessKeyMgr;
import com.ddm.server.business.global.room.base.RoomClassMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerRoom;
import com.ddm.server.core.database.zle.bo.ClubConfigBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

/**
 * 俱乐部管理
 * @author zaf
 * */

public class ClubMgr {

	private ClubConfigBO m_clubDefaultConfig;//默认俱乐部配置
    private static ClubMgr instance = new ClubMgr();
    protected ClubMemberMgr m_ClubMemberMgr;
    protected ClubListMgr   m_ClubListMgr;
    
    public static ClubMgr getInstance() {
        return instance;
    }
    
    public ClubMgr(){
    	m_clubDefaultConfig  = ZleBM.getBM(ClubConfigBO.class).findOne("id", 1);
    	m_ClubMemberMgr = new ClubMemberMgr();
    	m_ClubListMgr = new ClubListMgr();
    }
    
    
    public void init(){
    	m_ClubMemberMgr.init();
    	m_ClubListMgr.init();
    }
    
    /**
     * 通知局数变化
     * */
    public void roomSetIDChange(long clubID, long roomID, String roomKey, int setID){
    	if(clubID <= 0) return;
    	m_ClubMemberMgr.notify2AllByClub(clubID, SClub_RoomSetChange.make( clubID, roomID, roomKey, setID));
    }
    
    /**
     * 消耗房卡
     * */
    public boolean onConsume(int count, BaseRoomConfigure bRoomConfigure){
    	long clubID = bRoomConfigure.getClubID();
    	Club club = m_ClubListMgr.findClub(clubID);
    	if (null == club) {
			return false;
		}
    	
    	int roomCard = this.getCostRoomCard(bRoomConfigure);
    	ClubCreateGameSet createGameSet = club.getCreateGameSet(bRoomConfigure.getGameIndex());
    	if (null != createGameSet) {
    		if (createGameSet.roomCard == roomCard) {
    			return true;
    		}
        	
        	this.onGain(createGameSet.roomCard, bRoomConfigure);
		}else{
			CommLogD.error("onConsume not find createGameSet gameIndex = " + bRoomConfigure.getGameIndex());
		}
    	createGameSet.roomCard = count;
    	int num = club.onConsume(count, bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(),  bRoomConfigure.getRoomKey(), true);
    	
    	if(num <= 0) return false;
    	createGameSet.addRoomCount();
    	
		club.notifyRoomCardChange();
    	return true;
    }
    
    /**
     * 退回房卡 
     * */
    public int onGain(int count, BaseRoomConfigure bRoomConfigure){
    	return onGain(bRoomConfigure);
    }
    
    public int onGain(BaseRoomConfigure bRoomConfigure){
    	long clubID = bRoomConfigure.getClubID();
    	Club club = m_ClubListMgr.findClub(clubID);
    	if (null == club) {
			return 0;
		}
    	
    	ClubCreateGameSet createGameSet = club.getCreateGameSet(bRoomConfigure.getGameIndex());
    	if (null == createGameSet) {
			return 0;
		}
    	club.onGain(createGameSet.roomCard, bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(),  bRoomConfigure.getRoomKey() , true);
    	
    	club.notifyRoomCardChange();
    	return createGameSet.roomCard;
    }
    
    
    /**
     * 获取俱乐部房间
     * **/
//    @SuppressWarnings({ "rawtypes", "unchecked" })
	public ArrayList<ClubRoomInfo> onClubGetAllRoom( long pid){
    	ArrayList<ClubRoomInfo> roomList = new ArrayList<ClubRoomInfo>();
    	List<ClubMember> findHaveClubMemberBOs = m_ClubMemberMgr.findAll(pid, Club_Player_Status.PLAYER_JIARU.value(), true);
    	if (null == findHaveClubMemberBOs ) {
			return roomList;
		}
    	for (ClubMember clubMember : findHaveClubMemberBOs) {
    		roomList.addAll(onClubGetAllRoom(pid, clubMember.getClubID()));
//    		Club club = m_ClubListMgr.findClub(clubMember.getClubID());
//        	if(null == club) continue;
//        	
//    		ArrayList<RoomDelegateAbstract>  roomDelegateAbstractList =  CardRoomMgr.getInstance().getAllRoom(clubMember.getClubID());
//        	for (RoomDelegateAbstract roomDelegateAbstract : roomDelegateAbstractList) {
//        		if(null == roomDelegateAbstract) continue;
//        		String roomKey = roomDelegateAbstract.getRoomKey();
//        		if (null == RoomKeyMgr.getInstance().getGameTypeByKey(roomKey)) {
//					continue;
//				}
//    			ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
//    			clubRoomInfo.isClose = false;
//    			clubRoomInfo.clubID = clubMember.getClubID();
//    			clubRoomInfo.clubName = club.getName();
//    			clubRoomInfo.ownerID = roomDelegateAbstract.getOwnerID();
//    			clubRoomInfo.roomID = roomDelegateAbstract.getRoomID();
//    			clubRoomInfo.roomKey = roomKey;
//    			clubRoomInfo.gameType = roomDelegateAbstract.getGameType();
//    			clubRoomInfo.posList = roomDelegateAbstract.getPosMgr().getNotify_PosList();
//    			clubRoomInfo.roomCfg = roomDelegateAbstract.getRoomConfigure().getRoomCfg();
//    			clubRoomInfo.createTime = roomDelegateAbstract.getCreateSec();
//    			clubRoomInfo.setID 		= roomDelegateAbstract.getCurSetID();
//    			clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubMember.getClubID());
//    			roomList.add(clubRoomInfo);
//    		}
//        	
//        	ArrayList<ClubCreateGameSet> createGameSets = 	club.getCreateGameSetNormal();
//        	for (ClubCreateGameSet clubCreateGameSet : createGameSets) {
//				if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == clubCreateGameSet.status  || Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == clubCreateGameSet.status) {
//					continue;
//				}
//				if(clubCreateGameSet.roomCard <= 0) continue;
//				
//				RoomDelegateAbstract<?> roomDelegateAbstract = CardRoomMgr.getInstance().getRoomByKey(clubCreateGameSet.getRoomKey());
//				if (null != roomDelegateAbstract ) {
//					continue;
//				}
//				String roomKey = clubCreateGameSet.getRoomKey();
//				if (null == RoomKeyMgr.getInstance().getGameTypeByKey(roomKey)) {
//					continue;
//				}
//				ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
//				clubRoomInfo.isClose = false;
//				clubRoomInfo.roomID = clubCreateGameSet.getGameIndex();
//				clubRoomInfo.clubID = clubMember.getClubID();
//				clubRoomInfo.clubName = club.getName();
//				clubRoomInfo.ownerID = clubCreateGameSet.bRoomConfigure.getOwnerID();
//				clubRoomInfo.roomKey = roomKey;
//				clubRoomInfo.gameType = clubCreateGameSet.getGameType();
//				clubRoomInfo.posList = new ArrayList<>();
//				clubRoomInfo.createTime = clubCreateGameSet.getCreateTime();
//				clubRoomInfo.roomCfg =  clubCreateGameSet.bRoomConfigure.getRoomCfg();
//				clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubMember.getClubID());
//				clubRoomInfo.setID = 0;
//				roomList.add(clubRoomInfo);
//			}
		}
    	
    	return roomList;
    }
    
    @SuppressWarnings({ "rawtypes", "unchecked" })
	public ArrayList<ClubRoomInfo> onClubGetAllRoom( long pid, long clubID){
    	ArrayList<ClubRoomInfo> roomList = new ArrayList<ClubRoomInfo>();
    	
		Club club = m_ClubListMgr.findClub(clubID);
    	if(null == club) return roomList;
    	
		ArrayList<RoomDelegateAbstract>  roomDelegateAbstractList =  CardRoomMgr.getInstance().getAllRoom(clubID);
    	for (RoomDelegateAbstract roomDelegateAbstract : roomDelegateAbstractList) {
    		if(null == roomDelegateAbstract) continue;
    		String roomKey = roomDelegateAbstract.getRoomKey();
    		if (null == RoomKeyMgr.getInstance().getGameTypeByKey(roomKey)) {
				continue;
			}
			ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
			clubRoomInfo.isClose = false;
			clubRoomInfo.clubID = clubID;
			clubRoomInfo.clubName = club.getName();
			clubRoomInfo.ownerID = roomDelegateAbstract.getOwnerID();
			clubRoomInfo.roomID = roomDelegateAbstract.getRoomID();
			clubRoomInfo.roomKey = roomKey;
			clubRoomInfo.gameType = roomDelegateAbstract.getGameType();
			clubRoomInfo.posList = roomDelegateAbstract.getPosMgr().getNotify_PosList();
			clubRoomInfo.roomCfg = roomDelegateAbstract.getRoomConfigure().getRoomCfg();
			clubRoomInfo.createTime = roomDelegateAbstract.getCreateSec();
			clubRoomInfo.setID 		= roomDelegateAbstract.getCurSetID();
			clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubID);
			roomList.add(clubRoomInfo);
		}
    	
    	ArrayList<ClubCreateGameSet> createGameSets = 	club.getCreateGameSetNormal();
    	for (ClubCreateGameSet clubCreateGameSet : createGameSets) {
			if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == clubCreateGameSet.status  || Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == clubCreateGameSet.status) {
				continue;
			}
			if(clubCreateGameSet.roomCard <= 0) continue;
			
			RoomDelegateAbstract<?> roomDelegateAbstract = CardRoomMgr.getInstance().getRoomByKey(clubCreateGameSet.getRoomKey());
			if (null != roomDelegateAbstract ) {
				continue;
			}
			String roomKey = clubCreateGameSet.getRoomKey();
			if (null == RoomKeyMgr.getInstance().getGameTypeByKey(roomKey)) {
				continue;
			}
			ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
			clubRoomInfo.isClose = false;
			clubRoomInfo.roomID = clubCreateGameSet.getGameIndex();
			clubRoomInfo.clubID = clubID;
			clubRoomInfo.clubName = club.getName();
			clubRoomInfo.ownerID = clubCreateGameSet.bRoomConfigure.getOwnerID();
			clubRoomInfo.roomKey = roomKey;
			clubRoomInfo.gameType = clubCreateGameSet.getGameType();
			clubRoomInfo.posList = new ArrayList<>();
			clubRoomInfo.createTime = clubCreateGameSet.getCreateTime();
			clubRoomInfo.roomCfg =  clubCreateGameSet.bRoomConfigure.getRoomCfg();
			clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubID);
			clubRoomInfo.setID = 0;
			roomList.add(clubRoomInfo);
		}
		
    	
    	return roomList;
    }
    
    
    /**
     * 一键开放设置
     * */
    public void  clubCreateGameSet(WebSocketRequest request, Player player, BaseRoomConfigure bRoomConfigure) {
		Club club = m_ClubListMgr.findClub(bRoomConfigure.getClubID());
		if (null == club) {
			request.error(ErrorCode.NotAllow, "onClubSet not find club clubID = " + bRoomConfigure.getClubID());
			return;
		}
		
		ClubMember clubMember = m_ClubMemberMgr.find(player.getPid(), bRoomConfigure.getClubID(), Club_Player_Status.PLAYER_JIARU);
		if (null == clubMember) {
			request.error(ErrorCode.NotAllow, "onClubSet not find ClubMember clubID = " + bRoomConfigure.getClubID() + ", pid = " + player.getPid());
			return;
		}
		
		if (!clubMember.isMinister()) {
			request.error(ErrorCode.CLUB_NOTMINISTER, "onClubSet your is not minister");
			return;
		}
		
		if ( bRoomConfigure.getGameIndex() <= 0 && !club.checkCanCreateRoom()) {
			request.error(ErrorCode.CLUB_MAXCRATESET, "your set enough");
			return;
		}
		
		request.response();
		club.setCreateGameSet(player.getPid(),bRoomConfigure);
	}
    
    /**
     * 获取邀请列表
     * */
    public ArrayList<ClubInvitedInfo>  onClubInvited(long pid){
    	ArrayList<ClubInvitedInfo> invitedList = new ArrayList<ClubInvitedInfo>();
    	
    	
    	List<ClubMember> findHaveClubMemberBOs = m_ClubMemberMgr.findAll(pid, Club_Player_Status.PLAYER_YAOQING.value(), true);
    	if (null == findHaveClubMemberBOs ) {
			return new ArrayList<ClubInvitedInfo>();
		}
    	
    	for (ClubMember clubMember : findHaveClubMemberBOs) {
    		if (null == clubMember) {
    			CommLogD.info("onClubInvited clubMemberBO is null");
				continue;
			}
    		
    		Club club =  m_ClubListMgr.findClub(clubMember.getClubID());
    		if(null == club){
    			CommLogD.info("onClubInvited club not find id ="+clubMember.getClubID());
    			continue;
    		}
    		
    		ClubInvitedInfo invitedInfo = new ClubInvitedInfo();
    		invitedInfo.clubID = clubMember.getClubID();
    		invitedInfo.clubsign = club.getClubListBO().getClubsign();
    		invitedInfo.clubName = club.getClubListBO().getName();
    		invitedList.add(invitedInfo);
		}
    	return invitedList;
    } 
    
    /**
     * 改变玩家俱乐部状态
     * // 0x01 俱乐部为找到 0x02 俱乐部人数已满  0x04 自己加入的俱乐部数达到上限 0x08  已经在待批状态  0x10  成功进入待批   0x20 已经加入俱乐部
     * */
    public void onJoinClub(Player player, CClub_Join data){

		Club club =  m_ClubListMgr.findClub(data.clubSign);
		if(null == club){
			player.pushProto(SClub_Join.make(data.clubSign, 0x01));
			return;
		}
		
    	List<ClubMember> findHaveClubMemberBOs = m_ClubMemberMgr.findAll(player.getPid(), Club_Player_Status.PLAYER_JIARU.value() ,true);
    	if (null != findHaveClubMemberBOs && findHaveClubMemberBOs.size() >= m_clubDefaultConfig.getNumforplayer()) {
    		player.pushProto(SClub_Join.make(data.clubSign, 0x04));
			return;
		}
    	
    	
    	List<ClubMember> findClubPlayersMemberBOs = m_ClubMemberMgr.findAll(club.getId(), Club_Player_Status.PLAYER_JIARU.value());
    	int count  = 0;
    	if (null != findClubPlayersMemberBOs) {
    		count += findClubPlayersMemberBOs.size();
		}
		
    	if (club.getClubListBO().getMaxplayernum() <= count) {
    		player.pushProto(SClub_Join.make(data.clubSign, 0x02));
			return;
		}
    	
    	ClubMember clubMember = m_ClubMemberMgr.find(player.getPid(), club.getId());
    	if (null != clubMember && clubMember.getStatus(Club_Player_Status.PLAYER_JIARU.value())) {
    		player.pushProto(SClub_Join.make(data.clubSign, 0x20));
			return;
		}
    	
    	boolean flag = m_ClubMemberMgr.onJoin(player, club.getId());
    	
    	player.pushProto(SClub_Join.make(data.clubSign, flag ? 0x10 : 0x08));
    }
    
    
    /**
     * 加入预留的房间
     * */
     @SuppressWarnings("rawtypes")
	public RoomDelegateAbstract onEnterClubRoom(WebSocketRequest request,Player player, String roomkey, int posID) {
		ArrayList<ClubMember> clubMembers = m_ClubMemberMgr.findAll(player.getPid(), Club_Player_Status.PLAYER_JIARU.value(), true);
		for (ClubMember clubMember : clubMembers) {
			Club club = m_ClubListMgr.findClub(clubMember.getClubID());
			if (null == club) continue;
			ClubCreateGameSet createGameSet = club.getCreateGameSet(roomkey);
			if (null == createGameSet) continue;
			createGameSet.bRoomConfigure = RoomClassMgr.getInstance().RoomConfigure(createGameSet.bRoomConfigure, new Gson().toJson(createGameSet.bRoomConfigure.getRoomCfg()));
			RoomDelegateAbstract<?> room =  player.getFeature(PlayerRoom.class).createRoomCard(request, createGameSet.bRoomConfigure, roomkey, posID);
			if(null != room){
				return room;
			}else{
				createGameSet = club.createGameSetChange(createGameSet.getGameIndex(), createGameSet.getStatus());
				if(null != createGameSet){
					ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(club.getId(), Club_Player_Status.PLAYER_JIARU,/* Club_MINISTER.Club_MINISTER_MGR.value(), */SClub_CreateGameSetChange.make(club.getId(), player.getPid() ,false , createGameSet));
					createGameSet.bRoomConfigure = RoomClassMgr.getInstance().RoomConfigure(createGameSet.bRoomConfigure, new Gson().toJson(createGameSet.bRoomConfigure.getRoomCfg()));
					room =  player.getFeature(PlayerRoom.class).createRoomCard(request, createGameSet.bRoomConfigure, roomkey, posID);
					if (null != room) {
						return room;
					} else {
						this.dissolveRoom(club.getId(), roomkey, true, false);
						return null;
					}
				}else{
					this.dissolveRoom(club.getId(), roomkey, true, false);
					return null;
				}
			}
		}
		for (ClubMember clubMember : clubMembers) {
			Club club = m_ClubListMgr.findClub(clubMember.getClubID());
			if (null == club) continue;
			this.dissolveRoom(club.getId(), roomkey, true, false);
		}
		return null;
	}
    /**
     * 解算房间
     * */
     public void  dissolveRoom(long clubID,  String roomKey, boolean isClose, boolean isNotifyRoomCountChange) {
    	 RoomDelegateAbstract<?> roomDelegateAbstract = CardRoomMgr.getInstance().getRoomByKey(roomKey);
    	 if (null != roomDelegateAbstract &&  roomDelegateAbstract.getState() == RoomState.Init) {
			roomDelegateAbstract.doDissolveRoom();
		}
    	 roomDelegateAbstract = null;
    	 this.onClubRoomRemove(clubID, roomKey, isClose, isNotifyRoomCountChange);
	}
     
    /**
     * 房间结算或开房间
     * */
    public void onClubRoomRemove(long clubID,  String roomKey, boolean isClose, boolean isNotifyRoomCountChange) {
    	if (clubID <= 0) {
			return;
		}
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubID);
    	if (null == club) {
			return;
		}
    	
    	
		
    	ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
		clubRoomInfo.isClose = isClose;
		clubRoomInfo.clubID = clubID;
		clubRoomInfo.roomKey = roomKey;
		
		RoomDelegateAbstract<?> roomDelegateAbstract = CardRoomMgr.getInstance().getRoomByKey(roomKey);
		ClubCreateGameSet createGameSet = null;
		if (null != roomDelegateAbstract) {
			createGameSet = club.getCreateGameSet(roomDelegateAbstract.getRoomConfigure().getGameIndex());
		}
		
		if (!isClose) {
	    	if (null != roomDelegateAbstract) {
	    		clubRoomInfo.roomID = roomDelegateAbstract.getRoomID();
				clubRoomInfo.clubName = club.getName();
				clubRoomInfo.ownerID = roomDelegateAbstract.getOwnerID();
				clubRoomInfo.gameType = roomDelegateAbstract.getGameType();
				clubRoomInfo.posList = roomDelegateAbstract.getPosMgr().getNotify_PosList();
				clubRoomInfo.roomCfg = roomDelegateAbstract.getRoomConfigure().getRoomCfg();
				clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubID);
				clubRoomInfo.createTime = roomDelegateAbstract.getCreateSec();
				clubRoomInfo.setID = roomDelegateAbstract.getCurSetID();
			}
		}else{
			if (null != createGameSet) {
				createGameSet.subRoomCount();
			}
		}
		m_ClubMemberMgr.notify2AllByClub(clubID, SClub_RoomStatusChange.make( clubRoomInfo));
		
		if (null == createGameSet) {
			createGameSet = club.getCreateGameSet(roomKey);
		}
		if(null != createGameSet && isNotifyRoomCountChange) m_ClubMemberMgr.notifyRoomCountChange(clubID, createGameSet);
	}
    
    /**
     * 俱乐部房间玩家进入或者退出
     * **/
    public void onClubRoomPlayerChange(RoomDelegateAbstract<?> roomDelegateAbstract,int index){
    	if(null == roomDelegateAbstract) return;
    	long clubID = roomDelegateAbstract.getRoomConfigure().getClubID();
    	if (clubID <= 0) {
			return;
		}
    	BaseRoom_Pos pos = roomDelegateAbstract.getPosMgr().getPos(index).getNotify_PosInfo();
    	m_ClubMemberMgr.notify2AllByClub(clubID, SClub_RoomPlayerChange.make(clubID, roomDelegateAbstract.getRoomID(),roomDelegateAbstract.getRoomKey(), pos));
    	if (roomDelegateAbstract.getPosMgr().isEmpty()) {
			this.dissolveRoom(clubID, roomDelegateAbstract.getRoomKey(), true, true);
			this.createNewSetRoom(clubID, roomDelegateAbstract.getRoomConfigure().getGameIndex(), roomDelegateAbstract.getRoomKey());
		}
    }
    
    /**
     * 立即创建新房间
     * */
    public void createNewSetRoom(long clubID, long gameIndex){
    	createNewSetRoom(clubID, gameIndex, "");
    }
    
    public void createNewSetRoom(long clubID, long gameIndex, String Key) {
    	if (clubID <= 0) {
			return;
		}
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubID);
    	if (null == club) {
			return;
		}
    	
    	ClubCreateGameSet createGameSet = club.getCreateGameSet(gameIndex);
		if (null == createGameSet) return;
		
    	int roomCard = this.getCostRoomCard(createGameSet.bRoomConfigure);
		String roomkey = "";
		if (club.getRoomcard() >= roomCard) {
			createGameSet.addRoomCount();
			club.onConsume(createGameSet.roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), true) ;
			createGameSet.roomCard = roomCard;
			createGameSet.createTime = CommTime.nowSecond();
			if (StringUtils.isNotStrNull(Key)) {
				roomkey = RoomKeyMgr.getInstance().getFixationKey(Key, createGameSet.getGameType());
			} 
			if (!StringUtils.isNotStrNull(roomkey)) {
				roomkey = RoomKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
			}
		}else{
			createGameSet.roomCard = 0;
			roomkey = UselessKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
		}
		createGameSet.setRoomKey(roomkey);
		
		if(createGameSet.roomCard > 0){ 
			club.notifyRoomCardChange();
			this.createSetRoom(clubID, gameIndex, false, true);
		}
	}
    
    /**
     * 开启新房间
     * **/
    public void createSetRoom(long clubID, long gameIndex, boolean isClose, boolean isNotifyCreateChange){
    	Club club = m_ClubListMgr.findClub(clubID);
    	if (null == club) {
			return;
		}
    	ClubCreateGameSet createGameSet = club.getCreateGameSet(gameIndex);
    	if (null == createGameSet) {
			return;
		}
    	
    	if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == createGameSet.status 
    			|| Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == createGameSet.status ) {
			return;
		}
    	
    	if(createGameSet.roomCard <= 0)return;
    	String roomKey = createGameSet.getRoomKey();
		if (null == RoomKeyMgr.getInstance().getGameTypeByKey(roomKey)) {
			return;
		}
    	ClubRoomInfo clubRoomInfo = new ClubRoomInfo();
		clubRoomInfo.isClose = isClose;
		clubRoomInfo.roomID = gameIndex;
		clubRoomInfo.clubID = clubID;
		clubRoomInfo.clubName = club.getName();
		clubRoomInfo.ownerID = createGameSet.bRoomConfigure.getOwnerID();
		clubRoomInfo.roomKey = roomKey;
		clubRoomInfo.gameType = createGameSet.getGameType();
		clubRoomInfo.posList = new ArrayList<>();
		clubRoomInfo.roomCfg =  createGameSet.bRoomConfigure.getRoomCfg();
		clubRoomInfo.ministerPidList = m_ClubMemberMgr.getMinisterList(clubID);
		clubRoomInfo.createTime = createGameSet.getCreateTime();
		clubRoomInfo.setID 		=  	0;
		
		RoomDelegateAbstract<?> roomDelegateAbstract = CardRoomMgr.getInstance().getRoomByKey(createGameSet.getRoomKey());
		if(null != roomDelegateAbstract){
			clubRoomInfo.posList = roomDelegateAbstract.getPosMgr().getNotify_PosList();
			clubRoomInfo.setID = roomDelegateAbstract.getCurSetID();
		}
		
		m_ClubMemberMgr.notify2AllByClub(clubID, SClub_RoomStatusChange.make( clubRoomInfo));
		
		if(isNotifyCreateChange) m_ClubMemberMgr.notifyRoomCountChange(clubID, createGameSet);
		
    }
    
    /**
     * 获取俱乐部房卡提醒列表
     * */
    public void onGetClubRoomCardAttention(WebSocketRequest request, Player player){
    	List<ClubMember> gClubMembers = m_ClubMemberMgr.findAll(player.getPid(), Club_Player_Status.PLAYER_JIARU.value(), true);
    	if (null == gClubMembers) {
    		request.error(ErrorCode.NotAllow, "onGetClubRoomCardAttention 玩家没有加入任何俱乐部！");
			return;
		}
    	
    	ArrayList<ClubRoomCardAttention> roomCardAttentions = new ArrayList<ClubRoomCardAttention>();
    	for (ClubMember clubMember : gClubMembers) {
    		if (null == clubMember) {
    			CommLogD.info("onGetClubRoomCardAttention clubMemberBO is null");
				continue;
			}
    		Club club=  m_ClubListMgr.findClub(clubMember.getClubID());
    		if(null == club){
    			CommLogD.info("onGetClubRoomCardAttention club not find id ="+clubMember.getClubID());
    			continue;
    		}
    		

    		
    		ClubRoomCardAttention roomCardAttention  = new ClubRoomCardAttention();
    		roomCardAttention.clubName = club.getName();
    		roomCardAttention.clubID = club.getId();
    		roomCardAttention.clubsign = club.getClubsign();
    		roomCardAttention.roomcard = club.getRoomcard();
    		roomCardAttention.roomcardattention = club.getClubListBO().getRoomcardattention();
    		roomCardAttentions.add(roomCardAttention);
		}
    	request.response();
    	player.pushProto(SClub_ClubRoomCard.make(roomCardAttentions));
    }
    
    /**
     * 获取某一个俱乐部的消息
     * */
    public ClubInfo getClubInfo(long clubID) {
    	Club club=  m_ClubListMgr.findClub(clubID);
		if(null == club){
			CommLogD.info("getClubInfo club not find id ="+clubID);
			return null;
		}
		ClubInfo clubInfo = new ClubInfo();
		clubInfo.id = club.getId();
		clubInfo.clubsign = club.getClubsign();
		
		clubInfo.name = club.getClubListBO().getName();
		clubInfo.minister = club.getClubListBO().getMinister();
		clubInfo.status = club.getClubListBO().getStatus();
		clubInfo.notice = club.getClubListBO().getNotice();
		clubInfo.have_youxi = club.getClubListBO().getHave_youxi();
		clubInfo.maxplayernum = club.getClubListBO().getMaxplayernum();
		clubInfo.roomcard = club.getClubListBO().getRoomcard();
		clubInfo.roomcardattention = club.getClubListBO().getRoomcardattention();
		clubInfo.creattime = club.getClubListBO().getCreattime();
		clubInfo.distime = club.getClubListBO().getDistime();
		clubInfo.players = new ArrayList<ClubPlayerInfo>();
		

    	List<ClubMember> tempClubMemberBOs = m_ClubMemberMgr.findAll(club.getId(), Club_Player_Status.PLAYER_JIARU.value() | Club_Player_Status.PLAYER_WEIPIZHUN.value() );
    	for (ClubMember tempClubMemberBO : tempClubMemberBOs) {
    		if (null == tempClubMemberBO) {
    			CommLogD.info("onGetClubListByPlayer tempClubMemberBO is null");
				continue;
			}
    		
    		Player tempPlayer = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(tempClubMemberBO.getClubMemberBO().getPlayerID())));
    		if(null == tempPlayer ) continue;
    		clubInfo.players.add(new ClubPlayerInfo( tempPlayer.getShortPlayer(), tempClubMemberBO.getStatus(), tempClubMemberBO.getClubMemberBO().getIsminister(), tempClubMemberBO.getTime()	));
		}
    	return clubInfo;
	}
    
    
    /**
     * 获取俱乐部列表
     * */
    public void onGetClubListByPlayer(WebSocketRequest request, Player player){
    	List<ClubMember> gClubMembers = m_ClubMemberMgr.findAll(player.getPid(), Club_Player_Status.PLAYER_JIARU.value(), true);
    	if (null == gClubMembers) {
    		request.error(ErrorCode.NotAllow, "onGetClubListByPlayer 玩家没有加入任何俱乐部！");
			return;
		}
    	
    	ArrayList<ClubInfo> clubInfos = new ArrayList<ClubInfo>();
    	for (ClubMember clubMember : gClubMembers) {
    		if (null == clubMember) {
    			CommLogD.info("onGetClubListByPlayer clubMemberBO is null");
				continue;
			}
    		
    		ClubInfo clubInfo = this.getClubInfo(clubMember.getClubID());
    		if (null == clubInfo) {
				continue;
			}
        	clubInfos.add(clubInfo);
		}
    	
    	request.response(SClub_ClubList.make(clubInfos));
    }
    
    
    /**
     * 游戏关闭返回预开的房卡
     * **/
    public void onGiveBackOnGameClose(){
    	m_ClubListMgr.onGiveBackOnGameClose();
    }
    
	/**
	 * @return m_clubDefaultConfig
	 */
	public ClubConfigBO getClubDefaultConfig() {
		return m_clubDefaultConfig;
	}

	/**
	 * @return m_ClubMemberMgr
	 */
	public ClubMemberMgr getClubMemberMgr() {
		return m_ClubMemberMgr;
	}

	/**
	 * @return m_ClubListMgr
	 */
	public ClubListMgr getClubListMgr() {
		return m_ClubListMgr;
	}
	
	/**
	 * 获取需要的房卡数目
	 * */
	public int getCostRoomCard(BaseRoomConfigure bRoomConfigure) {
		
		PlayerRoom playerRoom = new PlayerRoom();
		int roomCard = playerRoom.roomCardCost(bRoomConfigure);
		return roomCard;
	}
	
	/**
	 * 判断是否是俱乐部房间
	 * */
	public GameType checkClubRoomkey(WebSocketRequest request,Player player, String roomkey) {
		ArrayList<ClubMember> clubMembers = m_ClubMemberMgr.findAll(player.getPid(), Club_Player_Status.PLAYER_JIARU.value(), true);
		for (ClubMember clubMember : clubMembers) {
			Club club = m_ClubListMgr.findClub(clubMember.getClubID());
			if (null == club) continue;
			ClubCreateGameSet createGameSet = club.getCreateGameSet(roomkey);
			if (null == createGameSet) continue;
			createGameSet.bRoomConfigure = RoomClassMgr.getInstance().RoomConfigure(createGameSet.bRoomConfigure, new Gson().toJson(createGameSet.bRoomConfigure.getRoomCfg()));
			createGameSet = club.createGameSetChange(createGameSet.getGameIndex(), createGameSet.getStatus());
			return createGameSet.getGameType();
		}
		return null;
	}
}