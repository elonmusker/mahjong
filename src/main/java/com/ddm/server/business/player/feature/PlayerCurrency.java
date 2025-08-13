package com.ddm.server.business.player.feature;

import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ReturnTypeEnum;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.ReturnRoomCard;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefDiamondStore;
import com.ddm.server.core.logger.flow.FlowLogger;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月21日
 */
public class PlayerCurrency extends Feature {

	public PlayerCurrency(Player data) {
		super(data);
	}

	@Override
	public void loadDB() {
	}

	/**
	 * 检测充值货币是否足够
	 * 
	 * @param type
	 * @param count
	 * @return
	 */
	public boolean check(PrizeType type, int count, int rechargeType) {
		switch (type) {
		case Crystal:
			return player.getPlayerBO().getCrystal() >= count;
		case RoomCard:
			if (rechargeType == RechargeType.DirectCharge.value()) {
				return player.getPlayerBO().getRoomCard() >= count;
			} else if (rechargeType == RechargeType.Platform.value()) {
				return player.getPlayerBO().getZleRoomCard() >= count;
			}else{
				return player.getPlayerBO().getZleRoomCard()+player.getPlayerBO().getRoomCard() >= count;
			}
		case Gold:
			return player.getPlayerBO().getGold() >= count;
		case FastCard:
			return player.getPlayerBO().getFastCard() >= count;
		default:
			// CommLogD.warn("类型{}未指定货币或商品，无法check", type, new Throwable());
			CommLogD.warn("类型{}未指定货币或商品，无法check", type);
			return true;
		}
	}

	/**
	 * 检查并消耗房卡
	 * 
	 * @param count
	 * @param reason
	 * @param gameType
	 * @return
	 */
	public boolean checkAndConsume(int count, ItemFlow reason, int gameType,ResOpType resOpType, boolean returnTypeAddClub) {
		int zleRoomCard = player.getPlayerBO().getZleRoomCard();
		int roomCard = player.getPlayerBO().getRoomCard();
		int cardNum = 0;

		// 先判断平台的房卡是否大于0
		if (zleRoomCard > 0) {
			// 再判断平台的房卡是否足够
			if (zleRoomCard >= count) {
				// 足够扣除平台房卡
				consume(PrizeType.RoomCard, count, reason, gameType, RechargeType.Platform.value(),resOpType);
				ReturnTypeEnum returnType = ReturnTypeEnum.PLATFORM;
				if (returnTypeAddClub) {
					returnType = ReturnTypeEnum.CLUBANDPLATFORM;
				}
				this.player.getFeature(PlayerRoom.class).setRoomCard(0, count, 0,  returnType);
				return true;
			} else {
				// 判断平台房卡不足，计算出还差多少房卡
				cardNum = count - zleRoomCard;
				// 判断直充房卡是否能补足
				if (roomCard >= cardNum) {
					// 扣除平台房卡
					consume(PrizeType.RoomCard, zleRoomCard, reason, gameType, RechargeType.Platform.value(),resOpType);
					// 扣除直充房卡
					consume(PrizeType.RoomCard, cardNum, reason, gameType, RechargeType.DirectCharge.value(),resOpType);
					
					ReturnTypeEnum returnType = ReturnTypeEnum.RECHANGEANDPLATFORM;
					if (returnTypeAddClub) {
						returnType = ReturnTypeEnum.ALL;
					}
					
					this.player.getFeature(PlayerRoom.class).setRoomCard(cardNum, zleRoomCard, 0, returnType);

					return true;
				}
			}
		} else {
			// 判断直充房卡是否足够
			if (roomCard >= count) {
				// 足够扣除直充房卡
				consume(PrizeType.RoomCard, count, reason, gameType, RechargeType.DirectCharge.value(),resOpType);
				
				ReturnTypeEnum returnType = ReturnTypeEnum.DIRECTCHANGE;
				if (returnTypeAddClub) {
					returnType = ReturnTypeEnum.CLUBANDCHANGE;
				}
				this.player.getFeature(PlayerRoom.class).setRoomCard(count, 0, 0, returnType);

				return true;
			}
		}
		return false;
	}

