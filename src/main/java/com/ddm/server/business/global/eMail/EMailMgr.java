package com.ddm.server.business.global.eMail;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_Player_Status;
import com.ddm.common.proto.c2s.cclass.email.EMail_ChangeStatus;
import com.ddm.common.proto.c2s.cclass.email.EMail_Info;
import com.ddm.common.proto.c2s.cclass.email.EMail_Reward;
import com.ddm.common.proto.c2s.cclass.email.EMail_define.EMail_Attachment_Status;
import com.ddm.common.proto.c2s.cclass.email.EMail_define.EMail_Status;
import com.ddm.common.proto.c2s.iclass.email.CEMail_ChangeStatus;
import com.ddm.common.proto.c2s.iclass.email.SEMail_ChangeStatus;
import com.ddm.common.proto.c2s.iclass.email.SEMail_GetList;
import com.ddm.common.proto.c2s.iclass.email.SEMail_NewMail;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.database.game.bo.EMailBO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 邮件管理数据类
 * @author zaf
 * @date 2018年2月22日
 */
public class EMailMgr {

	private static EMailMgr instance = new EMailMgr();
	protected EMailConfigMgr m_ConfigMgr;

	public  EMailMgr() {
		m_ConfigMgr = new EMailConfigMgr();
	}
	
	public static EMailMgr getInstance() {
		return instance;
	}
	
	/**
	 * 初始化
	 * */
	public void  init() {
		BM.getBM(EMailBO.class).findAll(null, null, true, new AsyncCallBackTaskBase<List<EMailBO>>(){

			@Override
			public void runError() {
				CommLogD.error("邮件读取失败！ ");
			}

			@Override
			public void runSuc(List<EMailBO> arg0) {
				CommLogD.error("邮件读取成功！ size = " + arg0.size());
				for (EMailBO eMailBO : arg0) {
					//超过七天没有读取的邮件自动读取并删除(有附件时自动领取)
					if ((CommTime.nowSecond() - eMailBO.getCreateTime() > CommTime.WeekSec) &&
							((eMailBO.getStatus() & EMail_Status.EMAIL_STATUS_DELETE.value()) <= 0)	){
						
						if (((eMailBO.getStatus() & EMail_Status.EMAIL_STATUS_READ.value()) <= 0) ) {
							eMailBO.setStatus(eMailBO.getStatus() | EMail_Status.EMAIL_STATUS_READ.value());
						}
						if (eMailBO.getIsHaveAnyAttachment() == EMail_Attachment_Status.EMAIL_ATTACHMENT_STATUS_HAVE.value() &&
								((eMailBO.getStatus() & EMail_Status.EMAIL_STATUS_GETREWARD.value()) <= 0)) {
							getReward(eMailBO.getRewardString(), eMailBO.getPlayerID());
							eMailBO.setStatus(eMailBO.getStatus() | EMail_Status.EMAIL_STATUS_GETREWARD.value());
						}
						eMailBO.setStatus(eMailBO.getStatus() | EMail_Status.EMAIL_STATUS_DELETE.value());
						eMailBO.setDeleteTime(CommTime.nowSecond());
						eMailBO.saveAll();
					}
					//超过一个月删除邮件
					else if (((eMailBO.getStatus() & EMail_Status.EMAIL_STATUS_DELETE.value()) > 0) && 
							(CommTime.nowSecond() - eMailBO.getDeleteTime() -  CommTime.MonthSec > 0)) {
						eMailBO.del();
					}
				}
			}
			
		});
	}
	
	/**
	 * 每天零点刷新邮件
	 * */
	public void  refreshEMail() {
		init();
	}
	
