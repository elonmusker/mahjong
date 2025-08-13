package com.ddm.server.business.global.club;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import com.ddm.common.proto.c2s.cclass.club.ClubInfo;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Status;
import com.ddm.common.proto.c2s.iclass.club.CClub_Create;
import com.ddm.common.proto.c2s.iclass.club.SClub_NewClub;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Maps;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.server.core.database.zle.bo.ClubListBO;

import java.util.List;
import java.util.Map;

/*
 * 俱乐部信息
 * @author zaf
 * */

public class ClubListMgr {
	protected  Map<Long, Club>  m_ClubMap = Maps.newConcurrentMap();
	

	public Map<Long, Club> getClubMap() {
		return m_ClubMap;
	}

	public void init() {
		ZleBM.getBM(ClubListBO.class).findAll(null, null, new AsyncCallBackTaskBase<List<ClubListBO>>(){

			@Override
			public void runError() {
				// TODO 自动生成的方法存根
				CommLogD.error("查询俱乐部信息失败！ ");
			}

			@Override
			public void runSuc(List<ClubListBO> arg0) {
				CommLogD.error("查询俱乐部信息成功！ size = " + arg0.size());
				for (ClubListBO clubListBO : arg0) {
					if (clubListBO.getStatus() == Club_Status.CLUB_STATUS_CLOSE.value()) {
						continue;
					}
					m_ClubMap.put(clubListBO.getId(), new Club(clubListBO));
				}
			}
			
		});
	}
	
	/**
     * 更新距离部
     * */
    public boolean onUpdateClub(long clubID){
    	ClubListBO clubListBO = ZleBM.getBM(ClubListBO.class).findOne("id", clubID);
		if (null == clubListBO ) {
			return false;
		}
		
    	Club club = m_ClubMap.get(clubID);
    	if(null == club){
    		club = new Club(clubListBO);
    		m_ClubMap.put(clubListBO.getId(), club);
    	}else{
    		club.onUpdateClub(clubListBO);
    	}
    	
    	ClubInfo clubInfo = ClubMgr.getInstance().getClubInfo(clubID);
    	ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(clubID,  SClub_NewClub.make(clubInfo));
    	
    	if (clubListBO.getStatus() == Club_Status.CLUB_STATUS_CLOSE.value()) {
    		m_ClubMap.remove(clubListBO.getId());
		}
    	
    	return true;
    }
	
	/*
	 * 查找 
	 * **/
	public Club findClub(long clubID){
		return m_ClubMap.get(clubID);
	}
	
	public Club findClub(int clubSign){
		for (Club club : m_ClubMap.values()) {
			if (club.getClubsign() == clubSign && club.getClubListBO().getStatus() == Club_Status.CLUB_STATUS_OPEN.value()) {
				return club;
			}
		}
		return null;
	}
	   
    /**
     * 游戏关闭返回预开的房卡
     * **/
    public void onGiveBackOnGameClose(){
    	for (Club club : m_ClubMap.values()) {
    		club.gainRoomReservation(true);
		}
    }
    
    /**
     * 创建club
     * */
    public boolean onClubCreate(CClub_Create data, int playerID) {
		ClubListBO clubListBO  = new ClubListBO();
		clubListBO.setName(data.clubName);
		clubListBO.setRoomcardattention(data.roomCardAttention);
		clubListBO.setHave_youxi(data.gameTypeList);
		clubListBO.setStatus(Club_Status.CLUB_STATUS_OPEN.value());
		clubListBO.setClubsign((int)((Math.random()*9+1)*100000));
		clubListBO.setCreattime(""+CommTime.nowSecond());
		clubListBO.setMaxplayernum(ClubMgr.getInstance().getClubDefaultConfig().getMaxplayernum());
		clubListBO.insert_sync();
		
		long clubID = clubListBO.getId();
		Club club = new Club(clubListBO);
		m_ClubMap.put(clubListBO.getId(), club);
		
		ClubMgr.getInstance().getClubMemberMgr().onInsertClubMember(clubListBO.getId(), playerID, Club_Player_Status.PLAYER_JIARU.value(), Club_MINISTER.Club_MINISTER_CREATER.value());
		
		ClubInfo clubInfo = ClubMgr.getInstance().getClubInfo(clubID);
    	ClubMgr.getInstance().getClubMemberMgr().notify2AllByClub(clubID,  SClub_NewClub.make(clubInfo));
		
    	return true;
	}
}