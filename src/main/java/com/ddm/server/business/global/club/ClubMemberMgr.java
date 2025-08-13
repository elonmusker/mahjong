package com.ddm.server.business.global.club;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;
import com.ddm.common.proto.c2s.cclass.club.ClubInvitedInfo;
import com.ddm.common.proto.c2s.cclass.club.ClubPlayerInfo;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.iclass.club.SClub_CreateGameSetChange;
import com.ddm.common.proto.c2s.iclass.club.SClub_Invited;
import com.ddm.common.proto.c2s.iclass.club.SClub_PlayerInfoChange;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Maps;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.zle.bo.ClubMemberBO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 俱乐部成员
 * @author zaf
 * */

public class ClubMemberMgr {
	protected Map<Long, ClubMember>  m_ClubMemberMap = Maps.newConcurrentMap();
	
	/**
	 * 初始化
	 * */
	public void init() {
		ZleBM.getBM(ClubMemberBO.class).findAll(null,null, new AsyncCallBackTaskBase<List<ClubMemberBO>>(){

			@Override
			public void runError() {
				// TODO 自动生成的方法存根
				CommLogD.error("查询俱乐部玩家信息失败！ ");
			}

			@Override
			public void runSuc(List<ClubMemberBO> arg0) {
				CommLogD.error("查询俱乐部玩家信息成功！size =  " + arg0.size());
				int status = Club_Player_Status.PLAYER_YAOQING.value() | Club_Player_Status.PLAYER_WEIPIZHUN.value() 
						| Club_Player_Status.PLAYER_JIARU.value();
				for (ClubMemberBO clubMemberBO : arg0) {
					if ((clubMemberBO.getStatus() & status) > 0 )  {
						m_ClubMemberMap.put(clubMemberBO.getId(),new ClubMember( clubMemberBO));
					}
				}
			}
			
		});
	}
	
	/**
	 *查找 
	 * **/
	public ArrayList<ClubMember> findAll(long pid, int status, boolean isPid) {
		ArrayList<ClubMember>  clubMembers = new ArrayList<ClubMember>();
		for (ClubMember clubMember : m_ClubMemberMap.values()) {
			if (isPid && clubMember.checkPidEqual(pid) && clubMember.getStatus(status) ) {
				clubMembers.add(clubMember);
			}else if(!isPid && clubMember.getStatus(status)){
				clubMembers.add(clubMember);
			}
		}
		return clubMembers;
	}
	
	/**
	 *查找 
	 *@param status Club_Player_Status
	 * **/
	public ArrayList<ClubMember> findAll(long clubID, int status) {
		ArrayList<ClubMember>  clubMembers = new ArrayList<ClubMember>();
		for (ClubMember clubMember :  m_ClubMemberMap.values()) {
			if (clubID == clubMember.getClubID() && clubMember.getStatus(status) ) {
				clubMembers.add(clubMember);
			}
		}
		return clubMembers;
	}
	
	/**
	 * 获取当前俱乐部的管理ID链表
	 * */
	public ArrayList<Long> getMinisterList(long clubID) {
		ArrayList<Long>  ministerList = new ArrayList<Long>();
		for (ClubMember clubMember :  m_ClubMemberMap.values()) {
			if (clubID == clubMember.getClubID() && clubMember.getStatus(Club_Player_Status.PLAYER_JIARU.value()) && clubMember.isMinister() ) {
				ministerList.add(StringUtils.getPid(String.valueOf(clubMember.getClubMemberBO().getPlayerID())));
			}
		}
		return ministerList;
	}
	
	/**
	 *查找 
	 * **/
	public ClubMember find(long pid, long clubID) {
		return this.find(pid, clubID, Club_Player_Status.PLAYER_ALL);
	}
	
	/**
	 *查找 
	 * **/
	public ClubMember find(long pid, long clubID, Club_Player_Status status) {
		for (ClubMember clubMember :  m_ClubMemberMap.values()) {
			if (clubMember.checkPidEqual(pid) && clubMember.getStatus(status.value())  && clubMember.getClubID() == clubID) {
				return clubMember;
			}
		}
		return null;
	}
	

