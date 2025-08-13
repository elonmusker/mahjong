package com.ddm.server.business.player.feature;

import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefDiamondStore;
import com.ddm.server.core.database.game.bo.ExchangePrizesRecordBO;

/**
 * 玩家兑换奖品
 * @author Huaxing
 *
 */
public class PlayerExchangePrizes extends Feature {
	/**
	 * 配置表类型 2 兑换券
	 */
	public static int CRYSTAL = 2;
	
	public PlayerExchangePrizes(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {
		
	}
	
	/**
	 * 兑换奖品
	 * @param exchangePrizesId 兑换ID
	 * @param name 姓名
	 * @param address 地址
	 * @param phone 手机
	 */
	public void exchangePrizes (WebSocketRequest request,int prizeId,String name,String address,String phone) {		
		RefDiamondStore exchangePrizesRef = RefDataMgr.get(RefDiamondStore.class, prizeId);
		
		if (null == exchangePrizesRef) {
			request.error(ErrorCode.NotAllow,"null == exchangePrizesRef");
			return;
		}
		if (exchangePrizesRef.goodsType != CRYSTAL) {
			request.error(ErrorCode.NotAllow,"exchangePrizesRef.goodsType != CRYSTAL {} ",exchangePrizesRef.goodsType);
			return;
		}
		
		int crystalNum = exchangePrizesRef.AppPrice;
		
		// 检查用户是否有足够的 兑换卷
		if (this.player.getCrystal() < crystalNum) {
			request.error(ErrorCode.NotEnough_Crystal,"this.player.getCrystal() < crystalNum {} ",crystalNum);
			return;
		}
		
		// 姓名
		if (!StringUtils.isNotStrNull(name)) {
			request.error(ErrorCode.NotAllow,"!StringUtils.isNotStrNull(name)");
			return;
		}
		// 地址
		if (!StringUtils.isNotStrNull(address)) {
			request.error(ErrorCode.NotAllow,"!StringUtils.isNotStrNull(address)");
			return;
		}
		// 手机
		if (!StringUtils.isNotStrNull(phone)) {
			request.error(ErrorCode.NotAllow,"!StringUtils.isNotStrNull(phone)");
			return;
		}
		
		this.player.getFeature(PlayerCurrency.class).exchangePrizes(crystalNum);
		ExchangePrizesRecordBO eRecordBO = new ExchangePrizesRecordBO();
		eRecordBO.setPid(this.player.getPid());
		eRecordBO.setNickname(this.player.getName());
		eRecordBO.setPrizeId(prizeId);
		eRecordBO.setPrizeName(exchangePrizesRef.AppName);
		eRecordBO.setCrystal(crystalNum);
		eRecordBO.setName(name);
		eRecordBO.setPhone(phone);
		eRecordBO.setAddress(address);
		eRecordBO.setCreateTime(CommTime.nowSecond());
		eRecordBO.insert_sync();
		request.response();
	}
}
