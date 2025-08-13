package com.ddm.server.business.global.mj.ygmj;

import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.ReturnHuEnum;
import com.ddm.server.business.global.mjbase.MJCardEnum.YGMJPoint;
import com.ddm.server.business.global.mjbase.MJCardInit;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 余干麻将
 * 
 * @author Huaxing
 *
 */
public class YGMJCalcPosEnd extends AbsCalcPosEnd {
	private List<ReturnHuEnum> returnHuEnums = new ArrayList<>();
	private int huPoint = 0;//胡分数
	private int gangPoint= 0;//杠分
	private int anGangPoint = 0;//暗杠分
	private int feiBaoPoint= 0;//飞宝分
	private int sbflPoint = 0;//四宝飞龙
	private int feiBaoNum = 0;//飞宝次数
	private int sbflNum = 0;//四宝飞龙次数
	private List<OpType> gangTypes = new ArrayList<>();
	public void calcPosEnd(MJSetPos mSetPos) {
		calcHu(mSetPos);
		calcFeiLong(mSetPos);
		calcGang(mSetPos);
	}

	/**
	 * 胡的分数和其他分数
	 * 结算
	 * @param mSetPos
	 */
	public void calcPosPoint(MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
	}

	
	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void calcGang(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			int cardId = publicCards.get(2);
			int cardType = cardId/100;
			if (type == OpType.JieGang.value()) {
				//接杠
				if (mSetPos.jinTypes().contains(cardType)) {
					//四宝飞龙
					//杠宝则由放杠者一家出40分，其他人不用出
					this.pvpPoint(mSetPos,fromPos,YGMJPoint.SBFL.value(),YGMJ_AVG.SBFL);
					return;
				}
				// 杠分
				// 开明杠每家1分
				this.allAvgPoint(mSetPos,YGMJPoint.Gang.value(),YGMJ_AVG.Gang);
				this.gangTypes.add(OpType.JieGang);
			} else if (type == OpType.AnGang.value()) {
				//暗杠每家2分
				this.allAvgPoint(mSetPos,YGMJPoint.AnGang.value(),YGMJ_AVG.AnGang);
				this.gangTypes.add(OpType.AnGang);
			} else if (type == OpType.Gang.value()) {
				if (mSetPos.jinTypes().contains(cardType)) {
					//四宝飞龙
					//杠宝则由放杠者一家出40分，其他人不用出
					this.pvpPoint(mSetPos,fromPos,YGMJPoint.SBFL.value(),YGMJ_AVG.SBFL);
					return;
				}
				//补杠1分
				this.allAvgPoint(mSetPos,YGMJPoint.Gang.value(),YGMJ_AVG.Gang);
				this.gangTypes.add(OpType.Gang);
			}

		}
	}
	
	
	private void calcFeiLong (MJSetPos mSetPos) {
		YGMJSetPos ygmjSetPos = (YGMJSetPos) mSetPos.getMJSetPos();
		int outCardJinSize = ygmjSetPos.getOutCardJinSize();
		MJCardInit mCardInit = mSetPos.mjCardInit(mSetPos.allCards(), true);
		if (null != mCardInit) {
			// 检查身上的金和打出的金是否  >= 4
			if ((mCardInit.getTotalJin() + outCardJinSize) >= 4 ) {
				this.allAvgPoint(mSetPos, 20, YGMJ_AVG.SBFL);
			}
		} else {
			// 检查打出的金是否 >= 4
			if (outCardJinSize >= 4) {
				this.allAvgPoint(mSetPos, 20, YGMJ_AVG.SBFL);
			}
		}
		
	}
	
	
	/**
	 * 计算不同胡类型的分数
	 * @param mSetPos
	 */
	private void calcHuPoint(MJSetPos mSetPos) { 
		YGMJSetPos ygmjSetPos = (YGMJSetPos) mSetPos.getMJSetPos();
		this.returnHuEnums.add(ygmjSetPos.getReturnHuEnum());
		int calcPoint = 0;
		int T_DHuPoint = 0;//天、地胡分数
		if (ReturnHuEnum.PP_DD.equals(ygmjSetPos.getReturnHuEnum())) {
			//单吊碰碰胡
			calcPoint = YGMJPoint.PP_DD.value();
		} else if (ReturnHuEnum.DD_Not.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.QX_SSL_Not.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.PP_Not.equals(ygmjSetPos.getReturnHuEnum())) {
			// 德国七对、德国七星十三烂、德国碰碰胡
			calcPoint = YGMJPoint.DD_Not.value();
			T_DHuPoint = calcPoint;
		} else if (ReturnHuEnum.QX_SSL_Jin.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.SSL_Not.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.DanDiao_Jin.equals(ygmjSetPos.getReturnHuEnum())) {
			// 带宝七星十三烂、德国十三烂、普通单吊
			calcPoint = YGMJPoint.QX_SSL_Jin.value();
		} else if (ReturnHuEnum.DD_Jin.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.Not_Jin.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.PP_Jin.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.SSL_Jin.equals(ygmjSetPos.getReturnHuEnum()) || ReturnHuEnum.DanDiao.equals(ygmjSetPos.getReturnHuEnum())) {
			// 带宝七对、德国平胡、带宝碰碰胡、带宝十三烂
			calcPoint = YGMJPoint.DD_Jin.value();
		} else if (ReturnHuEnum.Normal.equals(ygmjSetPos.getReturnHuEnum())) {
			// 带宝平胡
			calcPoint = YGMJPoint.Normal.value();
			
		}
		
		if (MJHuOpType.ZiMo.equals(mSetPos.getmHuOpType())) {
			//正常分数
			this.calcHu(mSetPos,calcPoint);
			this.calcFeiBao(mSetPos,true);
		} else if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			//普通点炮胡
			this.dianPao(mSetPos,calcPoint,false);
			this.calcFeiBao(mSetPos,false);
		} else if (MJHuOpType.TianHu.equals(mSetPos.getmHuOpType())) {
			//天胡： 每家20分；
			//如果牌型分比天胡要高的取最高牌型分；
			if (T_DHuPoint <= 0) {
				T_DHuPoint = YGMJPoint.TianHu.value();
			}
			
			this.calcHu(mSetPos,T_DHuPoint);
			this.calcFeiBao(mSetPos,true);
			this.returnHuEnums.add(ReturnHuEnum.TianHu);
		} else if (MJHuOpType.DiHu.equals(mSetPos.getmHuOpType())) {
			//地胡：庄家20分，闲家10分；
			//如果牌型分比地胡要高的取最高牌型分
			this.dianPao(mSetPos,YGMJPoint.DiHu.value(),true);
			this.calcFeiBao(mSetPos,false);
			this.returnHuEnums.add(ReturnHuEnum.DiHu);
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			//抢杠胡：原有牌型分*2；
			calcPoint = calcPoint*2;
			this.dianPao(mSetPos,calcPoint,false);
			this.calcFeiBao(mSetPos,true);
			this.returnHuEnums.add(ReturnHuEnum.QGH);
		} else if (MJHuOpType.GSKH.equals(mSetPos.getmHuOpType())) {
			//杠上开花：原有牌型分*2；
			calcPoint = calcPoint*2;
			this.calcHu(mSetPos,calcPoint);
			this.calcFeiBao(mSetPos,true);
			this.returnHuEnums.add(ReturnHuEnum.GSKH);
		}		
	}
	
	/**
	 * 胡算分
	 * @param mSetPos
	 */
	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:	//没胡
		case DianPao://点炮
			break;
		default://计算不同胡类型的分数
			this.calcHuPoint(mSetPos);
			break;
		}
		this.huPoint = mSetPos.getEndPoint();
	}

	public static final int HuMultiple = 1;

	/**
	 * 自摸胡、天胡、杠上开花、抢杠胡
	 * @param mSetPos
	 * @param Multiple
	 */
	private void calcHu(MJSetPos mSetPos, int Multiple) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, Multiple);
		this.calcPoint(mSetPos, mCalcEndMap, true);
	}

	/**
	 * 根据是否庄家计算分数
	 */
	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		int calcHu = mCalcEndMap.get(HuMultiple);
		if (isZhuang) {
			calcPoint = calcHu * 4;
		} else {
			calcPoint = calcHu * 2;
		}
		return calcPoint;
	}
	
	
	/**
	 * 点炮的分数
	 * @param isZhuang
	 * @param mCalcEndMap
	 * @return
	 */
	public int calcDianPaoPoint(boolean isZhuang, int calcHu,boolean isDiHu) {
		int calcPoint = 0;
		if (isZhuang) {
			calcPoint = calcHu * 2;
		} else {
			if (isDiHu) {
				calcPoint = calcHu * 2;
			} else {
				calcPoint = calcHu;
			}
		}
		return calcPoint;
	}

	
	/**
	 * 点炮，地胡
	 * @param mSetPos
	 * @param mCalcEndMap
	 */
	private void dianPao (MJSetPos mSetPos,int calcHu,boolean isDiHu) {
		AbsMJSetPos aSetPos = null;
		this.setDianPao(mSetPos);
		if (mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId()) {
			//庄家
			//庄家，胡
			int calcPoint = calcDianPaoPoint(true,calcHu,isDiHu);
			for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum();i++) {
				aSetPos = mSetPos.getMJSetRoom().getMJSetPos(i);
				if (null == aSetPos)
					continue;
				// 如果是庄家跳过
				if (aSetPos.getmSetPos().getPosId() == mSetPos.getPosId()) 
					continue;
				if (aSetPos.getmSetPos().getPosId() == mSetPos.getMJSetRoom().getLastOpPos()) {
					//点炮方 扣除 双倍分数
					int diaoPaoXian = (calcPoint*2);
					//点炮方
					aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - diaoPaoXian );
					//放炮方
					mSetPos.setEndPoint((mSetPos.getEndPoint() + diaoPaoXian));
				} else {
					//点炮方
					aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint );
					//放炮方
					mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
				}
				//闲家输，分数
			}				
		} else {
			//闲家
			//闲家，胡
			for (int index = 1; index < mSetPos.getMJSetRoom().getPlayerNum(); index++) {
				int posD = (mSetPos.getPosId() + index) % mSetPos.getMJSetRoom().getPlayerNum();
				aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
				// 如果是庄家
				if (mSetPos.getMJSetRoom().getDPos() == aSetPos.getmSetPos().getPosId()) {
					int calcPoint = calcDianPaoPoint(true,calcHu,isDiHu);
					if (aSetPos.getmSetPos().getPosId()== mSetPos.getMJSetRoom().getLastOpPos()) {
						//庄家点炮，庄家扣分
						int diaoPaoXian = (calcPoint*2);
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + diaoPaoXian));
						//输的庄家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - diaoPaoXian);
					} else {
						//闲家点炮，庄家扣分
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						//输的庄家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);	
					}
				} else {
					int calcPoint = calcDianPaoPoint(false,calcHu,isDiHu);
					if (aSetPos.getmSetPos().getPosId()== mSetPos.getMJSetRoom().getLastOpPos()) {
						//闲家点炮，点炮者扣分
						int diaoPaoXian = (calcPoint*2);
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + diaoPaoXian));
						//输的庄家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - diaoPaoXian);
					} else {
						//其他人正常扣分
						//赢的闲家，加分
						mSetPos.setEndPoint((mSetPos.getEndPoint() + calcPoint));
						//输的闲家，扣分
						aSetPos.getmSetPos().setEndPoint(aSetPos.getmSetPos().getEndPoint() - calcPoint);
					}			
				}
			}
		}

	}
	
	/**
	 * 统计飞宝结算
	 * @param jinCardNum
	 * @param isAll 是否三家平分付
	 */
	private void calcFeiBao (MJSetPos mSetPos,boolean isAll) {
		YGMJSetPos ygmjSetPos = (YGMJSetPos) mSetPos.getMJSetPos();
		int outCardJinSize = ygmjSetPos.getOutCardJinSize();
		// 检查玩家打出宝牌的数量 <= 0
		if (outCardJinSize <= 0)
			return;
		this.feiBaoNum = outCardJinSize;
		// 计算打出几个宝牌，共多少分。
		int feiBaoPoint =((int) (Math.pow(3,outCardJinSize ) )* YGMJPoint.FB.value());
		// 每个人的分数
		int everyPoint = feiBaoPoint/3;
		//是否平摊分数
		if (isAll) {
			//所有人平摊的分数
			this.allAvgPoint(mSetPos,everyPoint,YGMJ_AVG.FeiBao);
		} else {
			int dianPoint = everyPoint * (mSetPos.getRoom().getPlayerNum()-1);
			//点炮玩家单独扣分
			this.pvpPoint(mSetPos, mSetPos.getMJSetRoom().getLastOpPos(),dianPoint,YGMJ_AVG.FeiBao);
		}
	}
	
	
	/**
	 * 所有人平摊的分数
	 * @param mSetPos
	 * @param calc
	 */
	private void allAvgPoint (MJSetPos mSetPos,int calc,YGMJ_AVG yAvg) {
		for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
			if (mjSetPos == null)
				continue;
			if (mjSetPos.getPid() == mSetPos.getPid()) {
				int gang = calc * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
				
				if (YGMJ_AVG.FeiBao.equals(yAvg)) {
					//飞宝
					this.feiBaoPoint += gang;
				} else if(YGMJ_AVG.Gang.equals(yAvg)) {
					//杠
					this.gangPoint += gang;
				} else if(YGMJ_AVG.AnGang.equals(yAvg)) {
					//暗杠
					this.anGangPoint += gang;
				} else if (YGMJ_AVG.SBFL.equals(yAvg)) {
					// 四宝飞龙次数
					this.sbflNum+=1;
					// 四宝飞龙
					this.sbflPoint += gang;
				}
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + gang);
			} else {
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - calc);
			}
		}
	}

	/**
	 * 玩家对玩家
	 * 一对一
	 * @param mSetPos
	 * @param lastOpPos
	 * @param calc
	 */
	private void pvpPoint (MJSetPos mSetPos,int lastOpPos,int calc,YGMJ_AVG yAvg) {
		MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(lastOpPos).getmSetPos();
		if (null == mjSetPos)
			return;
		if (YGMJ_AVG.FeiBao.equals(yAvg)) {
			//飞宝
			this.feiBaoPoint += calc;
		} else if (YGMJ_AVG.SBFL.equals(yAvg)) {
			//四宝飞龙
			this.sbflPoint += calc;
		}
		mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - calc);
		mSetPos.setDeductPoint(mSetPos.getDeductPoint() + calc);
	}
	
	public static enum YGMJ_AVG {
		Not(0), // 空	
		Gang(6),//杠
		AnGang(5),//暗杠
		FeiBao(6),//飞宝
		SBFL(7),
		
		
		;
		private int value;

		private YGMJ_AVG(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}

	public List<ReturnHuEnum> getReturnHuEnums() {
		return returnHuEnums;
	}

	public int getHuPoint() {
		return huPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getFeiBaoPoint() {
		return feiBaoPoint;
	}

	public int getSbflPoint() {
		return sbflPoint;
	}

	public int getFeiBaoNum() {
		return feiBaoNum;
	}

	public int getSbflNum() {
		return sbflNum;
	}

	public List<OpType> getGangTypes() {
		return gangTypes;
	}

	
	
	
}
