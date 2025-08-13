package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.SSYSeeState;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_RoundPos;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetRound;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_FenBing;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_PosOpCard;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_SQOpCard;
import com.ddm.common.proto.c2s.iclass.lymj.SLYMJ_StartRound;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.lymj.entity.FenBingEntity;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * 龙岩麻将 回合逻辑 每一次等待操作，都是一个round
 * 
 * @author Huaxing
 *
 */

public class LYMJSetRound {

	/**
	 * 一个round回合中，可能同时等待多个pos进行操作，eg:抢杠胡
	 * 
	 * @author Administrator
	 *
	 */
	public class RoundPos {
		public LYMJSetRound round;
		public LYMJRoomSet set;
		public LYMJSetPos pos;
		public int opPos; // 当前等待操作的pos
		public boolean isFlash = false;
		public final int FlashSec = 3; // ms
		public final int FastOutSec = 5;// s
		// 可接受的操作
		public List<OpType> recieveOpTypes = new ArrayList<>();
		public boolean publicWait = false; // 公开在操作，别人可以看到读条（出牌行为是公开的）

		public OpType opType; // 最终执行的操作
		public int opCard; // 操作的牌

		public RoundPos(LYMJSetRound round, int opPos) {
			this.round = round;
			this.set = round.set;
			this.opPos = opPos;
			this.pos = set.posDict.get(opPos);
		}

		public void addOpType(List<OpType> recieveOpTypes) {
			this.recieveOpTypes.addAll(recieveOpTypes);
			publicWait = this.recieveOpTypes.contains(OpType.Out);
		}

		public void addOpType(OpType opType) {
			this.recieveOpTypes.add(opType);
			publicWait = this.recieveOpTypes.contains(OpType.Out);
		}

