package com.ddm.server.business.global.club;

import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;
import com.ddm.common.proto.c2s.cclass.club.ClubRoomCardAttention;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_CreateGameSetStatus;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.SClub_ClubRoomCard;
import com.ddm.common.proto.c2s.iclass.club.SClub_CreateGameSetChange;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.business.global.room.RoomKeyMgr;
import com.ddm.server.business.global.room.UselessKeyMgr;
import com.ddm.server.core.database.zle.bo.ClubListBO;
import com.ddm.server.core.logger.flow.FlowLogger;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.Hashtable;

/**
 * 俱乐部信息
 * @author zaf
 * */

public class  Club {
	protected ClubListBO  m_ClubListBO;
	
	protected Hashtable<Long, ClubCreateGameSet> m_createGamesetMap = new Hashtable<Long, ClubCreateGameSet>();
	
	public Club(ClubListBO clubListBO) {
		m_ClubListBO = clubListBO;
		
		initClub(clubListBO, true);
	}
	
	public void  onUpdateClub(ClubListBO clubListBO) {
		m_ClubListBO = clubListBO;
		
		if (null != m_createGamesetMap) {
			for (ClubCreateGameSet clubCreateGameSet : m_createGamesetMap.values()) {
				if (clubCreateGameSet.status == Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() && clubCreateGameSet.roomCard <= 0) {
					int roomCard = this.getCostRoomCard(clubCreateGameSet.bRoomConfigure);
					if (this.getRoomcard() >= roomCard && roomCard >= 0) {
						this.giveBackKey(clubCreateGameSet.getRoomKey(), clubCreateGameSet.getStatus());
						clubCreateGameSet.setRoomKey( RoomKeyMgr.getInstance().getNewKey(clubCreateGameSet.getGameType()));
						clubCreateGameSet.roomCard = roomCard;
						clubCreateGameSet.addRoomCount();
						clubCreateGameSet.createTime = CommTime.nowSecond();
						this.onConsume(roomCard, clubCreateGameSet.getItemFlow(), clubCreateGameSet.getGameType().value(), clubCreateGameSet.getRoomKey(), false) ;
						
						ClubMgr.getInstance().getClubMemberMgr().notifyRoomCountChange(this.getId(), clubCreateGameSet);
						
					} 
				}
			}
			
			this.m_ClubListBO.setCreateGameSet(getCreateGameSetString());
			this.m_ClubListBO.saveAll();
		}
		this.notifyRoomCardChange();
	}
	