	/**
	 *通知俱乐部玩家
	 * **/
	public void notify2AllByClub(long clubID,BaseSendMsg msg)  {
		for (ClubMember clubMember :  m_ClubMemberMap.values()) {
			if (clubID == clubMember.getClubID() && clubMember.getStatus(Club_Player_Status.PLAYER_JIARU.value()) ) {
				Player tempPlayer = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(clubMember.getClubMemberBO().getPlayerID())));
        		if(null == tempPlayer ) continue;
        		tempPlayer.pushProto(msg);
			}
		}
	}
	
	/**
	 *通知俱乐部玩家 只通知管理或者创建者
	 * **/
	public void notify2AllByClub(long clubID, Club_Player_Status status , BaseSendMsg msg)  {	
		for (ClubMember clubMember :  m_ClubMemberMap.values()) {
			if (clubID == clubMember.getClubID() && clubMember.getStatus(status.value()) ) {
				if (clubMember.getClubMemberBO().getIsminister() == Club_MINISTER.Club_MINISTER_MGR.value() || clubMember.getClubMemberBO().getIsminister() == Club_MINISTER.Club_MINISTER_CREATER.value()) {
					Player tempPlayer = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(clubMember.getClubMemberBO().getPlayerID())));
	        		if(null == tempPlayer ) continue;
	        		tempPlayer.pushProto(msg);
				}
				
			}
		}
	}
	