	public boolean checkAndConsume(int count, BaseRoomConfigure bRoomConfigure,ResOpType resOpType) {
		if (bRoomConfigure.getClubID() > 0 ) {
			if(ClubMgr.getInstance().onConsume(count, bRoomConfigure)){
				this.player.getFeature(PlayerRoom.class).setRoomCard(0, 0, count, ReturnTypeEnum.CLUB);
				return true;
			}else 
				return false;
		}
		return this.checkAndConsume(count, bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), resOpType, false);
	}
	
	/**
	 * 检查直接消耗房卡
	 * 不记录在用户身上
	 * @param count
	 * @param reason
	 * @param gameType
	 * @return
	 */
	public boolean checkConsumeConsume(int count, ItemFlow reason, int gameType,ResOpType resOpType) {
		int zleRoomCard = player.getPlayerBO().getZleRoomCard();
		int roomCard = player.getPlayerBO().getRoomCard();
		int cardNum = 0;

		// 先判断平台的房卡是否大于0
		if (zleRoomCard > 0) {
			// 再判断平台的房卡是否足够
			if (zleRoomCard >= count) {
				// 足够扣除平台房卡
				consume(PrizeType.RoomCard, count, reason, gameType, RechargeType.Platform.value(),resOpType);
				return true;
			} else {
				// 判断平台房卡不足，计算出还差多少房卡
				cardNum = count - zleRoomCard;
				// 判断直充房卡是否能补足
				if (roomCard >= cardNum) {
					// 扣除平台房卡
					consume(PrizeType.RoomCard, zleRoomCard, reason, gameType, RechargeType.Platform.value(),resOpType);
					// 扣除直充房卡
					consume(PrizeType.RoomCard, cardNum, reason, gameType, RechargeType.DirectCharge.value(),resOpType);
					return true;
				}
			}
		} else {
			// 判断直充房卡是否足够
			if (roomCard >= count) {
				// 足够扣除直充房卡
				consume(PrizeType.RoomCard, count, reason, gameType, RechargeType.DirectCharge.value(),resOpType);
				return true;
			}
		}
		return false;
	}

	
	/**
	 * 返回玩家房卡
	 * 
	 * @param returnRoomCard
	 * @param reason
	 * @param gameType
	 * @param several 分成几份 ItemFlow reason, int gameType, long clubID
	 */
	public void returnCradRoom(ReturnRoomCard returnRoomCard, BaseRoomConfigure bRoomConfigure) {
		if(bRoomConfigure.getClubID() > 0){
			ClubMgr.getInstance().onGain(bRoomConfigure);
			return;
		}
		if (returnRoomCard.getReturnType() == ReturnTypeEnum.DIRECTCHANGE) {
			gain(PrizeType.RoomCard, returnRoomCard.getRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.DirectCharge.value(),ResOpType.Fallback);
		} else if (returnRoomCard.getReturnType() == ReturnTypeEnum.PLATFORM) {
			gain(PrizeType.RoomCard, returnRoomCard.getZleRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.Platform.value(),ResOpType.Fallback);
		} else if (returnRoomCard.getReturnType() == ReturnTypeEnum.RECHANGEANDPLATFORM) {
			gain(PrizeType.RoomCard, returnRoomCard.getRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.DirectCharge.value(),ResOpType.Fallback);
			gain(PrizeType.RoomCard, returnRoomCard.getZleRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.Platform.value(),ResOpType.Fallback);
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUB) {
			ClubMgr.getInstance().onGain(returnRoomCard.getClubRoomCard(), bRoomConfigure);
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUBANDCHANGE) {
			ClubMgr.getInstance().onGain(returnRoomCard.getClubRoomCard(), bRoomConfigure);
			gain(PrizeType.RoomCard, returnRoomCard.getRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.DirectCharge.value(),ResOpType.Fallback);
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUBANDPLATFORM) {
			ClubMgr.getInstance().onGain(returnRoomCard.getClubRoomCard(), bRoomConfigure);
			gain(PrizeType.RoomCard, returnRoomCard.getZleRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.Platform.value(),ResOpType.Fallback);
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.ALL) {
			ClubMgr.getInstance().onGain(returnRoomCard.getClubRoomCard(), bRoomConfigure);
			gain(PrizeType.RoomCard, returnRoomCard.getRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.DirectCharge.value(),ResOpType.Fallback);
			gain(PrizeType.RoomCard, returnRoomCard.getZleRoomCard(), bRoomConfigure.getItemFlow(), bRoomConfigure.getGameType().value(), RechargeType.Platform.value(),ResOpType.Fallback);
		}
	}
	
	public void returnCradRoom(ReturnRoomCard returnRoomCard, BaseRoomConfigure bRoomConfigure,  int several) {
		if(several == 0) {
			returnCradRoom(returnRoomCard, bRoomConfigure);
			return;
		}
		if (returnRoomCard.getReturnType() == ReturnTypeEnum.DIRECTCHANGE) {
			returnRoomCard.setRoomCard(returnRoomCard.getRoomCard() -  (int) Math.ceil( returnRoomCard.getRoomCard() *1.0/ several));
		} else if (returnRoomCard.getReturnType() == ReturnTypeEnum.PLATFORM) {
			returnRoomCard.setZleRoomCard(returnRoomCard.getZleRoomCard() -  (int) Math.ceil( returnRoomCard.getZleRoomCard() *1.0/ several));
		} else if (returnRoomCard.getReturnType() == ReturnTypeEnum.RECHANGEANDPLATFORM) {
			int count = (int) Math.ceil( (returnRoomCard.getRoomCard() + returnRoomCard.getZleRoomCard())*1.0/several);
			if(returnRoomCard.getZleRoomCard() >= count){
				returnRoomCard.setZleRoomCard(returnRoomCard.getZleRoomCard() - count);
			} else{
				returnRoomCard.setRoomCard(count - returnRoomCard.getZleRoomCard());
				returnRoomCard.setZleRoomCard(0);
			}
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUB) {
			returnRoomCard.setClubRoomCard(returnRoomCard.getClubRoomCard() -  (int) Math.ceil( returnRoomCard.getClubRoomCard() *1.0/ several));
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUBANDCHANGE) {
			int count = (int) Math.ceil( (returnRoomCard.getRoomCard() + returnRoomCard.getClubRoomCard())*1.0/several);
			if(returnRoomCard.getClubRoomCard() >= count){
				returnRoomCard.setClubRoomCard(returnRoomCard.getClubRoomCard() - count);
			} else{
				returnRoomCard.setRoomCard(count - returnRoomCard.getClubRoomCard());
				returnRoomCard.setClubRoomCard(0);
			}
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.CLUBANDPLATFORM) {
			int count = (int) Math.ceil( (returnRoomCard.getZleRoomCard() + returnRoomCard.getClubRoomCard())*1.0/several);
			if(returnRoomCard.getClubRoomCard() >= count){
				returnRoomCard.setClubRoomCard(returnRoomCard.getClubRoomCard() - count);
			} else{
				returnRoomCard.setZleRoomCard(count - returnRoomCard.getClubRoomCard());
				returnRoomCard.setClubRoomCard(0);
			}
		}else if (returnRoomCard.getReturnType() == ReturnTypeEnum.ALL) {
			int count = (int) Math.ceil( (returnRoomCard.getZleRoomCard() + returnRoomCard.getClubRoomCard() + returnRoomCard.getRoomCard())*1.0/several);
			if(returnRoomCard.getClubRoomCard() >= count){
				returnRoomCard.setClubRoomCard(returnRoomCard.getClubRoomCard() - count);
			} else{
				count -= returnRoomCard.getClubRoomCard();
				returnRoomCard.setClubRoomCard(0);
				if(returnRoomCard.getZleRoomCard() >= count){
					returnRoomCard.setZleRoomCard(returnRoomCard.getZleRoomCard() - count);
				} else{
					returnRoomCard.setRoomCard(count - returnRoomCard.getZleRoomCard());
					returnRoomCard.setZleRoomCard(0);
				}
			}
		}
		this.returnCradRoom(returnRoomCard, bRoomConfigure);
	}

	
	/**
	 * 检查玩家金币是否符合条件
	 * 
	 * @param min
	 *            最小值
	 * @param max
	 *            最大值
	 * @return
	 */
	public ErrorCode checkGold(int min, int max) {
		int gold = player.getPlayerBO().getGold();
		if (gold >= min && max == 0) {
			// 玩家金币不足
			return ErrorCode.Success;
		} else if (gold < min) {
			// 玩家金币不足
			return ErrorCode.NotEnough_Gold;
		} else if (gold > max) {
			// 玩家金币过高
			return ErrorCode.NotEnough_GoldHigh;
		}
		return ErrorCode.Success;
	}

	/**
	 * 金币场-结算
	 * 
	 * @param count
	 *            结算分数
	 * @param baseMark
	 *            底分场费
	 * @param reason
	 *            类型
	 * @param gameType
	 *            游戏类型
	 */
	public void goldRoomEnd(int count, int baseMark, ItemFlow reason, int gameType) {
		if (count < 0) {
			consume(PrizeType.Gold, Math.abs(count), reason, gameType, 0,ResOpType.Lose);
		} else if (count > 0) {
			gain(PrizeType.Gold, count, reason, gameType, 0,ResOpType.None);
		}
		goldSiteFee(Math.abs(baseMark), reason, gameType);
	}

	/**
	 * 金币场-场地费扣除
	 */
	public void goldSiteFee(int count, ItemFlow reason, int gameType) {
		consume(PrizeType.Gold, Math.abs(count), reason, gameType, 0,ResOpType.Lose);
	}

	
	/**
	 * 房卡兑换乐豆
	 */
	public int roomCardLeDou(int productID) {
		RefDiamondStore data = RefDataMgr.get(RefDiamondStore.class, productID);
		if (null != data) {
			// ID错误
		}
		// 判断商品类型是否正确。
		if (data.goodsType != 0)
			return 0;
		// 先检查用户的房卡是否足够兑换乐豆,满足消耗房卡。
		if (!checkConsumeConsume(data.AppPrice, ItemFlow.CardExchangeBean, -1,ResOpType.Lose))
			return 0;
		// 兑换相应的乐豆。
		gain(PrizeType.Gold, data.DiamondNum, ItemFlow.CardExchangeBean, -1, 0,ResOpType.None);
		return data.DiamondNum;
	}

	/**
	 * 推广奖励
	 */
	public void roomCardRefererReward(int count) {
		gain(PrizeType.RoomCard, count, ItemFlow.RefererReward, -1, RechargeType.Reward.value(),ResOpType.Gain);
	}
	
	/**
	 * 签到领取
	 */
	public void signReward(PrizeType pType,RechargeType pRechargeType,int count) {
		gain(pType, count, ItemFlow.RefererReward, -1, pRechargeType.value(),ResOpType.Gain);
	}
	
	/**
	 * 俱乐部奖励
	 */
	public void onClubReward(int count) {
		gain(PrizeType.RoomCard, count, ItemFlow.RefererReward, -1, RechargeType.CLUB.value(),ResOpType.Gain);
	}
	
	/**
	 * 兑换奖励
	 * @param type
	 * @return
	 */
	
	public void exchangePrizes (int crystal) {
		this.consume(PrizeType.Crystal, crystal,ItemFlow.FindTreasure, 0, 0, null);
	}
	

	public int getPrizeValue(PrizeType type) {
		switch (type) {
		case Crystal:
			return player.getPlayerBO().getCrystal();
		case RoomCard:
			return player.getPlayerBO().getRoomCard();
		case Gold:
			return player.getPlayerBO().getGold();
		case FastCard:
			return player.getPlayerBO().getFastCard();
		default:
			CommLogD.warn("类型{}未指定货币或商品，无法getPrizeValue", type);
			return 0;
		}
	}

	/**
	 * 消耗货币
	 * 
	 * @param type
	 * @param count
	 * @param reason
	 */
	public void consume(PrizeType type, int count, ItemFlow reason, int gameType, int rechargeType,ResOpType resOpType) {
		if (count <= 0) {
			CommLogD.error("PlayerCurrency.consume 只能正参, type:{}, count:{}, reason:{}", type, count, reason);
			return;
		}
		switch (type) {
		case Crystal:
			consumeCrystal(count, reason);
			return;
		case Gold:
			consumeGold(count, reason);
			return;
		case RoomCard:
			if (rechargeType != 0) {
				consumeRoomCard(count, reason, gameType, rechargeType,resOpType);
			} else {
				CommLogD.warn("类型{}未指定货币或商品，无法consume。", type, new Throwable());
			}
			return;
		case FastCard:
			consumeFastCard(count, reason);
			return;
		default:
			CommLogD.warn("类型{}未指定货币或商品，无法consume。", type, new Throwable());
			return;
		}
	}

	/**
	 * 检测并消耗货币
	 * 
	 * @param prizeType
	 * @param count
	 * @param reason
	 * @return
	 */
	public boolean checkAndConsume(PrizeType prizeType, int count, ItemFlow reason, int gameType, int rechargeType, ResOpType resOpType) {
		if (!check(prizeType, count, rechargeType)) {
			return false;
		}
		consume(prizeType, count, reason, gameType, rechargeType,resOpType);
		return true;
	}

	/**
	 * 获得货币
	 * 
	 * @param type
	 * @param count
	 * @param reason
	 * @return
	 */
	public int gain(PrizeType type, int count, ItemFlow reason, int gameType, int rechargeType,ResOpType resOpType) {
		if (count <= 0) {
			CommLogD.error("PlayerCurrency.gain 禁止传负参, type:{}, count:{}, reason:{}", type, count, reason);
			return 0;
		}
		switch (type) {
		case Crystal:
			return gainCrystal(count, reason);
		case Gold:
			return gainGold(count, reason);
		case RoomCard:
			if (rechargeType != 0) {
				return gainRoomCard(count, reason, gameType, rechargeType,resOpType);
			} else {
				CommLogD.warn("类型{}未指定货币或商品，无法 获得。", type, new Throwable());
			}
		case FastCard:
			return gainFastCard(count, reason);
		default:
			CommLogD.warn("类型{}未指定货币或商品，无法 获得。", type, new Throwable());
			return 0;
		}
	}

	/*************** 代币获取or消费 ***********************************************/
	private void consumeCrystal(int value, ItemFlow reason) {
		if (value <= 0) {
			return;
		}
		this.lock();
		int before = player.getPlayerBO().getCrystal();
		int finalValue = Math.max(0, before - value);
		// 消耗水晶
		player.getPlayerBO().saveCrystal(finalValue);

		this.unlock();
		// 日志:消耗水晶
		FlowLogger.crystalChargeLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				-value, //
				finalValue, //
				before, //
				ResOpType.Lose.ordinal() //
		);
		player.pushProperties("crystal", player.getPlayerBO().getCrystal());
	}

	private int gainCrystal(int value, ItemFlow reason) {
		this.lock();
		int before = player.getPlayerBO().getCrystal();
		int finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal", 999999999), before + value);
		// 获得水晶
		player.getPlayerBO().saveCrystal(finalValue);
		this.unlock();
		player.pushProperties("crystal", player.getPlayerBO().getCrystal());
		// 日志:获得水晶
		FlowLogger.crystalChargeLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				value, //
				finalValue, //
				before, //
				ResOpType.Gain.ordinal() //
		);
		return finalValue - before;
	}

	private void consumeRoomCard(int value, ItemFlow reason, int gameType, int rechargeType,ResOpType resOpType) {
		if (value <= 0) {
			return;
		}
		this.lock();
		int before = 0;
		int finalValue = 0;
		if (rechargeType == RechargeType.DirectCharge.value()) {
			before = player.getPlayerBO().getRoomCard();
			finalValue = Math.max(0, before - value);
			// 消耗直充房卡
			player.getPlayerBO().saveRoomCard(finalValue);
		} else if (rechargeType == RechargeType.Platform.value()) {
			before = player.getPlayerBO().getZleRoomCard();
			finalValue = Math.max(0, before - value);
			// 消耗平台房卡
			player.getPlayerBO().saveZleRoomCard(finalValue);
		}
		this.unlock();

		// CommLogD.info("==消耗房卡== 玩家：{},消耗房卡数量：{},类型：{},充值方式：{}",
		// player.getId(), value, gameType, rechargeType);

		int zleRoomCard = player.getPlayerBO().getZleRoomCard();
		int roomCard = player.getPlayerBO().getRoomCard();
		int sunCard = zleRoomCard + roomCard;
		player.pushProperties("roomCard", sunCard);
		int gainInt = resOpType.ordinal();
		// 日志:消耗房卡
		FlowLogger.roomCardChargeLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				-value, //
				finalValue, //
				before, //
				gainInt, player.getReferer(), player.getFamiliID(), player.getOnelevel_agents_id(),
				player.getTop_agents_id(), gameType, rechargeType//
		);

	}

	private int gainRoomCard(int value, ItemFlow reason, int gameType, int rechargeType,ResOpType resOpType) {
		this.lock();
		int before = 0;
		int finalValue = 0;
		if (rechargeType == RechargeType.DirectCharge.value()) {
			before = player.getPlayerBO().getRoomCard();
			finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal", 999999999), before + value);
			// 获得直充房卡
			player.getPlayerBO().saveRoomCard(finalValue);
		} else if (rechargeType == RechargeType.Platform.value()) {
			before = player.getPlayerBO().getZleRoomCard();
			finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal", 999999999), before + value);
			// 获得平台房卡
			player.getPlayerBO().saveZleRoomCard(finalValue);
		} else {
			before = player.getPlayerBO().getRoomCard();
			finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal", 999999999), before + value);
			// 获得奖励房卡
			player.getPlayerBO().saveRoomCard(finalValue);
		}
		this.unlock();
		CommLogD.info("==获取房卡== 玩家：{},消耗房卡数量：{},类型：{},充值方式：{}", player.getId(), value, gameType, rechargeType);
		int zleRoomCard = player.getPlayerBO().getZleRoomCard();
		int roomCard = player.getPlayerBO().getRoomCard();
		int sunCard = zleRoomCard + roomCard;
		player.pushProperties("roomCard", sunCard);
		int gainInt = resOpType.ordinal();
		// 日志:获得房卡
		FlowLogger.roomCardChargeLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				value, //
				finalValue, //
				before, //
				gainInt, player.getReferer(), player.getFamiliID(), player.getOnelevel_agents_id(),
				player.getTop_agents_id(), gameType, rechargeType//
		);
		return finalValue - before;
	}

	private void consumeFastCard(int value, ItemFlow reason) {
		if (value <= 0) {
			return;
		}
		this.lock();
		int before = player.getPlayerBO().getFastCard();
		int finalValue = Math.max(0, before - value);
		// 消耗房卡
		player.getPlayerBO().saveFastCard(finalValue);

		this.unlock();

		// 日志:消耗房卡
		FlowLogger.fastCardLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				-value, //
				finalValue, //
				before, //
				ResOpType.Lose.ordinal()); //

		player.pushProperties("fastCard", player.getPlayerBO().getFastCard());
	}

	private int gainFastCard(int value, ItemFlow reason) {
		this.lock();
		int before = player.getPlayerBO().getFastCard();

		int finalValue = Math.min(RefDataMgr.getFactor("Hero_Max_Crystal", 999999), before + value);
		// 获得房卡
		player.getPlayerBO().saveFastCard(finalValue);
		this.unlock();
		player.pushProperties("fastCard", player.getPlayerBO().getFastCard());

		// 日志:获得房卡
		FlowLogger.fastCardLog(//
				player.getPid(), //
				player.getVipLevel(), //
				player.getLv(), //
				reason.ordinal(), //
				value, //
				finalValue, //
				before, //
				ResOpType.Gain.ordinal()); //
		return finalValue - before;
	}

	private void consumeGold(int money, ItemFlow reason) {
		this.lock();
		int before = player.getPlayerBO().getGold();
		int finalMoney = Math.max(0, before - money);
		// 消耗金币
		player.getPlayerBO().saveGold(finalMoney);
		 this.unlock();
		player.pushProperties("gold", player.getPlayerBO().getGold());
	}

	private int gainGold(int money, ItemFlow reason) {
		this.lock();
		int before = player.getPlayerBO().getGold();
		int finalMoney = Math.min(RefDataMgr.getFactor("Hero_Max_Gold", 99999999), before + money);
		// 获得金币
		player.getPlayerBO().saveGold(finalMoney);
		 this.unlock();
		player.pushProperties("gold", player.getPlayerBO().getGold());
		return money;
	}

	/**
	 * 更新玩家邮箱编号
	 * 
	 * @param mailID
	 * @return
	 */
	public boolean updateMaxGlobalMailID(long mailID) {
		boolean ret = false;
		this.lock();
		// if (player.getPlayerBO().getGmMailCheckId() < mailID) {
		// player.getPlayerBO().saveGmMailCheckId(mailID);
		// ret = true;
		// }
		this.unlock();
		return ret;
	}
}