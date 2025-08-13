package com.ddm.server.business.player.feature;

import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.SignInType;
import com.ddm.common.proto.c2s.iclass.SPlayer_Sign;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefSignIn;
import com.ddm.server.core.database.game.bo.PlayerSignBO;

/**
 * 玩家签到
 * @author Huaxing
 *
 */
public class PlayerSign extends Feature {
	public static final int SIGN_NUM = 1000;
	public static final String Query ="QUERY";
	public static final String Reward ="REWARD";
	public static final int Query_Int = 1;
	public static final int Reward_Int = 2;

	public PlayerSign(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {		
	}
	
	/**
	 * 查询玩家签到记录
	 */
	public void querySignRecord (WebSocketRequest request) {
		//更新玩家Pid 查询玩家的签到记录
		PlayerSignBO signBO = BM.getBM(PlayerSignBO.class).findOne("pid", player.getPid());
		if (signBO == null) {
			request.response(SPlayer_Sign.make(Query, 1));
			return;
		}
		
		int missDays = CommTime.daysBetween(signBO.getSignTime(),CommTime.nowSecond());	
		if (missDays <= 0) {
			request.response();
			return;
		}
		int dayCount = signBO.getSignCount() + 1;
		if (dayCount >= 28) {
			dayCount = 1;
		}
		request.response(SPlayer_Sign.make(Query, dayCount));
	}
	
	/**
	 * 玩家签到
	 */
	public PlayerSignBO addSign () {
		//1、查询玩家是否有签到记录。
		PlayerSignBO signBO = BM.getBM(PlayerSignBO.class).findOne("pid", player.getPid());
		//1.1、如果没有签到就增加一条记录。
		if (signBO == null){
			PlayerSignBO insertSignBO = new PlayerSignBO();
			insertSignBO.setCreateTime(CommTime.nowSecond());
			insertSignBO.setPid(player.getPid());
			insertSignBO.setRewardState(1);
			insertSignBO.setSignCount(1);
			insertSignBO.setSignTime(CommTime.nowSecond());
			insertSignBO.insert_sync();
		} else {
			//2、如果有签到记录，判断签到记录是否 >= 28 ，是：签到次数重置为1,否则签到次数+1。
			//2.1、检查今天是否已经签到了，如果签到了，就不能再签了。
			int missDays = CommTime.daysBetween(signBO.getSignTime(),CommTime.nowSecond());				
			if (missDays <= 0)
				return null;
			//2.2、检查签到累计数是否 >= 28 如果是 重置 为1
			if (signBO.getSignCount() >= 28) {
				signBO.setSignCount(1);
			} else {
				//否则 签到次数 +1
				signBO.setSignCount(signBO.getSignCount() + 1);
			}
			signBO.setSignTime(CommTime.nowSecond());
			signBO.setRewardState(1);
			signBO.saveAll_sync();
		}
		return signBO;
		
	}
	
	/**
	 * 获取签到奖励
	 */
	public void getSignReward (WebSocketRequest request) {
		//签到
		PlayerSignBO signBO = addSign();
		//1、通过用户ID 查找签到记录
//		PlayerSignBO signBO = BM.getBM(PlayerSignBO.class).findOne("pid", player.getPid());
		if (null == signBO) {
			request.response();
			return;
		}
		//检查是否有领取奖励
		if (signBO.getRewardState() == 1) {
			int signCount = signBO.getSignCount();
			int signNum = SIGN_NUM + signCount;
			RefSignIn signIn = RefDataMgr.get(RefSignIn.class, signNum);
			if (null == signIn) {
				request.response();
				return;
			}
			if (signIn.Day != signCount || !SignInType.SignIn.equals(signIn.Type)) {
				request.response();
				return;
			}
			int signIdSize = signIn.UniformitemId.size();
			int countSize = signIn.Count.size();
			if (signIdSize != countSize) {
				request.response();
				return;
			}
			for (int signId = 0;signId <signIdSize;signId ++) {
				if (PrizeType.Gold.value() == signIn.UniformitemId.get(signId)) {
					player.getFeature(PlayerCurrency.class).signReward(PrizeType.Gold, RechargeType.Reward_Sign, signIn.Count.get(signId));
				} else if (PrizeType.RoomCard.value() == signIn.UniformitemId.get(signId)){
					player.getFeature(PlayerCurrency.class).signReward(PrizeType.RoomCard, RechargeType.Reward_Sign, signIn.Count.get(signId));
				}
			}
			
			signBO.setRewardState(0);
			signBO.setRewardTime(CommTime.nowSecond());
			signBO.saveAll();
			request.response(SPlayer_Sign.make(Reward, signCount));
			return;
		}
		request.response();
	}	
}
