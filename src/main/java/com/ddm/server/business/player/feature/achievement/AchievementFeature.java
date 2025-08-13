package com.ddm.server.business.player.feature.achievement;

import com.ddm.common.cenum.RefererEnum.RefererListState;
import com.ddm.common.proto.c2s.cclass.RefererReceiveList;
import com.ddm.common.proto.c2s.iclass.SPlayer_Referer;
import com.ddm.common.proto.c2s.iclass.SPlayer_RefererReward;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefTuiGuang;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.database.game.bo.RefererCumulativeBO;
import com.ddm.server.core.database.game.bo.RefererReceiveListBO;
import com.ddm.server.core.database.game.bo.RefererShareBO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * @author max
 * @date 2016年1月21日
 */
public class AchievementFeature extends Feature {

    public AchievementFeature(Player owner) {
        super(owner);
    }



    @Override
    public void loadDB() {

    }


    
    
   
    
    /**
     * 领取分享奖励
     */
    public void receiveShare(WebSocketRequest request) {
    	//今日是否已经领取分享奖励。
    	List<RefererShareBO> rShareBOs =BM.getBM(RefererShareBO.class).findTodayAll(player.getPid());
    	if (null != rShareBOs && rShareBOs.size() > 0) {
    		request.error(ErrorCode.ALREADY_FETCH, "receiveShare");
    		return ;
    	}
    	//如果没有，增加数据库字段并更新用户房卡。
    	RefererShareBO shareBO = new RefererShareBO();
    	shareBO.setPid(player.getPid());
    	shareBO.setReceiveCardNum(1);
    	shareBO.setType(1);
    	shareBO.setCreateTime(CommTime.nowSecond());
    	shareBO.insert_sync();
		player.getFeature(PlayerCurrency.class).roomCardRefererReward(1);	
		request.response(SPlayer_RefererReward.make(player.getId(), "SUCCESS", 1));

    }
    
    /**
     * 领取推广奖励列表
     */
    public void receiveRefererList (WebSocketRequest request) {
    	HashMap<String, Object> conditions = new HashMap<String, Object>();
    	conditions.put("refererId", player.getAccountID());
    	conditions.put("completeCount", 4);
    	conditions.put("receive", RefererListState.Allow.value());
    	List<RefererReceiveListBO> receiveList = BM.getBM(RefererReceiveListBO.class).findAll(conditions);
    	if (null == receiveList) {
    		request.error(ErrorCode.Not_Enough, "Not_Enough");
    		return ;
    	}
    	int count = 0;
    	//判断今日领取的次数
    	int todayRewardNum = BM.getBM(RefererReceiveListBO.class).Count(player.getAccountID(),RefererListState.Complete.value());
    	if (todayRewardNum >= 20) {
    		request.error(ErrorCode.Receive_NumberNot, "Receive_NumberNot");
    		return ;
    	}
    	for (RefererReceiveListBO refererReceive:receiveList) {
    		if (refererReceive.getReceive() == RefererListState.Complete.value())
    			continue;
    		if (todayRewardNum >= 20 )
    			break;
    		refererReceive.saveReceive(RefererListState.Complete.value());
    		todayRewardNum++;
    		count++;
    	}
    	if (count > 0) {
        	int roomCard = count*3;
    		player.getFeature(PlayerCurrency.class).roomCardRefererReward(roomCard);
    		//领取成功
    		request.response(SPlayer_RefererReward.make(player.getId(), "SUCCESS", roomCard));
    	} else {
    		request.error(ErrorCode.Not_Enough, "Not_Enough");
    		return;
    	}

    }
    
