package com.ddm.server.business.global.recharge;

import com.ddm.common.cenum.Achievement.AchievementType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.AccountFeature;
import com.ddm.server.business.player.feature.features.RechargeFeature;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefRecharge;
import com.ddm.server.core.database.game.bo.AccountBO;
import com.ddm.server.core.database.game.bo.PlayerRechargeRecordBO;
import com.ddm.server.core.database.game.bo.RechargeOrderBO;
import com.ddm.server.core.database.game.bo.RechargeResetBO;
import com.ddm.server.core.logger.flow.FlowLogger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RechargeMgr {

	public static enum OrderStatus {
		Paid, // 刚收到的PHP的订单状态
		Delivered, // 已经发送给玩家, 订单内的物品已使用
		Cancled, // 玩家进行退单，GM后台进行退单处理
	}

	private static RechargeMgr instance = new RechargeMgr();

	public static RechargeMgr getInstance() {
		return instance;
	}

	public Map<Long, RechargeOrderBO> cachedOrders;// 缓存玩家还未领取的订单

	public Map<String, RechargeResetBO> resets;//

	public boolean init() {
		List<RechargeOrderBO> paid = BM.getBM(RechargeOrderBO.class).findAll("status", OrderStatus.Paid.toString());
		cachedOrders = new HashMap<>();
		for (RechargeOrderBO o : paid) {
			cachedOrders.put(o.getPid(), o);
		}
		List<RechargeResetBO> resetbos = BM.getBM(RechargeResetBO.class).findAll();
		resets = new HashMap<>();
		for (RechargeResetBO o : resetbos) {
			resets.put(o.getGoodsid(), o);
		}
		return true;
	}

	public void cacheOrder(RechargeOrderBO orderBO) {
		this.cachedOrders.put(orderBO.getPid(), orderBO);// 离线玩家先存下来，等上线领取
	}

	public void trySendCachedOrder(long cid) {
		if (!this.cachedOrders.containsKey(cid)) {
			return;
		}
		synchronized (this) {
			RechargeOrderBO orderBO = this.cachedOrders.remove(cid);
			if (orderBO != null) {
				sendPrize(orderBO);
			}
		}
	}

	public void sendPrize(RechargeOrderBO orderBO) {
		synchronized (this) {
			// 已经处理过的订单不再重复处理
			if (orderBO.getStatus().equals(OrderStatus.Delivered)) {
				return;
			}
			RefRecharge ref = RefDataMgr.get(RefRecharge.class, orderBO.getProductid());
			if (ref == null) {
				CommLogD.error("订单[{}]充值失败，对应商品id[{}]无法查到", orderBO.getCporderid(), orderBO.getProductid());
				return;
			}
			Player player = PlayerMgr.getInstance().getPlayer(orderBO.getPid());
			if (player == null) {
				CommLogD.error("玩家[{}]不存在或已注销", orderBO.getPid());
				return;
			}
			RechargeFeature rechargeFeature = player.getFeature(RechargeFeature.class);
			// 玩家充值信息
			PlayerRechargeRecordBO record = rechargeFeature.getRecharged(ref.id);
			// 获得钻石数量
			int crystal = ref.Crystal;
			// 第一次购买此商品
			String resetsign = this.getResetSign(ref.id);
			boolean first = record == null || !resetsign.equals(record.getResetSign());
			// 首冲双倍
			if (first && ref.RebateAchievement == AchievementType.None) {// 首冲，切非月卡
				crystal = ref.First;
			}

			// 如果新号第一次充值再翻一倍
			if (!rechargeFeature.isRecharged()) {
				crystal = crystal * 2;
			}

			if (ref.RebateAchievement == AchievementType.MonthCardCrystal) {
				rechargeFeature.incRebateRemains(ref.RebateAchievement, ref.RebateDays);
			}
			if (ref.RebateAchievement == AchievementType.YearCardCrystal) {
				rechargeFeature.incRebateRemains(ref.RebateAchievement, ref.RebateDays);
			}
			orderBO.saveStatus(OrderStatus.Delivered.toString());
			orderBO.saveDeliverTime(CommTime.nowSecond());
			// 添加购买记录
			rechargeFeature.recordRecharge(orderBO, resetsign);
			// 发放钻石
//			int gained = player.getFeature(PlayerCurrency.class).gain(PrizeType.Crystal,
//					crystal * orderBO.getQuantity(), ItemFlow.Recharge,-1,0,ResOpType.None);

			// 涨VIP经验 同时 统计累计充值额度(RMB)
			player.getPlayerBO().saveTotalRecharge(player.getPlayerBO().getTotalRecharge() + ref.Price);
//			player.getFeature(PlayerCurrency.class).gain(PrizeType.VipExp, ref.VipExp, ItemFlow.Recharge,-1,0,ResOpType.None);

//			RechargeNotify notify = new RechargeNotify(new Reward(PrizeType.Crystal, gained), ref.id);
			// 通知客户端购买结果
//			player.pushProto("RechargeNotifyResult", notify);

			// ================= 活动响应 =================
//			if (ref.RebateAchievement != AchievementType.MonthCardCrystal
//					&& ref.RebateAchievement != AchievementType.YearCardCrystal) {
//				// 添加活动-首充礼包
//				ActivityMgr.getActivity(FirstRecharge.class).sendFirstRechargeReward(player);
//			}

			// 记录日志
			this.rechargeLog(player, orderBO);
		}
	}

	public String getResetSign(String id) {
		RechargeResetBO bo = this.resets.get(id);
		if (bo == null) {
			return "";
		} else {
			return bo.getResetSign();
		}
	}

	public void reset(String goodsid) {
		RechargeResetBO bo = this.resets.get(goodsid);
		if (bo != null) {
			bo.saveResetSign(CommTime.nowMS() + "@server" + Config.ServerID());
		} else {
			bo = new RechargeResetBO();
			bo.setGoodsid(goodsid);
			bo.saveResetSign(CommTime.nowMS() + "@server" + Config.ServerID());
			bo.insert();
			this.resets.put(goodsid, bo);
		}
	}

	public void rechargeLog(Player player, RechargeOrderBO bo) {
		AccountBO account = player.getFeature(AccountFeature.class).getAccount();
		try {
			RefRecharge ref = RefDataMgr.get(RefRecharge.class, bo.getProductid());
			
			FlowLogger.rechargeLog(//
					player.getPid(), //
					player.getAccountID(), //
					player.getVipLevel(), //
					player.getLv(), //
					bo.getAdfromOrderid(), //
					bo.getCporderid(), //
					bo.getProductid(), //
					ref.Price, //
					ref.Crystal, //
					bo.getStatus(), //
					bo.getDeliverTime(), //
					CommTime.getTimeStringSYMD(bo.getDeliverTime()), //
					bo.getOrderTime(), //
					CommTime.getTimeStringSYMD(bo.getOrderTime()), //
					bo.getAdfrom(), //
					bo.getAdfrom2(), //
					account.getRegIp(), //
					account.getRegTime(), //
					CommTime.getTimeStringSYMD(account.getRegTime()), //
					account.getAdid(),0,0,0,0//
			);
		} catch (Exception e) {
		}
	}
}