//	public void notify2AllByClub(long clubID,int minister, BaseSendMsg msg)  {
//		this.notify2AllByClub(clubID, Club_Player_Status.PLAYER_JIARU,  msg);
//	}
	

	/**
	 * 通知修改设置
	 * */
	public void notifyRoomCountChange(long clubID, ClubCreateGameSet createGameSet){
		notify2AllByClub(clubID, Club_Player_Status.PLAYER_JIARU, /*Club_MINISTER.Club_MINISTER_MGR.value(),*/ SClub_CreateGameSetChange.make(clubID, 0 ,false , createGameSet));
	}
	
	/**
	 * 加入房间
	 * **/
	public boolean checkJoinClub(long clubID, long pid) {
		if (clubID <= 0) {
			return true;
		}
		ClubMember clubMember = this.find(pid, clubID, Club_Player_Status.PLAYER_JIARU);
		if (null == clubMember) {
			return false;
		}
		return true;
	}
	
	
	/**
	 * 更新状态  没有时插入
	 * **/
	public boolean  onJoin( Player player , long clubID){
		ClubMember clubMember = this.find(player.getPid(), clubID);
		if (null == clubMember || (null != clubMember 
				&& clubMember.getStatus(Club_Player_Status.PLAYER_JUJIE.value() | Club_Player_Status.PLAYER_TICHU.value() | Club_Player_Status.PLAYER_TUICHU.value()) )) {
			ClubMemberBO clubMemberInfo = new ClubMemberBO();
			clubMemberInfo.setClubID(clubID);
    		clubMemberInfo.setPlayerID(Integer.valueOf(StringUtils.Longid2Sortid(player.getPid()))) ;
    		clubMemberInfo.setCreattime(String.valueOf(CommTime.nowSecond()));
    		clubMemberInfo.setStatus(Club_Player_Status.PLAYER_WEIPIZHUN.value());
    		clubMemberInfo.setUpdatetime(String.valueOf( CommTime.nowSecond()));
    		clubMemberInfo.setClubRoomCard(0);
    		boolean flag = clubMemberInfo.insert_sync();
    		if (flag) {
    			clubMember = new ClubMember(clubMemberInfo);
        		m_ClubMemberMap.put(clubMemberInfo.getId(), clubMember);
			}else{
				CommLogD.error("onJoin insert ClubMemberBO fail");
				return false;
			}
    		Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubID);
    		
    		this.notify2AllByClub(clubID, Club_Player_Status.PLAYER_JIARU, /*Club_MINISTER.Club_MINISTER_MGR.value(), */
    				SClub_PlayerInfoChange.make(clubMember.getClubID(), 
    						club.getName(), 
    				new ClubPlayerInfo(player.getShortPlayer(), 
    						clubMember.getClubMemberBO().getStatus(), 
    						clubMember.getClubMemberBO().getIsminister(),
    						clubMember.getTime())));
    		
		} else {
			
			int status  = 0;
			if (clubMember.getStatus(Club_Player_Status.PLAYER_YAOQING.value())) {
				status = Club_Player_Status.PLAYER_JIARU.value();
			}else if(clubMember.getStatus(Club_Player_Status.PLAYER_WEIPIZHUN.value())){
				return false;
			}else if(clubMember.getStatus(Club_Player_Status.PLAYER_JIARU.value())){
				return false;
			} else {
				status = Club_Player_Status.PLAYER_WEIPIZHUN.value();
			}
			clubMember.setStatus(status);
		}
		
		
		return true;
	}
	
	/**
     * 更新玩家
     * */
    public boolean onInsertClubMember(long clubID, int playerID, int status, int minister ) {
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubID);
		if (null == club) {
			return false;
		}
		ClubMember tempClubMember = this.find(StringUtils.getPid(String.valueOf(playerID) ) , clubID, Club_Player_Status.valueOf(status));
		if (null != tempClubMember) {
			return false;
		}
    	ClubMemberBO clubMemberInfo = new ClubMemberBO();
		clubMemberInfo.setClubID(clubID);
		clubMemberInfo.setPlayerID(playerID) ;
		clubMemberInfo.setIsminister(minister);
		clubMemberInfo.setCreattime(String.valueOf(CommTime.nowSecond()));
		clubMemberInfo.setStatus(status);
		clubMemberInfo.setClubRoomCard(0);
		boolean flag = clubMemberInfo.insert_sync();
		if (flag) {
			ClubMember clubMember = new ClubMember(clubMemberInfo);
    		m_ClubMemberMap.put(clubMemberInfo.getId(), clubMember);
		}else{
			CommLogD.error("onInsertClubMember insert ClubMemberBO fail");
			return false;
		}
		return this.invitedPlayer(clubMemberInfo);
    }
    
    /**
     * 更新玩家
     * */
    public boolean onUpdateStatus(long id) {
    	ClubMemberBO clubMemberBO = ZleBM.getBM(ClubMemberBO.class).findOne("id", id);
    	if (null == clubMemberBO) {
			return false;
		}
    	
    	CommLogD.info("Status="+clubMemberBO.getStatus());
    	
    	int oldStatus = Club_Player_Status.PLAYER_NOMARL.value();    	
    	ClubMember clubMember = m_ClubMemberMap.get(id);
    	if (null == clubMember) {
    		clubMember = new  ClubMember(clubMemberBO);
    		if (((clubMemberBO.getStatus() & Club_Player_Status.PLAYER_YAOQING.value()) > 0 ) ||
			( clubMemberBO.getStatus() & Club_Player_Status.PLAYER_JIARU.value()) > 0 ||
			((clubMemberBO.getStatus() & Club_Player_Status.PLAYER_WEIPIZHUN.value()) > 0 ) )  {
    			m_ClubMemberMap.put(clubMemberBO.getId(), clubMember);
			}
		}else{
			oldStatus = clubMember.getStatus();
			
			CommLogD.info("oldStatus="+oldStatus);
			
			clubMember.onUpdateStatus(clubMemberBO);
			
			if (clubMember.getStatus(Club_Player_Status.PLAYER_JUJIE.value() | Club_Player_Status.PLAYER_JUJIEYAOQING.value() 
					| Club_Player_Status.PLAYER_TICHU.value() | Club_Player_Status.PLAYER_TUICHU.value() )) {
				m_ClubMemberMap.remove(clubMemberBO.getId());
			}
		}
    	if (null != clubMember) {
    		this.onGiveReward(clubMember.getStatus(), oldStatus, clubMember.getClubMemberBO().getPlayerID());
        	
    		this.notify2AllUpdateStatus(clubMember);
		}
    	
    	return this.invitedPlayer(clubMemberBO);
	}
    
    /**
     * 邀请
     * */
    public boolean invitedPlayer(ClubMemberBO clubMemberBO){
    	if (Club_Player_Status.PLAYER_YAOQING.value() == clubMemberBO.getStatus()) {
			Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubMemberBO.getClubID());
			if (null == club) {
				return false;
			}
			
			Player player = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(clubMemberBO.getPlayerID())));
			if (null == player) {
				return false;
			}
			
			ClubInvitedInfo invitedInfo = new ClubInvitedInfo();
    		invitedInfo.clubID = club.getId();
    		invitedInfo.clubsign = club.getClubListBO().getClubsign();
    		invitedInfo.clubName = club.getClubListBO().getName();
    		player.pushProto(SClub_Invited.make(invitedInfo));
		}
    	
    	this.notifyEmail(clubMemberBO.getClubID(), clubMemberBO.getPlayerID(), clubMemberBO.getStatus());
    	return true;
    }
    
    /**
     * 邮件通知
     * */
    public void notifyEmail(long clubID, int pid, int status){
    	Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubID);
		if (null == club) {
			return ;
		}
    	if ((status & Club_Player_Status.PLAYER_JIARU.value()) > 0) {
			EMailMgr.getInstance().clubJoinEMail(pid, club.getName(), Club_Player_Status.PLAYER_JIARU);
		}
    	
    	if ((status & Club_Player_Status.PLAYER_JUJIE.value()) > 0) {
    		EMailMgr.getInstance().clubJoinEMail(pid,  club.getName(), Club_Player_Status.PLAYER_JUJIE);
		}
    	
    	if ((status & Club_Player_Status.PLAYER_TICHU.value()) > 0) {
    		EMailMgr.getInstance().clubJoinEMail(pid,  club.getName(), Club_Player_Status.PLAYER_TICHU);
		}
    }
    
    /**
     * 赠送房卡
     * */
    public void onGiveReward(int newStatus, int oldStatus, int shortPid){
    	if(Club_Player_Status.PLAYER_JIARU.value() != newStatus) return;
    	if(Club_Player_Status.PLAYER_TICHU.value() == oldStatus || Club_Player_Status.PLAYER_TUICHU.value() == oldStatus){ 
    		return;
    	}
    	Player tempPlayer = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(shortPid)));
		if(null == tempPlayer ) return;
		int status = Club_Player_Status.PLAYER_TICHU.value() | Club_Player_Status.PLAYER_TUICHU.value();
		if(this.CheckStatus(shortPid, status))
			return;
		status = Club_Player_Status.PLAYER_JIARU.value() ;
		ArrayList<ClubMember> list = this.findAll(tempPlayer.getPid(), status, true );
		if (null != list && list.size() > 1) {
			return;
		}
		int count  = ClubMgr.getInstance().getClubDefaultConfig().getRewardRoomCard();
		EMailMgr.getInstance().clubRewardEMail(shortPid, count);
		