		// / ==================================================
		// / 2 操作手牌
		// 2.1打牌
		public int op_OutCard(WebSocketRequest request, int cardID) {

			// 操作错误
			if (!recieveOpTypes.contains(OpType.Out)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// pos 出牌
			MJCard card = set.setCard.getCardByID(cardID);
			if (null == card) {
				request.error(ErrorCode.NotAllow, "1not find cardID:" + cardID);
				return -1;
			}
			if (!pos.outCard(card)) {
				request.error(ErrorCode.NotAllow, "2not find cardID:" + cardID);
				return -1;
			}

			// =====================================
			this.round.opType = OpType.Out;
			this.opType = OpType.Out;
			this.opCard = cardID;
			request.response();

			// 分饼
			fenBin(cardID);

			// =====================================
			// 计算出牌后，其他人可做操作
			// 1.是否有人能接杠
			// 只有半自摸才能操作
			youJin(cardID);
			int check_AnSee = check_AnSee(this.opPos, this.opCard);
			if (check_AnSee != -1) {
				List<OpType> recv = new ArrayList<>();
				recv.add(OpType.ShiSanYao);
				List<Integer> posList = new ArrayList<>();
				posList.add(check_AnSee);
				NextRoundOpPos next = new NextRoundOpPos(posList, recv,
						this.round);
				this.round.nextRoundOpList.add(next);
			}

			int nextPosTing = check_TingSSY(this.opPos);
			if (nextPosTing != -1) {
				List<OpType> recv = new ArrayList<>();
				recv.add(OpType.See);
				recv.add(OpType.AnSee);

				List<Integer> posList = new ArrayList<>();
				posList.add(nextPosTing);
				NextRoundOpPos next = new NextRoundOpPos(posList, recv,
						this.round);
				this.round.nextRoundOpList.add(next);
			} else {
				int nextPos = this.round.check_otherJieGang(this.opPos,
						this.opCard);
				if (nextPos != -1) {
					List<OpType> recv = new ArrayList<>();
					recv.add(OpType.JieGang);
					recv.add(OpType.Peng);
					List<Integer> posList = new ArrayList<>();
					posList.add(nextPos);
					NextRoundOpPos next = new NextRoundOpPos(posList, recv,
							this.round);
					this.round.nextRoundOpList.add(next);
				} else {
					// 2.是否有人能碰？

					nextPos = checkPeng(true, this.opCard, this.opPos);
					// 如果玩家 明查、暗查 就不能碰
					nextPos = set.isSeePos(nextPos);
					if (nextPos != -1) {
						set.posDict.get(nextPos).setPeng(this.opCard / 100);
						List<OpType> recv = new ArrayList<>();
						recv.add(OpType.Peng);
						List<Integer> posList = new ArrayList<>();
						posList.add(nextPos);
						NextRoundOpPos next = new NextRoundOpPos(posList, recv,
								this.round);
						this.round.nextRoundOpList.add(next);
					}
				}
			}

			this.round.tryEndRound();
			return cardID;
		}

		/**
		 * 检查其他是否可以碰或杠
		 * 
		 * @param cardID
		 * @param opPos
		 */
		private void checkOtherPengGang(int cardID, int opPos) {
			if (isQZM)
				return;
			
			this.set.setSsyOpPos(opPos);
			int nextPos = this.round.check_otherJieGang(opPos, cardID);
			if (nextPos != -1) {
				List<OpType> recv = new ArrayList<>();
				recv.add(OpType.JieGang);
				recv.add(OpType.Peng);
				List<Integer> posList = new ArrayList<>();
				posList.add(nextPos);
				NextRoundOpPos next = new NextRoundOpPos(posList, recv,
						this.round);
				this.round.nextRoundOpList.add(next);
			} else {
				// 2.是否有人能碰？

				nextPos = checkPeng(true, cardID, opPos);
				if (nextPos != -1) {
					set.posDict.get(nextPos).setPeng(cardID / 100);
					List<OpType> recv = new ArrayList<>();
					recv.add(OpType.Peng);
					List<Integer> posList = new ArrayList<>();
					posList.add(nextPos);
					NextRoundOpPos next = new NextRoundOpPos(posList, recv,
							this.round);
					this.round.nextRoundOpList.add(next);
				}
			}
		}

		/**
		 * 检查碰
		 * 
		 * @param isNext
		 *            检查下家碰 F，检查其他人碰T
		 * @return
		 */
		private int checkPeng(boolean isNext, int cardID, int opPos) {
			int nextPos = -1;
			if (isQZM)
				return nextPos;
			if (isNext) {
				nextPos = this.round.check_otherPeng(opPos, cardID);
			} else {
				nextPos = this.round.check_LowerPeng(opPos, cardID);
			}
			// 如果 用户 1 可以碰，但是没碰。
			// 本轮第二次就不能碰了。
			int pengCard = cardID / 100;
			if (nextPos != -1) {
				if (set.posDict.get(nextPos).isPeng(pengCard)) {
					set.posDict.get(nextPos).clearPeng();
					nextPos = -1;
				}
			}
			return nextPos;
		}

		/**
		 * 分饼操作
		 * 
		 * @param cardID
		 */
		private void fenBin(int cardID) {
			if (!set.isFenBing)
				return;
			
			int cardType = cardID / 100;
			// 如果是房主出牌
			if (opPos == set.dPos) {
				set.dPosCard = cardType;
				set.fenBinNum = 0;
			} else if (set.dPosCard == cardType) {
				// 记录分饼
				set.fenBinNum++;
				// 判断记录的分饼次数是否满足分饼成功。
				if (set.fenBinNum == 3) {
					if (Config.DE_DEBUG())
						System.out.println("分饼成功， " + set.dPosCard + "！");
					room.notify2All(SLYMJ_FenBing.make(room.getRoomID()), true);
					set.fenBins.add(new FenBingEntity(set.dPosCard,set.fenBinContinuity));
					set.fenBinContinuity++;
				}
			} else {
				set.dPosCard = 0;
				set.fenBinContinuity = 1;
				set.isFenBing = false;
			}
		}

		/**
		 * 游金状态
		 */
		private void youJin(int cardID) {
			if(isQZM)
				return;
			int cardType = cardID / 100;
			if (pos.isDanYou && cardType == set.setCard.LYMJ) {
				pos.isDanYou = false;
				pos.isShuangYou = true;
				set.shuangYouPos = this.opPos;

			} else if (pos.isDanYou && cardType != set.setCard.LYMJ) {
				pos.isDanYou = false;
			} else if (pos.isShuangYou && cardType == set.setCard.LYMJ) {
				pos.isShuangYou = false;
				pos.isSanYou = true;
			} else if (pos.isShuangYou && cardType != set.setCard.LYMJ) {
				pos.isShuangYou = false;
			}
		}

		// 2.2抢杠胡
		public int op_QiangGangHu(WebSocketRequest request) {

			// 操作错误
			if (!recieveOpTypes.contains(OpType.QiangGangHu)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}

			LYMJSetPos xSetPos = set.getSetPos(set.getLastOpPos());
			xSetPos.recvQiangGang(set.getLastOpPos(), set.getLastGangCard());
			// pos 碰牌
			int ret = set.getLastGangCard();
			if (!pos.doQGHu(set.getLastOpPos(), ret)) {
				request.error(ErrorCode.NotAllow, "not hu");
				return -1;
			}

			this.round.opType = OpType.QiangGangHu;
			this.opType = OpType.QiangGangHu;
			round.isSetHuEnd = true;
			request.response();

			this.set.huPos = this.opPos;

			this.round.tryEndRound();
			return ret;
		}

		// 2.2胡牌
		public int op_Hu(WebSocketRequest request) {
			// 如果有人在双游，不能普通胡牌
			// 操作错误
			if (!recieveOpTypes.contains(OpType.Hu)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// pos 碰牌
			int ret = pos.handCard.cardID;
			if (!pos.doHu(HuType.ZiMo)) {
				request.error(ErrorCode.NotAllow, "not hu");
				return -1;
			}

			this.round.opType = OpType.Hu;
			this.opType = OpType.Hu;
			round.isSetHuEnd = true;
			request.response();

			this.set.huPos = this.opPos;

			this.round.tryEndRound();
			return ret;
		}

		// 2.3暗杠
		public int op_AnGang(WebSocketRequest request, int cardID) {
			// 操作错误
			if (!recieveOpTypes.contains(OpType.AnGang)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// pos 碰牌
			if (!pos.doAnGang(cardID)) {
				request.error(ErrorCode.NotAllow, "not doAnGang");
				return -1;
			}
			this.round.opType = OpType.AnGang;
			this.opType = OpType.AnGang;
			this.opCard = cardID;
			request.response();

			this.round.tryEndRound();
			return cardID;
		}

		// 2.4明杠
		public int op_Gang(WebSocketRequest request) {

			// 操作错误
			if (!recieveOpTypes.contains(OpType.Gang)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// pos
			int ret = pos.buGangCard.cardID;
			if (!pos.doBuGang()) {
				request.error(ErrorCode.NotAllow, "not doGang");
				return -1;
			}

			this.round.opType = OpType.Gang;
			this.opType = OpType.Gang;
			this.opCard = ret;
			request.response();
			// 计算出牌后，其他人可做操作
			// 1.是否有人能抢杠胡 x

			if (set.getlSetPosMgr().isAllPosOutJin()) {
				this.round.tryEndRound();
				return ret;
			}

			int nextPos = this.round.check_otherQiangGangHu(this.opPos,
					this.opCard);
			if (nextPos != -1) {
				List<OpType> recv = new ArrayList<>();
				recv.add(OpType.QiangGangHu);

				set.setLastGangCard(this.opCard);
				set.setLastOpPos(this.opPos);
				set.setCurOpCard(nextPos);
				List<Integer> posList = new ArrayList<>();
				posList.add(nextPos);
				NextRoundOpPos next = new NextRoundOpPos(posList, recv,
						this.round);
				this.round.nextRoundOpList.add(next);
			}

			this.round.tryEndRound();
			return ret;
		}

		// 3.0接杠
		public int op_JieGang(WebSocketRequest request) {

			// 操作错误
			if (!recieveOpTypes.contains(OpType.JieGang)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}

			// pos 碰牌
			int ret = set.lastOutCard;
			if (!pos.doJieGang(set.lastOutCard)) {
				request.error(ErrorCode.NotAllow, "not doGang");
				return -1;
			}
			// 如果是游金状态下点过直接跳。
			this.round.opType = OpType.JieGang;
			this.opType = OpType.JieGang;
			request.response();

			this.set.clearLastOutCard();
			this.round.tryEndRound();
			return ret;
		}

		// 3 接打牌
		// 3.1过
		public int op_Pass(WebSocketRequest request) {
			// 操作错误
			if (!recieveOpTypes.contains(OpType.Pass)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}

			this.round.opType = OpType.Pass;
			this.opType = OpType.Pass;
			request.response();

			this.round.tryEndRound();
			return 0;
		}

		// 3.2碰
		public int op_Peng(WebSocketRequest request) {
			// 操作错误
			if (!recieveOpTypes.contains(OpType.Peng)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// pos 碰牌
			int ret = this.set.lastOutCard;
			if (!pos.doPeng(this.set.lastOutCard)) {
				request.error(ErrorCode.NotAllow, "3not find cardID:"
						+ this.set.lastOutCard);
				return -1;
			}

			this.round.opType = OpType.Peng;
			this.opType = OpType.Peng;
			request.response();

			this.set.clearLastOutCard();
			this.round.tryEndRound();
			return ret;
		}



		/**
		 * 单游
		 * 
		 * @return
		 */
		public int op_DanYou(WebSocketRequest request) {

			if (!recieveOpTypes.contains(OpType.DanYou)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.DanYou;
			this.round.opType = OpType.DanYou;
			this.opType = OpType.DanYou;
			round.isSetHuEnd = true;
			request.response();

			this.round.tryEndRound();
			return HuType.DanYou.value();
		}

		/**
		 * 双游
		 * 
		 * @return
		 */
		public int op_ShuangYou(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.ShuangYou)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.ShuangYou;
			this.round.opType = OpType.ShuangYou;
			this.opType = OpType.ShuangYou;
			round.isSetHuEnd = true;
			request.response();

			this.round.tryEndRound();
			return HuType.ShuangYou.value();
		}

		/**
		 * 三游
		 * 
		 * @return
		 */
		public int op_SanYou(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.SanYou)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.SanYou;
			this.round.opType = OpType.SanYou;
			this.opType = OpType.SanYou;
			round.isSetHuEnd = true;
			request.response();

			this.round.tryEndRound();
			return HuType.SanYou.value();
		}

		/**
		 * 三金倒
		 * 
		 * @param request
		 * @return
		 */
		public int op_SanJinDao(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.SanJinDao)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了三金倒
			set.isSanJin = false;
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.SanJinDao;
			this.round.opType = OpType.SanJinDao;
			this.opType = OpType.SanJinDao;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.SanJinDao.value();
		}

		/**
		 * 抢金
		 * 
		 * @param request
		 * @return
		 */
		public int op_QiangJin(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.QiangJin)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			set.isQiangJin = false;
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;
			// 抢金胡
			pos.qiangJinHu();

			set.posDict.get(opPos).huType = HuType.QiangJin;
			this.round.opType = OpType.QiangJin;
			this.opType = OpType.QiangJin;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.QiangJin.value();
		}

		/**
		 * 四金倒
		 * 
		 * @param request
		 * @return
		 */
		public int op_SiJinDao(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.SiJinDao)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了四金倒
			set.isSanJin = false;
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.SiJinDao;
			this.round.opType = OpType.SiJinDao;
			this.opType = OpType.SiJinDao;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.SiJinDao.value();
		}

		/**
		 * 五金倒
		 * 
		 * @param request
		 * @return
		 */
		public int op_WuJinDao(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.WuJinDao)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了五金倒
			set.isSanJin = false;
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.WuJinDao;
			this.round.opType = OpType.WuJinDao;
			this.opType = OpType.WuJinDao;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.WuJinDao.value();
		}