	/**
	 * 获取邮件列表
	 * */
	public void  onGetList( Player player) {
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("playerID",StringUtils.Longid2Sortid(player.getPid()));
		List<EMailBO> eMailBOs = BM.getBM(EMailBO.class).findAllBySort(conditions, "createTime", false, 500);
		if (null == eMailBOs || eMailBOs.size() <= 0) {
			player.pushProto(SEMail_GetList.make(new ArrayList<EMail_Info>()));
			return;
		}
		ArrayList<EMail_Info> list = new ArrayList<EMail_Info>();
		for (EMailBO eMailBO : eMailBOs) {
			if ((eMailBO.getStatus() & EMail_Status.EMAIL_STATUS_DELETE.value())>0) {
				continue;
			}
			EMail_Info eMailInfo = new EMail_Info();
			eMailInfo.emailID = eMailBO.getId();
			eMailInfo.createTime = eMailBO.getCreateTime();
			eMailInfo.title = eMailBO.getTitle();
			eMailInfo.msgInfo = eMailBO.getMsgInfo();
			eMailInfo.sender = eMailBO.getSender();
			eMailInfo.status = eMailBO.getStatus();
			eMailInfo.isHaveAnyAttachment = eMailBO.getIsHaveAnyAttachment();
			eMailInfo.rewardString = eMailBO.getRewardString();
			list.add(eMailInfo);
		}
		
		player.pushProto(SEMail_GetList.make(list));
	}
	


	/**
	 * 改变邮件状态
	 * */
	public void onChangeEMailStatus(Player player,  CEMail_ChangeStatus data) {
		ArrayList<EMail_ChangeStatus> lists = new ArrayList<>();
		for (EMail_ChangeStatus changeStatus : data.changelist) {
			
			EMailBO eMailBO = BM.getBM(EMailBO.class).findOne("id", changeStatus.emailID);
			if (null == eMailBO) {
				continue;
			}
			
			if ((eMailBO.getStatus() & changeStatus.status) > 0) {
				continue;
			}
			
			//领取奖励
			if ((changeStatus.status & EMail_Status.EMAIL_STATUS_GETREWARD.value()) > 0) {
				if (eMailBO.getIsHaveAnyAttachment() == EMail_Attachment_Status.EMAIL_ATTACHMENT_STATUS_NOTANY.value()) {
					continue;
				}
				
				this.getReward(eMailBO.getRewardString(), eMailBO.getPlayerID());
			}
			
			if ((changeStatus.status & EMail_Status.EMAIL_STATUS_DELETE.value()) > 0) {
				eMailBO.setDeleteTime(CommTime.nowSecond());
			}
			
			eMailBO.setStatus(eMailBO.getStatus()  | changeStatus.status);
			eMailBO.saveAll_sync();
			
			EMail_ChangeStatus email  = new EMail_ChangeStatus();
			email.emailID = changeStatus.emailID;
			email.status = eMailBO.getStatus();
			lists.add(email);
		}
		player.pushProto(SEMail_ChangeStatus.make(lists));
	}
	
