package com.ddm.server.business.player.feature;

import com.ddm.common.proto.c2s.cclass.AgentsInfo;
import com.ddm.common.proto.c2s.iclass.SPlayer_AgentsInfo;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.database.zle.bo.AgentsInformationBO;
import com.ddm.server.core.database.zle.bo.ApplyAgencyBO;
import com.ddm.server.core.database.zle.bo.VicePresidentBO;

import java.util.HashMap;

/**
 * 玩家代理
 * @author Huaxing
 *
 */
public class PlayerAgency extends Feature{

	public PlayerAgency(Player player) {
		super(player);
	}
	@Override
	public void loadDB() {
		
	}

	/**
	 * 申请代理
	 * @param request
	 */
	public void applyAgency(WebSocketRequest request,String agencyName,long agencyPhone) {
		ApplyAgencyBO applyAgencyBO = ZleBM.getBM(ApplyAgencyBO.class).findOne("pid",this.player.getPid());
		if (null == applyAgencyBO) {
			ApplyAgencyBO applyAgency = new ApplyAgencyBO();
			applyAgency.setPid(this.player.getPid());
			applyAgency.setAccountID(this.player.getAccountID());
			applyAgency.setNickName(this.player.getName());
			applyAgency.setRealName(agencyName);
			applyAgency.setPhone(agencyPhone);
			applyAgency.setApplyTime(CommTime.nowSecond());
			applyAgency.setFamilyID(this.player.getFamiliID());
			applyAgency.setOnelevelAgentsId(this.player.getOnelevel_agents_id());
			applyAgency.setTopAgentsId(this.player.getTop_agents_id());
			applyAgency.setReferer(this.player.getReferer());
			applyAgency.insertZle();
			request.response();
		} else {
			applyAgencyBO.setRealName(agencyName);
			applyAgencyBO.setPhone(agencyPhone);
			applyAgencyBO.setFamilyID(this.player.getFamiliID());
			applyAgencyBO.setOnelevelAgentsId(this.player.getOnelevel_agents_id());
			applyAgencyBO.setTopAgentsId(this.player.getTop_agents_id());
			applyAgencyBO.setReferer(this.player.getReferer());
			applyAgencyBO.saveAll();
			request.response();
		}
	}
	
	public void agentsInfo(WebSocketRequest request) {
		AgentsInfo aInfo = agency();
		if (null == aInfo) {
			request.error(ErrorCode.NotAllow, "not AgentsInfo");
			return;
		}
		request.response(SPlayer_AgentsInfo.make(aInfo));
	}
	
	
	public AgentsInfo agency () {
		if (this.player.getReferer() > 0) {
			PlayerBO playerBO = BM.getBM(PlayerBO.class).findOne("accountID",this.player.getReferer());
			if (null == playerBO) {
				return getFamilyID();
			}
			String pidStr = StringUtils.Longid2Sortid(playerBO.getId());
			VicePresidentBO vPresidentBO = ZleBM.getBM(VicePresidentBO.class).findOne("playerID",pidStr);
			if (vPresidentBO != null) {
				HashMap<String, Object> conditions = new HashMap<String, Object>();
				conditions.put("agentsID", vPresidentBO.getId());
				conditions.put("level", 4);
				AgentsInfo referer = getAgentsList(conditions);
				if (null == referer) {
					return getFamilyID();
				} else {
					return referer;
				}
				
			} else {
				return getFamilyID();
			}
		} else {
			return getFamilyID();
		}
		
	}
	
	public AgentsInfo getFamilyID () {
		AgentsInfo family = null;
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		if (this.player.getFamiliID() == 10001L) {
			conditions.put("id", 1);
			family = getAgentsList(conditions);
			if (null == family)
				return getOnelevel();
		} else if (this.player.getFamiliID() == 10002L) {
			conditions.put("id", 1);
			family = getAgentsList(conditions);
			if (null == family)
				return getOnelevel();
		} else if (this.player.getFamiliID() > 10002L) {
			conditions.put("agentsID", this.player.getFamiliID());
			conditions.put("level", 3);
			family = getAgentsList(conditions);
			if (null == family)
				return getOnelevel();
		} else {
			return getOnelevel();
		}
		return family;
	}
	
	
	public AgentsInfo getOnelevel () {
		AgentsInfo onelevel = null;
		if (this.player.getOnelevel_agents_id() > 0) {
			HashMap<String, Object> conditions = new HashMap<String, Object>();
			conditions.put("agentsID", this.player.getOnelevel_agents_id());
			conditions.put("level", 2);
			onelevel = getAgentsList(conditions);
			if (null == onelevel)
				return topLevel();
		} else {
			return topLevel();
		}
		return onelevel;
	}
	
	public AgentsInfo topLevel() {
		AgentsInfo topLevel = null;
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		if (this.player.getTop_agents_id() > 0) {			
			conditions.put("agentsID", this.player.getTop_agents_id());
			conditions.put("level", 1);
			topLevel = getAgentsList(conditions);
			if (null == topLevel) {
				conditions.clear();
				conditions.put("id", 1);
				return getAgentsList(conditions);
			} else {
				return topLevel;
			}
		} else {
			conditions.put("id", 1);
			return getAgentsList(conditions);
		}
	}
	
	public AgentsInfo getAgentsList (HashMap<String, Object> conditions) {
		AgentsInformationBO aInformationBOs = ZleBM.getBM(AgentsInformationBO.class).findOne(conditions);
		if (aInformationBOs != null) {
			AgentsInfo agentsInfo = new AgentsInfo();
			agentsInfo.setName(aInformationBOs.getName());
			agentsInfo.setPhone(aInformationBOs.getPhone());
			agentsInfo.setQq(aInformationBOs.getQq());
			agentsInfo.setSex(aInformationBOs.getSex());
			agentsInfo.setWeixin(aInformationBOs.getWeixin());
			return agentsInfo;
		}
		return null;
	}	
}
