package com.ddm.server.business.global.club;

import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.core.database.zle.bo.ClubMemberBO;

/*
 * 俱乐部成员
 * @author zaf
 * */

public class ClubMember {
	protected ClubMemberBO  m_ClubMemberBO;
	
	public ClubMember(ClubMemberBO clubMemberBO) {
		this.onUpdateStatus(clubMemberBO);
	}
	
	public void  onUpdateStatus(ClubMemberBO clubMemberBO) {
		m_ClubMemberBO = clubMemberBO;
	}

	/**
	 * 获取玩家pid
	 * */
	public boolean checkPidEqual(long pid){
		if (Integer.valueOf(StringUtils.Longid2Sortid(pid)) == m_ClubMemberBO.getPlayerID()) {
			return true;
		}
		return false;
	}
	
	/**
	 * @return m_ClubMemberBO
	 */
	public ClubMemberBO getClubMemberBO() {
		return m_ClubMemberBO;
	}


	public  void setClubMemberBO(ClubMemberBO clubMemberBO) {
		this.m_ClubMemberBO = clubMemberBO;
	}
	
	public long getId() {
        return this.m_ClubMemberBO.getId();
    }
	
	/**
	 * @return clubID
	 */
	public long getClubID() {
		return this.m_ClubMemberBO.getClubID();
	}
	
	/**
	 * @return status
	 */
	public boolean getStatus(int status) {
		return (this.m_ClubMemberBO.getStatus() & status) > 0;
	}
	
	public int getStatus() {
		return this.m_ClubMemberBO.getStatus() ;
	}
	
	/**
	 * @param status 要设置的 status
	 */
	public void setStatus(int status) {
		int oldStatus = this.getStatus();
		this.m_ClubMemberBO.setStatus(status);
		
		if (Club_Player_Status.PLAYER_TUICHU.value() == status || status ==  Club_Player_Status.PLAYER_TICHU.value()) {
			this.m_ClubMemberBO.setDeletetime(String.valueOf(CommTime.nowSecond()));
		}else if(Club_Player_Status.PLAYER_WEIPIZHUN.value() == status){ 
			this.m_ClubMemberBO.setCreattime(String.valueOf(CommTime.nowSecond()));
		}else {
			this.getClubMemberBO().setUpdatetime(String.valueOf( CommTime.nowSecond()));
		}
		
		ClubMemberMgr clubMemberMgr = ClubMgr.getInstance().getClubMemberMgr();
		
		clubMemberMgr.onGiveReward(status,oldStatus, this.getClubMemberBO().getPlayerID());
		
		clubMemberMgr.notify2AllUpdateStatus(this);
		
		this.getClubMemberBO().setClubRoomCard(0);
		this.getClubMemberBO().saveAll_sync();
		
		if (Club_Player_Status.PLAYER_JUJIE.value() == status ||Club_Player_Status.PLAYER_TUICHU.value() == status || status ==  Club_Player_Status.PLAYER_TICHU.value() || Club_Player_Status.PLAYER_JUJIEYAOQING.value() == status) {
			clubMemberMgr.removeClubMenber(this.getId());
		}
		
		clubMemberMgr.notifyEmail(this.getClubMemberBO().getClubID(), this.getClubMemberBO().getPlayerID(), this.getClubMemberBO().getStatus());
	}
	

	public  void setImage(String image) {
		this.m_ClubMemberBO.setImage( this.m_ClubMemberBO.getImage() + image);
		this.m_ClubMemberBO.saveAll();
	}
	
	/**
	 * @return isminister
	 */
	public boolean isMinister() {
		return Club_MINISTER.Club_MINISTER_MGR.value() == this.m_ClubMemberBO.getIsminister();
	}
	
	/**
	 * 根据传入的值返回时间
	 * */
	public int getTime(){
		String time = "";
		if (Club_Player_Status.PLAYER_TUICHU.value() == this.getStatus() || Club_Player_Status.PLAYER_TICHU.value() == this.getStatus()) {
			time = this.m_ClubMemberBO.getDeletetime();
		} else if(Club_Player_Status.PLAYER_WEIPIZHUN.value() == this.getStatus()){
			time =  this.m_ClubMemberBO.getCreattime();
		}else{
			time =  this.m_ClubMemberBO.getUpdatetime();
		}
		int iTime = 0;
		if (StringUtils.isNotStrNull(time)) {
			iTime = Integer.valueOf(time);
		}
		return iTime;
	}
	
	/**
	 * @param isminister 要设置的 isminister
	 */
	public void setIsminister(int isminister) {
		this.m_ClubMemberBO.setIsminister(isminister);
		this.m_ClubMemberBO.saveAll_sync();
		ClubMemberMgr clubMemberMgr = ClubMgr.getInstance().getClubMemberMgr();
		clubMemberMgr.notify2AllUpdateStatus(this);
	}
}