	public void initClub(ClubListBO clubListBO, boolean isUpdateCreateGameSet){
		m_createGamesetMap = new Gson().fromJson(m_ClubListBO.getCreateGameSet(), new TypeToken<Hashtable<Long, ClubCreateGameSet>>() {}.getType());
		if (null == m_createGamesetMap) {
			m_createGamesetMap = new Hashtable<Long, ClubCreateGameSet>();
		}
		//分配默认创建房间的索引
		if (null != m_createGamesetMap) {
			for (ClubCreateGameSet clubCreateGameSet : m_createGamesetMap.values()) {
				if(clubCreateGameSet.roomCard >= 0){
					this.onGain(clubCreateGameSet.roomCard, clubCreateGameSet.getItemFlow(), clubCreateGameSet.getGameType().value(), clubCreateGameSet.getRoomKey(), false) ;
				}
				clubCreateGameSet.roomCard = 0;
				clubCreateGameSet.setRoomCount(0);
				this.giveBackKey(clubCreateGameSet.getRoomKey(), clubCreateGameSet.getStatus());
				if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == clubCreateGameSet.status 
						|| Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == clubCreateGameSet.status) {
					clubCreateGameSet.setRoomKey( UselessKeyMgr.getInstance().getNewKey(clubCreateGameSet.getGameType()));
				} else {
					int roomCard = this.getCostRoomCard(clubCreateGameSet.bRoomConfigure);
					if (this.getRoomcard() >= roomCard && roomCard >= 0) {
						clubCreateGameSet.setRoomKey( RoomKeyMgr.getInstance().getNewKey(clubCreateGameSet.getGameType()));
						clubCreateGameSet.roomCard = roomCard;
						clubCreateGameSet.addRoomCount();
						clubCreateGameSet.createTime = CommTime.nowSecond();
						this.onConsume(roomCard, clubCreateGameSet.getItemFlow(), clubCreateGameSet.getGameType().value(), clubCreateGameSet.getRoomKey(), false) ;
					} else {
						clubCreateGameSet.setRoomKey( UselessKeyMgr.getInstance().getNewKey(clubCreateGameSet.getGameType()));
					}
				}
			}
			
			this.m_ClubListBO.setCreateGameSet(getCreateGameSetString());
			this.m_ClubListBO.saveAll();
		}
	}
	
	
	/**
	 * 消耗房卡
	 * */
	public  int onConsume(int count, ItemFlow reason, int gameType,  String roomkey, boolean isSave){
		if(count >  this.getRoomcard()) return 0;
		int before = this.getRoomcard();
		if(isSave) 
			this.m_ClubListBO.saveRoomcard(this.getRoomcard() -  count) ;
		else 
			this.m_ClubListBO.setRoomcard(this.getRoomcard() -  count) ;
		this.writeLog(this.getId(), -count, before, before - count, reason, gameType, roomkey, ResOpType.Lose, this.m_ClubListBO.getAgentsID());
		return count;
	}
	
	/**
	 * 返回房卡
	 * */
	public int onGain(int count, ItemFlow reason, int gameType,  String roomkey, boolean isSave){
		if(count <= 0) return 0;
		int before = this.getRoomcard();
		if(isSave) 
			this.m_ClubListBO.saveRoomcard(this.getRoomcard() + count) ;
		else 
			this.m_ClubListBO.setRoomcard(this.getRoomcard() + count) ;
		this.writeLog(this.getId(), count, before, before + count, reason, gameType, roomkey, ResOpType.Fallback, this.m_ClubListBO.getAgentsID());
		return count;
	}
	
	/**
	 * 添加或者减少房卡
	 * */
	public int  onChangeRoomCard(int count) {
		if(count <= 0) return 0;
		int before = this.getRoomcard();	
		this.m_ClubListBO.saveRoomcard(this.getRoomcard() + count) ;	
		this.writeLog(this.getId(), count, before, before + count, ItemFlow.CreateClub, 0, "", ResOpType.Gain, this.m_ClubListBO.getAgentsID());
		return count;
	}

	/**
	 * 获取游戏设置
	 * **/
	public ClubCreateGameSet getCreateGameSet(long gameIndex) {
		if (null != m_createGamesetMap && m_createGamesetMap.size() > 0) {
			return m_createGamesetMap.get(gameIndex);
		}
		return null;
	}
	
	/**
	 * 根据roomkey 获取带创建的房间
	 * */
	public ClubCreateGameSet getCreateGameSet(String roomkey) {
		if (null != m_createGamesetMap  && m_createGamesetMap.size() > 0) {
			for (ClubCreateGameSet createGameSet : m_createGamesetMap.values()) {
				if (createGameSet.getRoomKey().equals(roomkey)) {
					return  createGameSet;
				}
			}
		}
		return null;
	}
	
	/**
	 * 添加游戏设置
	 * */
	public   <T> Boolean setCreateGameSet(long pid, BaseRoomConfigure bRoomConfigure){
		boolean flag = false;
		ClubCreateGameSet createGameSet;
		int roomCard = this.getCostRoomCard(bRoomConfigure);
		boolean isCreate = false;
		if (bRoomConfigure.getGameIndex() > 0) {
			createGameSet = m_createGamesetMap.get(bRoomConfigure.getGameIndex());
			
			
			if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() == createGameSet.getStatus()) {
				
				String roomKey = createGameSet.getRoomKey();
				bRoomConfigure.setRoomKey(roomKey);
				createGameSet.setbRoomConfigure(bRoomConfigure);
				
				if (createGameSet.roomCard > 0) {
					this.onGain(createGameSet.getRoomCard(), createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false) ;
					createGameSet.roomCard = 0;
					createGameSet.subRoomCount();
					ClubMgr.getInstance().dissolveRoom(createGameSet.getClubID(), createGameSet.getRoomKey(), true, false);
				}
				this.giveBackKey(roomKey, createGameSet.getStatus());
				if (this.getRoomcard() >= roomCard/* && this.checkCanCreateRoom()*/) {
					this.onConsume(roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false) ;
					createGameSet.roomCard = roomCard;
					createGameSet.addRoomCount();
					flag = true;
					
					if (StringUtils.isNotStrNull(roomKey)) {
						roomKey = RoomKeyMgr.getInstance().getFixationKey(roomKey, createGameSet.getGameType());
					} 
					if (!StringUtils.isNotStrNull(roomKey)) {
						roomKey = RoomKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
					}
					createGameSet.setRoomKey(roomKey);
				} else {
					createGameSet.setRoomKey( UselessKeyMgr.getInstance().getNewKey(bRoomConfigure.getGameType()));
				}
			}else{
				return false;
			}
		}else{
			createGameSet = new ClubCreateGameSet();
			createGameSet.setbRoomConfigure(bRoomConfigure);
			createGameSet.setStatus(Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value());
			if (this.getRoomcard() >= roomCard && this.checkCanCreateRoom()) {
				createGameSet.addRoomCount();
				createGameSet.setRoomKey( RoomKeyMgr.getInstance().getNewKey(bRoomConfigure.getGameType()));
				this.onConsume(roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false) ;
				createGameSet.roomCard = roomCard;
				createGameSet.createTime = CommTime.nowSecond();
				flag = true;
			} else {
				createGameSet.roomCard = 0;
				createGameSet.setRoomKey( UselessKeyMgr.getInstance().getNewKey(bRoomConfigure.getGameType()));
			}
			
			createGameSet.setGameIndex( CommTime.nowMS());
			m_createGamesetMap.put(createGameSet.getGameIndex(), createGameSet);
			isCreate = true;
		}
		
		m_ClubListBO.setCreateGameSet(getCreateGameSetString());
		m_ClubListBO.saveAll_sync();
		long clubID = createGameSet.getbRoomConfigure().getClubID();
		ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(clubID, Club_Player_Status.PLAYER_JIARU, /*Club_MINISTER.Club_MINISTER_MGR.value(),*/ SClub_CreateGameSetChange.make(clubID,pid, isCreate, createGameSet));
		ClubMgr.getInstance().createSetRoom(clubID, createGameSet.getGameIndex(), !flag, false);
		this.notifyRoomCardChange();
		return flag;
	}
	
	public    ClubCreateGameSet createGameSetChange(long gameIndex, int status){
		ClubCreateGameSet createGameSet = m_createGamesetMap.get(gameIndex);
		if (null == createGameSet) {
			return null;
		}
		
		if(createGameSet.roomCard > 0){ 
			this.onGain(createGameSet.roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false) ;
			createGameSet.roomCard = 0;
			createGameSet.subRoomCount();
			ClubMgr.getInstance().dissolveRoom(createGameSet.getClubID(), createGameSet.getRoomKey(), true, false);
		}
		
		boolean flag = false;
		this.giveBackKey(createGameSet.getRoomKey(), createGameSet.status);
		
		String roomkey = "";
		if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == status) {
			roomkey = UselessKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
			m_createGamesetMap.remove(gameIndex);
		}else if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() == status) {
			int roomCard = this.getCostRoomCard(createGameSet.bRoomConfigure);
			if (this.getRoomcard() >= roomCard && this.checkCanCreateRoom()) {
				flag = true;
				createGameSet.addRoomCount();
				createGameSet.roomCard = roomCard;
				createGameSet.createTime = CommTime.nowSecond();
				roomkey = RoomKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
				this.onConsume(createGameSet.roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false) ;
			}else{
				roomkey = UselessKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
			}
		}else if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == status) {
			roomkey = UselessKeyMgr.getInstance().getNewKey(createGameSet.getGameType());
		}else {
			CommLogD.error("createGameSetChange can not change");
		}
		createGameSet.setRoomKey(roomkey);
		createGameSet.status = status;
		m_ClubListBO.setCreateGameSet(getCreateGameSetString());
		m_ClubListBO.saveAll_sync();
		
		ClubMgr.getInstance().createSetRoom(createGameSet.getClubID(), createGameSet.getGameIndex(), !flag, false);
		
		this.notifyRoomCardChange();
		return createGameSet;
	}
	
	/**
	 * 根据状态返回key
	 * */
	public void giveBackKey(String roomKey, int status) {
//		if (Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value() == status 
//				|| Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DISABLE.value() == status) {
			UselessKeyMgr.getInstance().giveBackKey(roomKey);
//		} else {
			RoomKeyMgr.getInstance().giveBackKey(roomKey);
//		}
	}
	
	/**
	 * 获取当前俱乐部自动创建房间的配置个数 正常的
	 * */
	public int getCreateGameSetNormalCount() {
		int count = 0;
		if (null != m_createGamesetMap && m_createGamesetMap.size() > 0) {
			for (ClubCreateGameSet clubCreateGameSet : m_createGamesetMap.values()) {
				if (clubCreateGameSet.status == Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() && clubCreateGameSet.getRoomCount() > 0) {
					count++;
				}
			}
		}
		return count;
	}
	
	
	/**
	 * 获取正常的设置
	 * */
	public ArrayList<ClubCreateGameSet> getCreateGameSetNormal() {
		ArrayList<ClubCreateGameSet> clubCreateGameSets = new ArrayList<ClubCreateGameSet>();
		if (null != m_createGamesetMap && m_createGamesetMap.size() > 0) {
			for (ClubCreateGameSet clubCreateGameSet : m_createGamesetMap.values()) {
				if(clubCreateGameSet.status == Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_DELETE.value()) continue;
				clubCreateGameSets.add(clubCreateGameSet);
			}
		}
		return clubCreateGameSets;
	}
	
	
	/**
	 * 获取俱乐部游戏设置字符串
	 * */
	public String getCreateGameSetString(){
		if (null != m_createGamesetMap && m_createGamesetMap.size() > 0) {
			return new Gson().toJson(m_createGamesetMap);
		}
		return "";
	}
	
	/**
	 * 放回预开的房间
	 * **/
	public void gainRoomReservation(boolean isSaveNow){
		if (null != m_createGamesetMap && m_createGamesetMap.size() > 0) {
			for (ClubCreateGameSet createGameSet : m_createGamesetMap.values()) {
				if( Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value() == createGameSet.status && createGameSet.getRoomCount() > 0) {
					if(createGameSet.roomCard > 0){
						this.onGain(createGameSet.roomCard, createGameSet.getItemFlow(), createGameSet.getGameType().value(), createGameSet.getRoomKey(), false);
						createGameSet.roomCard = 0;
						createGameSet.subRoomCount();
						ClubMgr.getInstance().dissolveRoom(this.getId(), createGameSet.getRoomKey(), true, false);
					}
				}
			}
		}
		if (isSaveNow) {
			m_ClubListBO.setCreateGameSet(getCreateGameSetString());
			this.m_ClubListBO.saveAll_sync();
			this.notifyRoomCardChange();
		}
	}
	
	/**
	 * 判断是否创建的空房间已超过限制
	 * */
	public boolean checkCanCreateRoom() {
		return  getCreateGameSetNormalCount() < ClubMgr.getInstance().getClubDefaultConfig().getCreateGameSetMax();
	}
	
	/**
	 * 房卡改变通知
	 * */
	public void notifyRoomCardChange(){
		ArrayList<ClubRoomCardAttention> roomCardAttentions = new ArrayList<ClubRoomCardAttention>();
		ClubRoomCardAttention roomCardAttention = new ClubRoomCardAttention();
		roomCardAttention.clubName = this.getName();
		roomCardAttention.clubID = this.getId();
		roomCardAttention.clubsign = this.getClubsign();
		roomCardAttention.roomcard = this.getRoomcard();
		roomCardAttention.roomcardattention = m_ClubListBO.getRoomcardattention();
		roomCardAttentions.add(roomCardAttention);
		ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(this.getId(),Club_Player_Status.PLAYER_JIARU, SClub_ClubRoomCard.make(roomCardAttentions));
	}
	
	/**
	 * 获取需要的房卡数目
	 * */
	public int getCostRoomCard(BaseRoomConfigure bRoomConfigure) {
		return ClubMgr.getInstance().getCostRoomCard(bRoomConfigure);
	}
	
	/**
	 * @return m_ClubListBO
	 */
	public ClubListBO getClubListBO() {
		return m_ClubListBO;
	}

	/**
	 * @param m_ClubListBO 要设置的 m_ClubListBO
	 */
	public void setClubListBO(ClubListBO m_ClubListBO) {
		this.m_ClubListBO = m_ClubListBO;
	}
	
	public long getId() {
        return this.m_ClubListBO.getId();
    }
	
	/**
	 * @return clubsign
	 */
	public int getClubsign() {
		return this.m_ClubListBO.getClubsign();
	}
	
	/**
	 * @return roomcard
	 */
	public int getRoomcard() {
		return this.m_ClubListBO.getRoomcard();
	}
	
	/**
	 * @return name
	 */
	public String getName() {
		return this.m_ClubListBO.getName();
	}
	
	/**
     * 房卡变化写入日志
     * */
    public void  writeLog(long  clubID, int num , int before, int finalValue,  ItemFlow reason, int gameType,  String roomkey, ResOpType resOptype, String agentsID ) {
    	// 日志:消耗房卡
    	int iRoomkey = StringUtils.isNotStrNull(roomkey)  ? Integer.valueOf(roomkey) : 0;
    	int iAgentsID = StringUtils.isNotStrNull(agentsID) && StringUtils.isNumeric(agentsID)  ? Integer.valueOf(agentsID) : 0;
		FlowLogger.roomCardChargeLog(clubID, 0, 0, reason.ordinal(), 
				num, finalValue, before, 
				resOptype.ordinal(),iRoomkey,iAgentsID,  0,
				0, gameType, RechargeType.CLUB.value()
		);
	}
}