	/**
	 * 获取奖励
	 * */
	public void  getReward(String rewardString, int playerID) {
		Player player = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(playerID)));
		if (null == player) {
			return;
		}
		ArrayList<EMail_Reward> rewards= new Gson().fromJson(rewardString, new TypeToken<ArrayList<EMail_Reward>>() {}.getType());
		for (EMail_Reward eMail_Reward : rewards) {
			player.getFeature(PlayerCurrency.class).gain(PrizeType.valueOf(eMail_Reward.prizeType), eMail_Reward.count, ItemFlow.Mail,-1,RechargeType.Platform.value(),ResOpType.Gain);
		}
	}
	
	
	/**
	 * 插入邮件
	 *所有玩家都接受 
	 * */
	public boolean onInsertEMail(boolean isOnlinePlayer, String title,	 String msgInfo,	 String sender,	 int status,	 int isHaveAnyAttachment,	 String rewardString){
		if (isOnlinePlayer) {
			for (Player player : PlayerMgr.getInstance().getOnlinePlayers()) {
				this.onInsertEMail(Integer.valueOf( StringUtils.Longid2Sortid(player.getPid())), title, msgInfo, sender, status, isHaveAnyAttachment, rewardString);
			}
		} else {
			for (Player player : PlayerMgr.getInstance().getAllPlayers()) {
				this.onInsertEMail(Integer.valueOf( StringUtils.Longid2Sortid(player.getPid())), title, msgInfo, sender, status, isHaveAnyAttachment, rewardString);
			}
		}
		return true;
	}
	
	/**
	 * 插入邮件
	 *指定玩家ID
	 * */
	public boolean onInsertEMail(int playerID, String title,	 String msgInfo,	 String sender,	 int status,	 int isHaveAnyAttachment,	 String rewardString){
		Player player = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(String.valueOf(playerID)));
		if (null == player) {
			return false;
		}
		EMailBO eMailBO = new EMailBO();
		eMailBO.setCreateTime(CommTime.nowSecond());
		eMailBO.setTitle(title);
		eMailBO.setIsHaveAnyAttachment(isHaveAnyAttachment);
		eMailBO.setRewardString(rewardString);
		eMailBO.setMsgInfo(msgInfo);
		eMailBO.setSender(sender);
		eMailBO.setStatus(status);
		eMailBO.setPlayerID(playerID);
		eMailBO.insert_sync();
		
		EMail_Info info = new EMail_Info();
		info.emailID = eMailBO.getId();
		info.createTime = eMailBO.getCreateTime();
		info.title = title;
		info.msgInfo = msgInfo;;
		info.sender = sender;
		info.status = status;
		info.isHaveAnyAttachment = isHaveAnyAttachment;
		info.rewardString = rewardString;
		
		player.pushProto(SEMail_NewMail.make(info));
		return true;
	}
	
	/**
	 * 俱乐部奖励邮件
	 * */
	public void  clubRewardEMail(int pid, int count) {
		ArrayList<EMail_Reward> rewardlists = new ArrayList<>();
		EMail_Reward reward = new EMail_Reward();
		reward.prizeType = PrizeType.RoomCard.value();
		reward.count =count;
		rewardlists.add(reward);
		EMailMgr.getInstance().onInsertEMail(pid, m_ConfigMgr.getClubRewardTitle(), m_ConfigMgr.getClubRewardMsgInfo(), m_ConfigMgr.getClubSender(),EMail_Status.EMAIL_STATUS_NOMARL.value(),  1, new Gson().toJson(rewardlists));
	}
	
	/**
	 * 俱乐部奖励邮件
	 * */
	public void  clubJoinEMail(int pid, String clubName, Club_Player_Status status) {
		if (status == Club_Player_Status.PLAYER_JIARU) {
			String msgInfo = String.format(m_ConfigMgr.getClubJoinSucessMsgInfo(), clubName);
			EMailMgr.getInstance().onInsertEMail(pid, m_ConfigMgr.getClubJoinSucessTitle(), msgInfo, m_ConfigMgr.getClubSender(),EMail_Status.EMAIL_STATUS_NOMARL.value(),  0, "");
		} else if(status == Club_Player_Status.PLAYER_JUJIE) {
			String msgInfo = String.format(m_ConfigMgr.getClubJoinLoseMsgInfo(), clubName);
			EMailMgr.getInstance().onInsertEMail(pid, m_ConfigMgr.getClubJoinLoseTitle(), msgInfo, m_ConfigMgr.getClubSender(),EMail_Status.EMAIL_STATUS_NOMARL.value(),  0, "");
		}else if(status == Club_Player_Status.PLAYER_TICHU) {
			String msgInfo = String.format(m_ConfigMgr.getClubKickOutMsgInfo(), clubName);
			EMailMgr.getInstance().onInsertEMail(pid, m_ConfigMgr.getClubKickOutTitle(), msgInfo, m_ConfigMgr.getClubSender(),EMail_Status.EMAIL_STATUS_NOMARL.value(),  0, "");
		}
	}

	/**
	 * 获取邮箱配置文件信息
	 * @return
	 */
	public EMailConfigMgr getConfigMgr() {
		return m_ConfigMgr;
	}
	
	
}