    /**
     * 领取推广累计
     */
    public void receiveRefererCumulative (WebSocketRequest request) {
    	int count = getRefererCumulative(player.getAccountID());
    	int roomCard = 0;
    	for(RefTuiGuang trusteeshipTime : RefDataMgr.getAll(RefTuiGuang.class).values()) {
			if (null == trusteeshipTime)
				continue;
			if (count >= trusteeshipTime.playerNum) {
		    	HashMap<String, Object> conditions = new HashMap<String, Object>();
		    	conditions.put("pid", player.getPid());
		    	conditions.put("receiveType", trusteeshipTime.id);
		    	conditions.put("receiveCardNum", trusteeshipTime.roomCard);
		    	conditions.put("playerNum",trusteeshipTime.playerNum);
		    	RefererCumulativeBO RCumulative = BM.getBM(RefererCumulativeBO.class).findOne(conditions);
		    	if (RCumulative != null)
		    		continue;
		    	RCumulative = new RefererCumulativeBO();
		    	RCumulative.setPid(player.getPid());
		    	RCumulative.setReceiveType(trusteeshipTime.id);
		    	RCumulative.setReceiveCardNum(trusteeshipTime.roomCard);
		    	RCumulative.setPlayerNum(trusteeshipTime.playerNum);
		    	RCumulative.setCreateTime(CommTime.nowSecond());
		    	RCumulative.insert();
		    	roomCard = roomCard +trusteeshipTime.roomCard;
			}
    	}
    	
    	if (roomCard > 0) {
	    	player.getFeature(PlayerCurrency.class).roomCardRefererReward(roomCard);
    		request.response(SPlayer_RefererReward.make(player.getId(), "SUCCESS", roomCard));
    	} else {
    		request.error(ErrorCode.Not_Enough, "Not_Enough");
    	}
    	
    }
    
    
    /**
     * 获取游戏推广列表
     * @return
     */
    public void getSPlayerReferer (WebSocketRequest request) {
    	List<RefererReceiveList>  receiveLists=getRefererReceiveList();
    	int rRCount = getRefererCumulative(player.getAccountID());
    	List<Integer> rCumulatives=getRefererCumulativeList();
    	//获取今日领取的次数
    	int todayRewardNum = BM.getBM(RefererReceiveListBO.class).Count(player.getAccountID(),RefererListState.Complete.value());
    	request.response(SPlayer_Referer.make(player.getPid(), rRCount,todayRewardNum, receiveLists, rCumulatives));
    }
    
    /**
     * 获取领取列表
     * @return
     */
    public List<RefererReceiveList> getRefererReceiveList () {
    	long refererId = player.getAccountID();
    	List<RefererReceiveList> receiveLists = new ArrayList<RefererReceiveList>();
    	List<RefererReceiveListBO> receiveList =BM.getBM(RefererReceiveListBO.class).findAll(refererId,2);
    	if (null == receiveList)
    		return null;
    	for (RefererReceiveListBO refererReceive : receiveList) {
    		PlayerBO playerBO=BM.getBM(PlayerBO.class).findOne("id", refererReceive.getPid());
    		if (null == playerBO)
    			continue;
    		
    		
    		receiveLists.add(new RefererReceiveList(
    				refererReceive.getPid(), 
    				playerBO.getName(), 
    				playerBO.getIcon(), 
    				refererReceive.getSumCount(), 
    				refererReceive.getCompleteCount(),
    				refererReceive.getReceive()));
    	}
    	return receiveLists;
    }
    
    /**
     * 获取累计人
     * @param refererId
     * @return
     */
    public int getRefererCumulative(long refererId) {
    	return BM.getBM(RefererReceiveListBO.class).Count(refererId);    	
    }
    
    /**
     * 获取推广累计列表
     * @return
     */
    public List<Integer> getRefererCumulativeList () {
    	List<Integer> iList = new ArrayList<Integer>();
    	List<RefererCumulativeBO> rCumulativeBOs = BM.getBM(RefererCumulativeBO.class).findAll("pid", player.getPid());
    	for (RefererCumulativeBO refererCumulative: rCumulativeBOs) {
    		iList.add(refererCumulative.getReceiveType());
    	}
    	return iList;
    }
    
    
}