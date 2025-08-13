package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;

import java.util.List;

public class LYMJCalcPosEnd {
	public LYMJRoomSet set = null; // 父节点
	public int posID = 0; // 1-4号位置
	public boolean isQZM = true;// T 全自摸，F半自摸
	public LYMJSetPos setPos = null;

	public LYMJCalcPosEnd(LYMJSetPos setPos) {
		this.set = setPos.set;
		this.posID = setPos.posID;
		this.isQZM = setPos.isQZM;
		this.setPos = setPos;
	}

	// 结算杠牌积分
	public void calcGangPoint() {
		for (List<Integer> publicCards : this.setPos.publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			// B类明杠，放杠出3分，接杠的3分
			if (type == OpType.JieGang.value()) {
				this.setPos.jieGangPoint += 4;
				set.posDict.get(fromPos).jieGangPoint -= 4;
				set.posDict.get(fromPos).dianGangPoint -=4;
				setPos.lymjPosPoint.setJieGangPoint(4);
			}
			// 暗杠，其他3人1人出2分，A玩家的6分。
			else if (type == OpType.AnGang.value()) {
				if (isQZM) {
					gangPai(4);
				} else {
					gangPai(2);
				}

			}
			// A类明杠 ，其他3人1人出1分，A玩家得3分。
			else if (type == OpType.Gang.value()) {
				gangPai(1);
			}
		}
	}

	/**
	 * 杠牌
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void gangPai(int point) {
		int playerNum = set.room.getPlayerNum();
		int pointEnd = (playerNum - 1) * point;
		this.setPos.gangPoint += pointEnd;
		for (int index = 1; index < playerNum; index++) {
			set.posDict.get((this.posID + index) % playerNum).gangPoint -= point;
		}
		this.setPos.lymjPosPoint.setGangPoint(pointEnd);
	}

	/**
	 * 补花的积分结算
	 */
	public void buHuaPoint() {
		int count = 0;
		for (int i = 0; i < this.setPos.outCardIDs.size(); i++) {
			int isHua = this.setPos.outCardIDs.get(i) / 100;
			if (isHua >= 51) {
				this.setPos.huaList.add(this.setPos.outCardIDs.get(i));
				count++;
			}
		}
		this.setPos.huaSize = count;
		int huaCount = count - 4;
		if (huaCount == 0) {
			huaPaiPoint(1);
		} else if (huaCount > 0) {
			for (int i = 0; i <= huaCount; i++) {
				huaPaiPoint(1);
			}
		}
	}

	/**
	 * 花牌的积分计算
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void huaPaiPoint(int point) {
		int playerNum = set.room.getPlayerNum();
		int pointEnd = (playerNum - 1) * point;
		this.setPos.huaPoint += pointEnd;
		for (int index = 1; index < playerNum; index++) {
			set.posDict.get((this.posID + index) % playerNum).huaPoint -= point;
		}
		this.setPos.lymjPosPoint.setHuaGangPoint(pointEnd);
	}

	/**
	 * 胡牌的积分计算
	 * 
	 * @param isZhuangjia
	 * @param zPoint
	 *            庄
	 * @param xPoint
	 *            闲
	 * @param xzPoint
	 *            闲赢中庄输的分
	 */
	public void huPai(int point) {
		int playerNum = set.room.getPlayerNum();
		this.setPos.huPoint += (playerNum - 1) * point;
		for (int index = 1; index < playerNum; index++) {
			set.posDict.get((this.posID + index) % playerNum).huPoint -= point;
		}

	}

	// 结算胡牌得分
	public void calcHuPoint() {
		HuType huType = this.setPos.huType;
		int multiple = this.setPos.multiple;
		int ssyHuType = this.setPos.ssyHuType;
		if (huType == HuType.NotHu) {
			return;
		}

		if (huType == HuType.ZiMo) {// 自摸
			huPai(2);
		} else if (huType == HuType.QGH) { // 抢杠胡
			this.setPos.huPoint += 6;
			set.posDict.get(this.setPos.qiangGangPos).huPoint -= 6;
		} else if (huType == HuType.SanJinDao) {// 三金倒
			huPai(multiple);
		} else if (huType == HuType.DanYou) {// 单游
			huPai(multiple);
		} else if (huType == HuType.ShuangYou) {// 双游
			int xPoint = 2 * multiple;
			huPai(xPoint);
		} else if (huType == HuType.SanYou) {// 三游
			int xPoint = 4 * multiple;
			huPai(xPoint);
		} else if (huType == HuType.QiangJin) {// 抢金
			huPai(multiple);
		} else if (huType == HuType.SiJinDao) {// 四金倒
			huPai(multiple);
		} else if (huType == HuType.WuJinDao) {// 五金倒
			int xPoint = 2 * multiple;
			huPai(xPoint);
		} else if (huType == HuType.LiuJinDao) {// 六金倒
			int xPoint = 4 * multiple;
			huPai(xPoint);
		} else if (huType == HuType.ShiSanYao) {
			if (ssyHuType == 1) {
				huPai(multiple);
			} else if (ssyHuType == 2) {
				int xPoint = 2 * multiple;
				huPai(xPoint);
			} else if (ssyHuType == 3) {
				int xPoint = 4 * multiple;
				huPai(xPoint);
			}
		} else if (huType == HuType.DDHu) {
			huPai(2);
		}
	}
	
	public void calcPoint ( ) {
		calcGangPoint();
		calcHuPoint();
		buHuaPoint();
	}
	
}