//		tempPlayer.getFeature(PlayerCurrency.class).onClubReward(count);
    }
    
    /**
     * 通知玩家状态更新
     * */
    public void  notify2AllUpdateStatus(ClubMember clubMember) {
    	if(null == clubMember) return;
    	Player tempPlayer = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(clubMember.getClubMemberBO().getPlayerID())));
		if(null == tempPlayer ){ 
			CommLogD.error("not find player plaerid="+clubMember.getClubMemberBO().getPlayerID());
			return;
		}
		
		Club club = ClubMgr.getInstance().getClubListMgr().findClub(clubMember.getClubID());
		if (null == club) {
			CommLogD.error("not find club clubid="+clubMember.getClubID());
			return;
		}
		
    	if (clubMember.getStatus(Club_Player_Status.PLAYER_JIARU.value() | Club_Player_Status.PLAYER_TUICHU.value() | Club_Player_Status.PLAYER_TICHU.value() ) ) {
    		this.notify2AllByClub(clubMember.getClubID(), 
    				SClub_PlayerInfoChange.make(clubMember.getClubID(), 
    						club.getName(), 
    						new ClubPlayerInfo(tempPlayer.getShortPlayer(), 
    								clubMember.getClubMemberBO().getStatus(), 
    								clubMember.getClubMemberBO().getIsminister(), clubMember.getTime())));
		}else{
			this.notify2AllByClub(clubMember.getClubID(), Club_Player_Status.PLAYER_JIARU, /*Club_MINISTER.Club_MINISTER_MGR.value(),*/ 
    				SClub_PlayerInfoChange.make(clubMember.getClubID(), 
    						club.getName(), 
    				new ClubPlayerInfo(tempPlayer.getShortPlayer(), 
    						clubMember.getClubMemberBO().getStatus(), 
    						clubMember.getClubMemberBO().getIsminister(), clubMember.getTime())));
		}
    	
    	tempPlayer.pushProto(SClub_PlayerInfoChange.make(clubMember.getClubID(), 
    						club.getName(), 
    						new ClubPlayerInfo(tempPlayer.getShortPlayer(), 
    								clubMember.getClubMemberBO().getStatus(), 
    								clubMember.getClubMemberBO().getIsminister(), clubMember.getTime())));
	}
    
    /**
     * 检查数据库中的某个状态的个数
     * */
    public boolean CheckStatus(int pid, int status) {
		List<ClubMemberBO> list = ZleBM.getBM(ClubMemberBO.class).findAll("playerID", pid);
		for (ClubMemberBO clubMemberBO : list) {
			if ((clubMemberBO.getStatus() & status) > 0) {
				return true;
			}
		}
		return false;
	}
    
    /**
     * 删除某一条
     * */
    public void removeClubMenber(long id) {
		m_ClubMemberMap.remove(id);
	}
}