		/**
		 * 六金倒
		 * 
		 * @param request
		 * @return
		 */
		public int op_LiuJinDao(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.LiuJinDao)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了三金倒
			set.isSanJin = false;
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.LiuJinDao;
			this.round.opType = OpType.LiuJinDao;
			this.opType = OpType.LiuJinDao;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.LiuJinDao.value();
		}

		/**
		 * 十三幺
		 * 
		 * @param request
		 * @return
		 */
		public int op_ShisanYao(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.ShiSanYao)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了十三幺
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			pos.doSSY(this.set.lastOutCard);

			set.posDict.get(opPos).huType = HuType.ShiSanYao;
			this.round.opType = OpType.ShiSanYao;
			this.opType = OpType.ShiSanYao;
			round.isSetHuEnd = true;
			set.setSsySeePos(-1);
			request.response();
			this.round.tryEndRound();
			return HuType.ShiSanYao.value();
		}

		/**
		 * 对对胡
		 * 
		 * @param request
		 * @return
		 */
		public int op_DuiDuiHu(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.DDHu)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}
			// 点击了对对胡
			set.teShuPos = this.opPos;
			set.huPos = this.opPos;

			set.posDict.get(opPos).huType = HuType.DDHu;
			this.round.opType = OpType.DDHu;
			this.opType = OpType.DDHu;
			round.isSetHuEnd = true;
			request.response();
			this.round.tryEndRound();
			return HuType.DDHu.value();
		}

		/**
		 * 明查
		 * 
		 * @param request
		 * @return
		 */
		public int op_See(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.See)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}

			set.posDict.get(opPos).setSsySeeState(SSYSeeState.See);
			this.round.opType = OpType.See;
			this.opType = OpType.See;
			set.addSeePos(opPos, true);

			checkOtherPengGang(set.lastOutCard, opPos);
			

			request.response();
			this.round.tryEndRound();
			return 0;
		}

		/**
		 * 暗查
		 * 
		 * @param request
		 * @return
		 */
		public int op_AnSee(WebSocketRequest request) {
			if (!recieveOpTypes.contains(OpType.AnSee)) {
				request.error(ErrorCode.NotAllow, "");
				return -1;
			}

			set.posDict.get(opPos).setSsySeeState(SSYSeeState.AnSee);
			this.round.opType = OpType.AnSee;
			this.opType = OpType.AnSee;
			set.addSeePos(opPos, false);
			checkOtherPengGang(set.lastOutCard, opPos);
		
			request.response();
			this.round.tryEndRound();
			return 0;
		}

		/**
		 * 清除碰牌
		 */
		public void clearPengCard() {
			for (int i = 0; i < set.room.getPlayerNum(); i++) {
				set.posDict.get(i).clearPeng();
			}
		}

		// 暂未实现 TODO
		public int op_Default() {
			this.round.tryEndRound();
			return 0;
		}

		public int op(WebSocketRequest request, OpType opType, int opCard) {
			int opCardRet = -1;
			if (this.opType != null) {
				// request.error(ErrorCode.NotAllow, "opPos has opered");
				return opCardRet;
			}

			if (null == opType) {
				CommLogD.error("LYMJSetRound op opType == null");
				return opCardRet;
			}

//			boolean checkFlashOut = false;
			switch (opType) {
			case Out:
				opCardRet = op_OutCard(request, opCard);
//				checkFlashOut = true;
				break;
			case Hu:
				opCardRet = op_Hu(request);
				break;
			case QiangGangHu:
				opCardRet = op_QiangGangHu(request);
				break;
			case AnGang:
				opCardRet = op_AnGang(request, opCard);
				break;
			case JieGang:
				opCardRet = op_JieGang(request);
				break;
			case Gang:
				opCardRet = op_Gang(request);
				break;
			case Pass:
				opCardRet = op_Pass(request);
				break;
			case Peng:
				opCardRet = op_Peng(request);
				break;
			case DanYou:
				opCardRet = op_DanYou(request);
				break;
			case ShuangYou:
				opCardRet = op_ShuangYou(request);
				break;
			case SanYou:
				opCardRet = op_SanYou(request);
				break;
			case SanJinDao:
				opCardRet = op_SanJinDao(request);
				break;
			case QiangJin:
				opCardRet = op_QiangJin(request);
				break;
			case SiJinDao:
				opCardRet = op_SiJinDao(request);
				break;
			case WuJinDao:
				opCardRet = op_WuJinDao(request);
				break;
			case LiuJinDao:
				opCardRet = op_LiuJinDao(request);
				break;
			case ShiSanYao:
				opCardRet = op_ShisanYao(request);
				break;
			case See:
				opCardRet = op_See(request);
				break;
			case AnSee:
				opCardRet = op_AnSee(request);
				break;
			// case TingYouJin:
			// opCardRet = op_OutCard(request, opCard);
			// break;
			case DDHu:
				opCardRet = op_DuiDuiHu(request);
				break;
			default:
				break;
			}

			return opCardRet;
		}
	}

	public class NextRoundOpPos {
		public LYMJSetRound fromRound; // 来源于round的后续
		public List<Integer> opPos;
		// 可接受的操作
		public List<OpType> recieveOpTypes = new ArrayList<>();
		public boolean isUsed = false;

		public NextRoundOpPos(List<Integer> opPos, List<OpType> recieveOpTypes,
				LYMJSetRound fromRound) {
			this.opPos = opPos;
			this.recieveOpTypes = recieveOpTypes;
			this.fromRound = fromRound;
		}
	}

	public LYMJRoom<?> room;
	public LYMJRoomSet set;

	public int roundID;
	public int startTime;
	public int startPlayTime = 1;
	public int endTime;
	public int endPlayTime = 0;
	public final int MaxOpWaitTime = 0; // 8000; 操作等待时间
	public Hashtable<Integer, RoundPos> roundPosDict = new Hashtable<>();
	public boolean isSetHuEnd = false;
	public final int midLeaveSec = 180;
	public OpType opType = null; // 是否操作出牌
	public List<NextRoundOpPos> nextRoundOpList = new ArrayList<>();
	// public boolean IsOutCardRecieved = false; // 出牌是否已经被人接收
	public LYMJSetRound waitDealRound = null; // 等待接受处理的round
	public boolean debugWait = false; //
	public boolean ismidLeave = true;
	public int playerNum;
	private boolean isQZM = true;// T 全自摸，F半自摸

	private int waitOpPos;

	public LYMJSetRound(LYMJRoomSet set, int roundID) {
		this.roundID = roundID;
		this.set = set;
		this.isQZM = set.isQZM;
		this.room = set.room;
		this.playerNum = room.getPlayerNum();
		this.startTime = CommTime.nowSecond();
	}

	public void clear() {
		roundID = 1;
		roundPosDict.clear();
		nextRoundOpList.clear();
		waitDealRound = null;
	}

	public int getOpPos() {
		int ret = -1;
		for (int pos : roundPosDict.keySet()) {
			ret = pos;
			break;
		}
		return ret;
	}

	public RoundPos getOpPosData() {
		RoundPos ret = null;
		for (RoundPos pos : roundPosDict.values()) {
			ret = pos;
			break;
		}
		return ret;
	}

	public LYMJSetRound getPreRound() {
		if (roundID - 2 < 0)
			return null;
		return this.set.historyRound.get(roundID - 2);
	}

	public void notifyStart() {
		SLYMJ_StartRound other = SLYMJ_StartRound.make(
				this.set.room.getRoomID(), getNotify_RoundInfo(-1));
		for (int posID = 0; posID < playerNum; posID++) {
			if (roundPosDict.containsKey(posID)) {
				SLYMJ_StartRound joinner = SLYMJ_StartRound.make(
						this.set.room.getRoomID(), getNotify_RoundInfo(posID));
				this.set.room.notify2Pos(posID, joinner);
			} else {
				this.set.room.notify2Pos(posID, other);
			}
		}
	}

	/**
	 * 托管房间POS
	 * 
	 * @param posID
	 * @param lSetRound
	 */
	private void trusteeshipRoomPos(int posID) {
		RoomPosDelegateAbstract<?> roomPos = this.set.room.getPosMgr().getPos(
				posID);

		if (null != roomPos) {
			this.set.room.getPosMgr().clearPosLatelyOutCardTime(roomPos);
			if (roomPos.isTrusteeship()) {
				handCrad(posID);
			}
		}
	}

	public void RobothandCrad(int posID) {
		if (waitOpPos != posID) {
			return;
		}
		WebSocketRequestDelegate request = new WebSocketRequestDelegate();
		LYMJSetPos lymjSetPos = set.getSetPos(posID);
		if (lymjSetPos == null) {
			return;
		}
		List<OpType> opTypes = lymjSetPos.getOpList();
		if (opTypes == null || opTypes.size() <= 0) {
			return;
		}
		OpType opType1 = opTypes.get(0);

		if (lymjSetPos.handCard != null) {
			if (opType1 == null)
				opType1 = OpType.Out;
			// TODO 机器AI处理 by jason
			if (opType1 == OpType.Out) {
				opCard(request, posID, opType1, lymjSetPos.getAutoCard());
			} else if (opType1 == OpType.AnGang) {
				int cid = lymjSetPos.getAnGangCid();
				if (cid == 0) {
					opType1 = OpType.Out;
					opCard(request, posID, opType1, lymjSetPos.handCard.cardID);
				} else {
					opCard(request, posID, opType1, cid);
				}
			} else if (opType1 == OpType.TingYouJin || opType1 == OpType.Ting) {
				opType1 = OpType.Out;
				opCard(request, posID, opType1, lymjSetPos.getAutoCard());
			} else {
				opCard(request, posID, opType1, lymjSetPos.handCard.cardID);
			}
		} else {
			if (opType1 == null) {
				return;
			}
			opCard(request, posID, opType1, 0);
		}
		set.cleanPosOpList(posID);
	}

	public void handCrad(int posID) {
		if (waitOpPos != posID) {
			// CommLogD.error("handCrad waitOpPos : {} != posID : {}
			// ",waitOpPos,posID);
			return;
		}
		WebSocketRequestDelegate request = new WebSocketRequestDelegate();
		LYMJSetPos lymjSetPos = set.getSetPos(posID);
		if (lymjSetPos == null) {
			CommLogD.error("handCrad lymjSetPos == null posID : {}", posID);
			return;
		}
		OpType opType1 = null;
		List<OpType> opTypes = lymjSetPos.getOpList();
		if (opTypes == null || opTypes.size() <= 0) {
			// CommLogD.error("handCrad lymjSetPos.getOpList() == null ||
			// opTypes.size() <= 0");
			return;
		}

		for (int i = 0; i < opTypes.size(); i++) {
			opType1 = checkPosList(opTypes.get(i));
			if (null != opType1) {
				break;
			}
		}

		if (lymjSetPos.handCard != null) {
			if (opType1 == null)
				opType1 = OpType.Out;
			opCard(request, posID, opType1, lymjSetPos.handCard.cardID);
		} else {
			if (opType1 == null) {
				CommLogD.error("handCrad opType1 == null && lymjSetPos.handCard == null");
				return;
			}
			opCard(request, posID, opType1, 0);
		}
		set.cleanPosOpList(posID);

	}

	private OpType checkPosList(OpType opType) {
		if (opType == OpType.ShiSanYao) {// 十三幺
			return opType;
		} else if (opType == OpType.SanJinDao) {// 三金倒
			return opType;
		} else if (opType == OpType.SanYou) {// 三游
			return opType;
		} else if (opType == OpType.ShuangYou) {// 双游
			return opType;
		} else if (opType == OpType.DanYou) {// 单游
			return opType;
		} else if (opType == OpType.QiangJin) {// 抢金
			return opType;
		} else if (opType == OpType.SiJinDao) {// 四金倒
			return opType;
		} else if (opType == OpType.WuJinDao) {// 五金倒
			return opType;
		} else if (opType == OpType.LiuJinDao) {// 六金倒
			return opType;
		} else if (opType == OpType.QiangGangHu) {// 抢杠胡
			return opType;
		} else if (opType == OpType.DDHu) {// 对对胡
			return opType;
		} else if (opType == OpType.Hu) {// 自摸
			return opType;
		} else if (opType == OpType.AnSee) {// 暗查
			return opType;
		} else if (opType == OpType.Pass) {
			return opType;
		} else if (opType == OpType.Out) {
			return opType;
		}
		return null;
	}

	public boolean startWithGetCard(int pos, boolean isNormalMo) {
		// 抓牌
		if (null == this.set.posDict.get(pos).handCard) { // 作弊情况下，已经有手牌
			if (null == this.set.getCard(pos, isNormalMo))
				return false;
		}

		// 检查 明查
		int check_See = check_See(pos, this.set.getSetPos(pos).handCard.cardID);
		if (check_See != -1) {
			RoundPos tmPos = new RoundPos(this, check_See);
			tmPos.addOpType(OpType.ShiSanYao);
			tmPos.addOpType(OpType.Pass);
			this.roundPosDict.put(tmPos.opPos, tmPos);
			set.setSsySeePos(pos);
			return true;
		}
		if (isQZM)
			return QZMgetRound(pos);
		return getRound(pos);

	}

	/**
	 * 开局庄家第一
	 * 
	 * @param pos
	 * @return
	 */
	public boolean startWithGetCard(int pos) {
		if (isQZM)
			return QZMgetRound(pos);
		return getRound(pos);
	}

	/**
	 * 获取回合
	 * 
	 * @param pos
	 *            位置信息
	 * @return
	 */
	public boolean getRound(int pos) {
		RoundPos tmPos = new RoundPos(this, pos);
		tmPos.pos.clearPeng();



		boolean isPosOutJin = set.getlSetPosMgr().isAllPosOutJin();

		if (tmPos.pos.checkYouJin3()) {
			tmPos.pos.isSanYou = true;
			tmPos.addOpType(OpType.SanYou);
		} else if (tmPos.pos.checkSSY(0, 3)) {
			tmPos.addOpType(OpType.ShiSanYao);
		} else if (tmPos.pos.checkYouJin2()) {
			tmPos.pos.isShuangYou = true;
			tmPos.addOpType(OpType.ShuangYou);
		} else if (tmPos.pos.checkYoujin1()) {
			tmPos.pos.isDanYou = true;
			tmPos.addOpType(OpType.DanYou);
			if (tmPos.pos.checkSanJinDao())
				tmPos.addOpType(OpType.SanJinDao);

		} else if (tmPos.pos.checkSanJinDao()) {
			tmPos.addOpType(OpType.SanJinDao);
			if (tmPos.pos.checkYoujin1()) {
				tmPos.pos.isDanYou = true;
				tmPos.addOpType(OpType.DanYou);
			}
		} else if (tmPos.pos.checkDDHu() && !isPosOutJin) {
			tmPos.addOpType(OpType.DDHu);
		} else if (tmPos.pos.checkHu(0) && !isPosOutJin) {
			tmPos.addOpType(OpType.Hu);
		} else {
			tmPos.pos.isDanYou = false;
			tmPos.pos.isShuangYou = false;
			tmPos.pos.isSanYou = false;
		}

		if (tmPos.pos.tingYouJin()) {
			tmPos.addOpType(OpType.TingYouJin);
		} else {
			if (tmPos.pos.checkTingList()) {
				tmPos.addOpType(OpType.Ting);
			}
		}

		if (tmPos.pos.checkAnGang())
			tmPos.addOpType(OpType.AnGang);
		if (tmPos.pos.checkBuGang())
			tmPos.addOpType(OpType.Gang);


		tmPos.addOpType(OpType.Out);
		this.roundPosDict.put(tmPos.opPos, tmPos);

		return true;
	}

	/**
	 * 全自摸的回合
	 * 
	 * @param pos
	 * @return
	 */
	public boolean QZMgetRound(int pos) {
		RoundPos tmPos = new RoundPos(this, pos);

		if (tmPos.pos.checkJinDao(6)) {
			tmPos.addOpType(OpType.LiuJinDao);
		} else if (tmPos.pos.checkJinDao(5)) {
			tmPos.addOpType(OpType.WuJinDao);
		} else if (tmPos.pos.checkJinDao(4)) {
			tmPos.addOpType(OpType.SiJinDao);
		}

		if (tmPos.pos.checkSSY(0, 3)) {
			tmPos.addOpType(OpType.ShiSanYao);
		} else if (tmPos.pos.checkDDHu()) {
			tmPos.addOpType(OpType.DDHu);
		} else if (tmPos.pos.checkQZMHu()) {
			tmPos.addOpType(OpType.Hu);
		}

		if (tmPos.pos.checkTingList()) {
			tmPos.addOpType(OpType.Ting);
		}
		
		if (tmPos.pos.checkAnGang())
			tmPos.addOpType(OpType.AnGang);

		tmPos.addOpType(OpType.Out);
		this.roundPosDict.put(tmPos.opPos, tmPos);
		return true;
	}

	public boolean getYouRound(int pos) {
		// 抓牌
		if (null == this.set.posDict.get(pos).handCard) { // 作弊情况下，已经有手牌
			if (null == this.set.getCard(pos, true))
				return false;
		}
		RoundPos tmPos = new RoundPos(this, pos);
		// if (tmPos.pos.checkHu(0))
		// tmPos.addOpType(OpType.Hu);

		if (tmPos.pos.checkYoujin1()) {
			tmPos.pos.isDanYou = true;
			tmPos.addOpType(OpType.DanYou);
		}
		tmPos.addOpType(OpType.Out);

		this.roundPosDict.put(tmPos.opPos, tmPos);

		return true;
	}

	/**
	 * 三金倒
	 */
	public boolean sanJinDao() {
		for (int i = 0; i < playerNum; i++) {
			if (set.posDict.get(i).checkSanJinDao()) {
				return jinDao(i, OpType.SanJinDao);
			}
		}
		return false;
	}

	/**
	 * 几金倒，开局检查
	 * 
	 * @return
	 */
	public boolean numJinDao() {
		for (int i = 0; i < playerNum; i++) {
			if (set.posDict.get(i).checkJinDao(6)) {
				return jinDao(i, OpType.LiuJinDao);
			} else if (set.posDict.get(i).checkJinDao(5)) {
				return jinDao(i, OpType.WuJinDao);
			} else if (set.posDict.get(i).checkJinDao(4)) {
				return jinDao(i, OpType.SiJinDao);
			}
		}
		return false;
	}

	/**
	 * 检查出现金倒玩家的执行
	 * 
	 * @param i
	 * @param opType
	 * @return
	 */
	private boolean jinDao(int i, OpType opType) {
		set.sanJinPos = i;
		List<OpType> opTypes = new ArrayList<OpType>();
		opTypes.add(opType);
		opTypes.add(OpType.SQPass);
		LYMJRoom_SetRound setRound = new LYMJRoom_SetRound();
		setRound.waitID = 1;
		setRound.startWaitSec = (int) System.currentTimeMillis();
		List<LYMJRoom_RoundPos> lymjRoom_RoundPos = new ArrayList<LYMJRoom_RoundPos>();
		LYMJRoom_RoundPos roundPos = new LYMJRoom_RoundPos();
		roundPos.waitOpPos = i;
		waitOpPos = i;
		roundPos.opList = opTypes;
		roundPos.opType = OpType.SQPass;
		lymjRoom_RoundPos.add(roundPos);
		setRound.opPosList = lymjRoom_RoundPos;

		RoundPos tmPos = new RoundPos(this, i);
		tmPos.addOpType(opType);
		tmPos.addOpType(OpType.SQPass);
		roundPosDict.put(i, tmPos);

		this.room
				.notify2Pos(i, SLYMJ_SQOpCard.make(room.getRoomID(), setRound));
		for (int j = 0; j < playerNum; j++) {
			if (i == j)
				continue;
			this.room.notify2Pos(j,
					SLYMJ_SQOpCard.make(room.getRoomID(), setRound));
		}
		set.setPosOpList(i, opTypes);
		// roomPos(i,setRound);
		// handCrad(i);
		trusteeshipRoomPos(i);
		return true;
	}

	/**
	 * 抢金
	 */
	public boolean qiangJin(int posIdx, boolean isT) {
		roundPosDict.clear();
		int pos = (posIdx + 1) % playerNum;
		if (isT) {
			int dPosIdex = (this.set.dPos + 1) % playerNum;
			if (pos == dPosIdex) {
				roundPosDict.clear();
				set.isQiangJin = false;
				startWithGetCard(this.set.dPos);
				notifyStart();
				return false;
			}
		}
		if (set.posDict.get(pos).qiangJin()) {
			set.qiangJinPos = pos;
			set.isQiangJin = true;

			List<OpType> opTypes = new ArrayList<OpType>();
			opTypes.add(OpType.QiangJin);
			opTypes.add(OpType.SQPass);

			LYMJRoom_SetRound setRound = new LYMJRoom_SetRound();
			setRound.waitID = 1;
			setRound.startWaitSec = (int) System.currentTimeMillis();
			List<LYMJRoom_RoundPos> lymjRoom_RoundPos = new ArrayList<LYMJRoom_RoundPos>();
			LYMJRoom_RoundPos roundPos = new LYMJRoom_RoundPos();
			roundPos.waitOpPos = pos;
			waitOpPos = pos;
			roundPos.opList = opTypes;
			roundPos.opType = OpType.SQPass;
			lymjRoom_RoundPos.add(roundPos);
			setRound.opPosList = lymjRoom_RoundPos;

			RoundPos tmPos = new RoundPos(this, pos);
			tmPos.addOpType(OpType.QiangJin);
			tmPos.addOpType(OpType.SQPass);
			roundPosDict.put(pos, tmPos);
			this.room.notify2Pos(pos,
					SLYMJ_SQOpCard.make(room.getRoomID(), setRound));
			for (int j = 0; j < playerNum; j++) {
				if (pos == j)
					continue;
				this.room.notify2Pos(j,
						SLYMJ_SQOpCard.make(room.getRoomID(), setRound));
			}
			set.setPosOpList(pos, opTypes);
			// roomPos(pos,setRound);
			// handCrad(pos);
			trusteeshipRoomPos(pos);
			return true;
		}

		return qiangJin(pos, true);
	}

	// 尝试开始回合, 如果失败，则set结束
	public boolean tryStartRound() {

		LYMJSetRound preRound = getPreRound(); // 前一个可参考的操作round
		// 第一次，庄家作为操作者，抓牌，等待出牌
		if (null == preRound) {
			set.buhuaAndKaijin();
			return true;
		}
		// 如果三金倒 == true 证明有三金倒操作。
		if (set.isSanJin) {
			return true;
		}
		if (!set.isSanJin && set.isQiangJin) {
			return true;
		}

		// 上轮出牌
		if (preRound.opType == OpType.Out) {
			int opPos = preRound.getOpPos();

			// 出牌对应的接手操作
			if (preRound.nextRoundOpList.size() > 0) {
				NextRoundOpPos curOpPos = preRound.nextRoundOpList.remove(0);
				for (int pos : curOpPos.opPos) {
					RoundPos nextPos = new RoundPos(this, pos);
					nextPos.addOpType(curOpPos.recieveOpTypes);

					if (isSSYCha(curOpPos))
						nextPos.addOpType(OpType.Pass);
					this.roundPosDict.put(nextPos.opPos, nextPos);
				}
				this.waitDealRound = preRound; // 本轮，接手处理 preRound
				notifyStart();
				return true;
			}
			// 无人接手
			else {
				// 只能顺序的抓牌，打牌
				opPos = (opPos + 1) % playerNum;
				if (!startWithGetCard(opPos, true))
					return false;
				notifyStart();
				return true;
			}
		}

		if (preRound.opType == OpType.See || preRound.opType == OpType.AnSee) {
			int opPos = preRound.getOpPos();
			// 出牌对应的接手操作
			if (preRound.nextRoundOpList.size() > 0) {
				NextRoundOpPos curOpPos = preRound.nextRoundOpList.remove(0);
				for (int pos : curOpPos.opPos) {
					RoundPos nextPos = new RoundPos(this, pos);
					nextPos.addOpType(curOpPos.recieveOpTypes);
					nextPos.addOpType(OpType.Pass);
					this.roundPosDict.put(nextPos.opPos, nextPos);
				}
				this.waitDealRound = preRound; // 本轮，接手处理 preRound
				notifyStart();
				return true;
			}
			// 无人接手
			else {
				opPos = (opPos + 1) % playerNum;
				if (!startWithGetCard(opPos, true))
					return false;
				notifyStart();
				return true;
			}
		}

		// 上一轮接牌， 本轮继续出牌
		if (preRound.opType == OpType.Peng) {

			RoundPos nextPos = new RoundPos(this, preRound.getOpPos());
			if (nextPos.pos.tingYouJin()) {
				nextPos.addOpType(OpType.TingYouJin);
			} else {
				if (nextPos.pos.checkTingList()) {
					nextPos.addOpType(OpType.Ting);
				}
			}
			if (nextPos.pos.checkAnGang())
				nextPos.addOpType(OpType.AnGang);
			nextPos.addOpType(OpType.Out);
			this.roundPosDict.put(nextPos.opPos, nextPos);
			// nextPos.pos.pengHand();
			// set.pengHand(preRound.getOpPos());
			notifyStart();
			return true;
		}
		// 上一轮明杠，等抢胡，或者继续抓牌
		if (preRound.opType == OpType.Gang || preRound.opType == OpType.JieGang) {
			// 上次的出牌，需要继续处理
			if (preRound.nextRoundOpList.size() > 0) {
				NextRoundOpPos curOpPos = preRound.nextRoundOpList.remove(0);
				// 继续接手处理 抢杠胡
				for (int pos : curOpPos.opPos) {
					RoundPos nextPos = new RoundPos(this, pos);
					nextPos.addOpType(curOpPos.recieveOpTypes);
					nextPos.addOpType(OpType.Pass);
					this.roundPosDict.put(nextPos.opPos, nextPos);
				}
				this.waitDealRound = preRound; // 本轮，接手处理 preRound
				notifyStart();
				return true;
			} else {
				// 继续抓牌
				int opPos = preRound.getOpPos();
				if (!startWithGetCard(opPos, false))
					return false;
				notifyStart();
				return true;
			}
		}
		// 上一轮暗杠，本轮继续抓牌
		if (preRound.opType == OpType.AnGang) {
			if (!startWithGetCard(preRound.getOpPos(), false))
				return false;
			notifyStart();
			return true;
		}
		// 上一轮放弃接牌
		if (preRound.opType == OpType.Pass) {
			// 判断双游状态的时候。

			if (preRound.waitDealRound != null) {
				preRound = preRound.waitDealRound;
			}
			// 上次的出牌，需要继续处理
			if (preRound.nextRoundOpList.size() > 0) {
				NextRoundOpPos curOpPos = preRound.nextRoundOpList.remove(0);
				// 继续接手处理
				for (int pos : curOpPos.opPos) {
					RoundPos nextPos = new RoundPos(this, pos);
					nextPos.addOpType(curOpPos.recieveOpTypes);
					nextPos.addOpType(OpType.Pass);
					this.roundPosDict.put(nextPos.opPos, nextPos);
				}
				this.waitDealRound = preRound; // 本轮，接手处理 preRound
				notifyStart();
				return true;
			} else {

				if (preRound.opType == OpType.Out) {
					// 无法再处理了，下家抓牌
					int opPos = preRound.getOpPos();
					opPos = (opPos + 1) % playerNum;
					if (!startWithGetCard(opPos, true))
						return false;
				} else if (preRound.opType == OpType.Gang) {
					// 继续抓牌
					int opPos = preRound.getOpPos();

					// int nextPos = (opPos + 1) % playerNum;

					int isQZH = checkQtherQiang(set.getCurOpCard());
					if (isQZH == 1) {
						return true;
					} else if (isQZH == 0) {
						return false;
					}

					if (!startWithGetCard(opPos, false))
						return false;
				} else {

					// int opPos = preRound.getOpPos();
					int isQZH = checkQtherQiang(set.getCurOpCard());
					if (isQZH == 1) {
						return true;
					} else if (isQZH == 0) {
						return false;
					}
					
					if (set.getSsyOpPos() >= 0) {
						int ssyOpPos = (set.getSsyOpPos() + 1) % playerNum;
						if (!startWithGetCard(ssyOpPos, true))
							return false;
						set.setSsyOpPos(-1);
						notifyStart();
						return true;
					}
					
					if (set.getSsySeePos() >= 0) {
						startWithGetCard(set.getSsySeePos());
						set.setSsySeePos(-1);
						notifyStart();
						return true;
					}
					
					
					for (int i = 0; i < playerNum; i++) {
						if (set.posDict.get(i).handCard != null) {
							RoundPos nextPos = new RoundPos(this, i);
							nextPos.addOpType(OpType.Out);
							this.roundPosDict.put(nextPos.opPos, nextPos);
						}
					}
				}
				notifyStart();
				return true;
			}
		}

		return false;
	}

	// 每200ms更新1次 返回是否已经结束 秒
	@SuppressWarnings("unused")
	public boolean update(int sec) {
		boolean isEnd = false;
		// 已经结束
		if (endTime != 0) {
			if (endTime >= startTime) {
				return true;
			}
			return false;
		}
		// 操作延时，执行默认操作
		if (MaxOpWaitTime != 0
				&& sec > startTime + startPlayTime + MaxOpWaitTime) {
			for (RoundPos roundPos : roundPosDict.values()) {
				roundPos.op_Default();
			}
			return false;
		}
//		if (midLeaveSec != 0 && sec > startTime + startPlayTime + midLeaveSec
//				&& ismidLeave) {
//
//			long pid = set.room.getPosMgr().getPos(this.getOpPos()).pid;
//			if (!RobotMgr.getInstance().isRobot((int) pid)) {
//				Player player = PlayerMgr.getInstance().getPlayer(pid);
//				player.getFeature(PlayerRoom.class).addMidLeave();
//				ismidLeave = false;
//			}
//		}

		if (debugWait)
			return false;
		return isEnd;
	}

	// 每一个pos操作成功，都尝试调用end
	public void tryEndRound() {
		boolean allOp = true;

		// 遍历检查是否每个人都执行完毕了
		for (RoundPos pos : roundPosDict.values()) {
			if (pos.opType == null) {
				allOp = false;
				break;
			}
		}

		if (allOp) {
			this.endTime = CommTime.nowSecond();
		}
	}

	/**
	 * 
	 * @param request
	 * @param opIndex
	 *            -1
	 * @param opHandCard
	 *            0
	 * @param opType
	 */
	public void forceOp(WebSocketRequest request, int opIndex, int opHandCard,
			OpType opType) {
		for (RoundPos pos : roundPosDict.values()) {
			OpType opType2 = opType != null ? opType : pos.recieveOpTypes
					.get(0);

			if (pos.opType != null)
				continue;

			int opCard = 0;
			switch (opType2) {
			case Out:
				if (opIndex >= 0) {
					opCard = pos.pos.privateCards.get(opIndex).cardID;
				} else {
					if (0 == opHandCard)
						opCard = pos.pos.handCard.cardID;
					else {
						pos.pos.handCard = set.setCard.getCardByID(opHandCard);
						opCard = opHandCard;
					}
				}
				int ret = pos.op_OutCard(request, opCard);
				if (ret > 0) {
					// pos.onOutCard();
				}
				break;
			case Peng:
				pos.op_Peng(request);
				break;
			case JieGang:
				pos.op_JieGang(request);
				break;
			case Gang:
				pos.op_Gang(request);
				break;
			case AnGang:
				if (opIndex >= 0) {
					opCard = pos.pos.privateCards.get(opIndex).cardID;
				}
				pos.op_AnGang(request, opCard);
				break;
			case Pass:
				pos.op_Pass(request);
				break;
			case Hu:
				pos.op_Hu(request);
				break;
			case QiangGangHu:
				pos.op_QiangGangHu(request);
				break;
			case DanYou:
				pos.op_DanYou(request);
				break;
			case ShuangYou:
				pos.op_ShuangYou(request);
				break;
			case SanYou:
				pos.op_SanYou(request);
				break;
			case SanJinDao:
				pos.op_SanJinDao(request);
				break;
			case QiangJin:
				pos.op_QiangJin(request);
				break;
			case SiJinDao:
				pos.op_SiJinDao(request);
				break;
			case WuJinDao:
				pos.op_WuJinDao(request);
				break;
			case LiuJinDao:
				pos.op_LiuJinDao(request);
				break;
			case ShiSanYao:
				pos.op_ShisanYao(request);
				break;
			case See:
				pos.op_See(request);
				break;
			case AnSee:
				pos.op_AnSee(request);
				break;
			// case TingYouJin:
			// pos.op_TingYouJin(request);
			// break;
			default:
				break;
			}
			break;
		}
	}

	// 操作
	// ==================================================================================================
	public void opCard(WebSocketRequest request, int opPos, OpType opType,
			int opCard) {
		RoundPos pos = roundPosDict.get(opPos);
		if (null == pos) {
			request.error(ErrorCode.NotAllow, "opPos has no round power");
			return;
		}

		int opCardRet = pos.op(request, opType, opCard);
		if (opCardRet >= 0) {
			LYMJSet_Pos posInfoOther = set.posDict.get(opPos).getNotify(false);
			LYMJSet_Pos posInfoSelf = set.posDict.get(opPos).getNotify(true);
			room.notify2Pos(opPos, SLYMJ_PosOpCard.make(room.getRoomID(),
					opPos, posInfoSelf, opType, opCardRet, pos.isFlash), true);
			for (int i = 0; i < playerNum; i++) {
				if (i == opPos)
					continue;
				room.notify2Pos(i, SLYMJ_PosOpCard.make(room.getRoomID(),
						opPos, posInfoOther, opType, opCardRet, pos.isFlash),
						false);
			}
		}
	}

	/**
	 * 获取本轮信息
	 * 
	 * @param pos
	 *            位置
	 * @param isT
	 *            托管状态下判断
	 * @return
	 */
	public LYMJRoom_SetRound getNotify_RoundInfo(int pos) {
		LYMJRoom_SetRound ret = new LYMJRoom_SetRound();
		ret.waitID = roundID;
		ret.startWaitSec = startTime;

		for (RoundPos roundPos : roundPosDict.values()) {
			// 自己 或 公开
			if (pos == roundPos.opPos || roundPos.publicWait) {
				LYMJRoom_RoundPos data = new LYMJRoom_RoundPos();
				data.opList = roundPos.recieveOpTypes;
				data.tingYouList = roundPos.pos.tingYous;
				data.LastOpCard = roundPos.set.lastOutCard;
				data.tingList = roundPos.pos.getTingList();
				waitOpPos = roundPos.opPos;
				data.waitOpPos = roundPos.opPos;
				ret.opPosList.add(data);
				set.setPosOpList(pos, data.opList);
				RoomPosDelegateAbstract<?> roomPos = this.set.room.getPosMgr()
						.getPos(waitOpPos);
				if (null != roomPos)
					this.set.room.getPosMgr()
							.clearPosLatelyOutCardTime(roomPos);
				set.setLastShotTime(CommTime.nowSecond());

			}
		}

		return ret;
	}

	/**
	 * 检查抢杠胡
	 * 
	 * @param opPos
	 * @return 1：其他人可以抢杠胡 2、没有人，3、不是抢杠胡操作
	 */
	public int checkQtherQiang(int opPos) {
		if (set.getCurOpCard() == -1)
			return -1;
		LYMJSetPos lSetPos = set.getSetPos(opPos);
		if (lSetPos.opType == OpType.QiangGangHu) {
			int nextPosidx = check_LowerQiangGangHu(lSetPos.posID,
					set.getLastGangCard());
			if (nextPosidx != -1) {
				RoundPos nextPos = new RoundPos(this, nextPosidx);
				nextPos.addOpType(OpType.QiangGangHu);
				nextPos.addOpType(OpType.Pass);
				set.getSetPos(nextPosidx).opType = OpType.QiangGangHu;
				set.setCurOpCard(nextPosidx);
				this.roundPosDict.put(nextPos.opPos, nextPos);
				notifyStart();
				return 1;
			}
			// 继续抓牌

			if (!startWithGetCard(set.getLastOpPos(), false)) {
				set.cleanLastQGH();
				return 0;
			}
			notifyStart();
			return 1;
		}
		set.cleanLastQGH();
		return -1;
	}

	/**
	 * 检查 明查 抓牌
	 */
	public int check_See(int curOpPos, int curCardID) {
		int ret = -1;
		List<Integer> seePosList = set.getSeePosList();
		for (Integer intr : seePosList) {
			LYMJSetPos pos = this.set.posDict.get(intr);
			if (pos.getSsySeeState() == SSYSeeState.See) {
				if (pos.checkSSY(curCardID, 1)) {
					ret = intr;
					break;
				}
			}
		}
		return ret;
	}

	/**
	 * 检查 暗查 打牌
	 * 
	 * @return
	 */
	public int check_AnSee(int curOpPos, int curCardID) {
		int ret = -1;
		List<Integer> anSeePosList = set.getAnSeePosList();
		for (Integer intr : anSeePosList) {
			LYMJSetPos pos = this.set.posDict.get(intr);
			if (pos.getSsySeeState() == SSYSeeState.AnSee) {
				if (pos.checkSSY(curCardID, 2)) {
					ret = intr;
					break;
				}
			}
		}
		return ret;
	}

	/**
	 * 检查下家听 十三幺
	 * 
	 * @return
	 */
	public int check_TingSSY(int curOpPos) {
		int ret = -1;

		LYMJSetPos pos = this.set.getSetPos(curOpPos);
		pos.calcHuFanTTT();
		if (pos.getSsySeeState() == SSYSeeState.Allow) {
			ret = curOpPos;
			return ret;
		}
		return ret;
	}

	public boolean isSSYCha(NextRoundOpPos curOpPos) {
		if (curOpPos.recieveOpTypes.size() <= 2) {
			if (curOpPos.recieveOpTypes.contains(OpType.See)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 检查下家 碰
	 * 
	 * @return
	 */
	public int check_LowerPeng(int curOpPos, int curCardID) {
		int ret = -1;
		int nextPos = (curOpPos + 1) % playerNum;

		LYMJSetPos pos = this.set.getSetPos(nextPos);
		if (pos.checkPeng(curCardID)) {
			ret = nextPos;
			return ret;
		}
		return ret;
	}

	public int check_otherPeng(int curOpPos, int curCardID) {
		int ret = -1;
		for (int i = 1; i < playerNum; i++) {
			int nextPos = (curOpPos + i) % playerNum;
			LYMJSetPos pos = this.set.posDict.get(nextPos);
			if (pos.checkPeng(curCardID)) {
				ret = nextPos;
				break;
			}
		}

		return ret;
	}

	// 检测其他人是否可以接杠
	public int check_otherJieGang(int curOpPos, int curCardID) {
		int ret = -1;
		if (isQZM)
			return ret;	
		for (int i = 1; i < playerNum; i++) {
			int nextPos = (curOpPos + i) % playerNum;
			LYMJSetPos pos = this.set.posDict.get(nextPos);
			if (pos.checkJieGang(curCardID)) {
				ret = nextPos;
				break;
			}
		}

		return ret;
	}

	// 检测可以抢杠胡的操作者
	public int check_LowerQiangGangHu(int curOpPos, int curCardID) {
		int nextPos = (curOpPos + 1) % playerNum;
		if (nextPos == set.getLastOpPos()) {
			return -1;
		}
		LYMJSetPos pos = this.set.posDict.get(nextPos);
		if (pos.checkQiangGangHu(curCardID)) {
			return nextPos;
		}
		return check_LowerQiangGangHu(nextPos, curCardID);
	}

	// 检测可以抢杠胡的操作者
	public int check_otherQiangGangHu(int curOpPos, int curCardID) {
		int ret = -1;
		for (int i = 1; i < playerNum; i++) {
			int nextPos = (curOpPos + i) % playerNum;
			LYMJSetPos pos = this.set.posDict.get(nextPos);
			if (pos.checkQiangGangHu(curCardID)) {
				pos.opType = OpType.QiangGangHu;
				ret = nextPos;
				break;
			}
		}

		return ret;
	}

}
