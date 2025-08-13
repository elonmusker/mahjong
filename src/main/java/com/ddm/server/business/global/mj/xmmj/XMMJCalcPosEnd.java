package com.ddm.server.business.global.mj.xmmj;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.XMMJCfg.XMMJWf;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJCardEnum.MJCardType;
import com.ddm.server.business.global.mjbase.MJCardEnum.MJOpType;
import com.ddm.server.business.global.mjbase.MJCardEnum.XMMJPoint;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;

import java.util.*;

public class XMMJCalcPosEnd extends AbsCalcPosEnd {

	private int huaPoint = 0;
	private int kePoint = 0;
	private int pengPoint = 0;
	private int gangPoint = 0;
	private int anGangPoint = 0;
	private int jinPoint = 0;
	private int lianZhuangPoint = 0;
	@SuppressWarnings("unused")
	private int diFenPoint = 0;
	private int zhuang;
	private int xian;
	private int beiShu = 0;
	private boolean isDaiDaPai = false;
	private boolean isYiKao = false;
	private int jinCardId = 0;
	private int goldPoint = 0;
	private int huPoint = 0;
	public void calcPosEnd(MJSetPos mSetPos) {
		XMMJRoomSet qRoomSet = (XMMJRoomSet) mSetPos.getMJSetRoom();
		XMMJRoom<?> xRoom= (XMMJRoom<?>) qRoomSet.getRoom();
		this.isYiKao = xRoom.isYiKao();
		if (this.isYiKao) {
			//如果连庄数为 0
			this.lianZhuang(qRoomSet);
			this.xian = qRoomSet.getXian();
			this.jinCardId  = mSetPos.jinTypes().get(0);
		} else {
			this.zhuang = qRoomSet.getZhuang();
		}
		this.isDaiDaPai = xRoom.isDaPai();
		this.beiShu = xRoom.getBeiShu();
		if (this.isYiKao) {
			this.lianZhuangPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? qRoomSet.lianZhuang() : 0;
			this.diFenPoint = mSetPos.getMJSetRoom().getDPos() == mSetPos.getPosId() ? this.zhuang : this.xian;
			if (mSetPos.getHuType().equals(HuType.NotHu)) {
				return;
			}
			calcKe(mSetPos);
		}
		calcHua(mSetPos);
		if (this.isYiKao) {
			calcGang(mSetPos);
		} else {
			calcBiJinGang(mSetPos);
		}
		
		goldPoint(qRoomSet,mSetPos);
		calcJin(mSetPos);
		calcHu(mSetPos);

	}
	
	private void goldPoint(XMMJRoomSet qRoomSet,MJSetPos mSetPos) {
		if (qRoomSet.getRoom().getPrizeType() == PrizeType.Gold) {
			this.goldPoint = qRoomSet.getRoom().getBaseMark() ;
			
		}
	}
	
	private void lianZhuang (XMMJRoomSet qRoomSet) {
		//2^4 = 16 , 2的次方
		this.zhuang = (int) Math.pow(2,  4+qRoomSet.lianZhuang());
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
			int cardType = publicCards.get(2) / 100;
			if (type == OpType.JieGang.value()) {
				countCardType(mSetPos, cardType, MJOpType.JieGang);
			} else if (type == OpType.AnGang.value()) {
				countCardType(mSetPos, cardType, MJOpType.AnGang);
			} else if (type == OpType.Gang.value()) {
				countCardType(mSetPos, cardType, MJOpType.Gang);
			} else if (type == OpType.Peng.value()) {
				countCardType(mSetPos, cardType, MJOpType.Peng);
			}
		}
	}
	
	
	/**
	 * 计算杠
	 * 
	 * @param mSetPos
	 */
	private void calcBiJinGang(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			if (type == OpType.JieGang.value()) {
				this.gangPoint +=1;
			} else if (type == OpType.AnGang.value()) {
				this.anGangPoint +=2;
			} else if (type == OpType.Gang.value()) {
				this.gangPoint +=1;
			}
		}
	}

	

	/**
	 * 计算金
	 * 
	 * @param mSetPos
	 */
	private void calcJin(MJSetPos mSetPos) {
		this.jinPoint += mSetPos.isJinCard();
	}

	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case DanYou:
			calcHu(mSetPos, beiShu*1);
			break;
		case ShuangYou:
			calcHu(mSetPos, beiShu*2);
			break;
		case SanYou:
			calcHu(mSetPos, beiShu*3);
			break;
		case TianHu:
			calcHu(mSetPos, XMMJPoint.TianHu.value());
			break;
		case SanJinDao:
			calcHu(mSetPos, XMMJPoint.SanJinDao.value());
			break;
		case PingHu:
			calcHu(mSetPos, XMMJPoint.PingHu.value());
			break;
		case ZiMo:
			calcHu(mSetPos, XMMJPoint.ZiMo.value());
			break;
		case QGH:
			calcHu(mSetPos, XMMJPoint.QGH.value());
			break;
		case QiangJin:
			calcHu(mSetPos, XMMJPoint.QiangJin.value());
			break;
		default:
			break;
		}
	}

	public static final int HuMultiple = 2;

	private void calcHu(MJSetPos mSetPos, int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		mCalcEndMap.put(HuMultiple, hu);
		this.huPoint = hu;
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			if (XMMJWf.Dan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos, mCalcEndMap, false);
			} else if (XMMJWf.Quan.ordinal() == mSetPos.getMJSetRoom().getRoom().getWanfa()) {
				calcPoint(mSetPos, mCalcEndMap, true);
			}
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos, mCalcEndMap, false);
		} else {
			calcPoint(mSetPos, mCalcEndMap, true);
		}
	}

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		if (isYiKao) {
			return yiKao(isZhuang,mCalcEndMap);
		} else {
			return biJin(isZhuang,mCalcEndMap);
		}
	}

	private int yiKao (boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		int shuiPoint = this.huaPoint + this.kePoint + this.pengPoint + this.gangPoint + this.anGangPoint + this.jinPoint;
		if (isZhuang) {
			calcPoint = (this.zhuang + shuiPoint) * mCalcEndMap.get(HuMultiple);
		} else {
			calcPoint = (this.xian + shuiPoint) * mCalcEndMap.get(HuMultiple);
		}
		return calcPoint;
	}
	
	private int biJin (boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int calcPoint = 0;
		int shuiPoint = this.huaPoint + this.pengPoint + this.gangPoint + this.anGangPoint + this.jinPoint;
		if (isZhuang) {
			calcPoint = (shuiPoint) + mCalcEndMap.get(HuMultiple) + goldPoint;
		} else {
			calcPoint = (shuiPoint) + mCalcEndMap.get(HuMultiple) + goldPoint;
		}
		return calcPoint;
	}
	
	
	public int getHuaPoint() {
		return huaPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getJinPoint() {
		return jinPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getLianZhuangPoint() {
		return lianZhuangPoint;
	}

	public int getPengPoint() {
		return pengPoint;
	}

	public int getKePoint() {
		return kePoint;
	}

	public int getHuPoint() {
		return huPoint;
	}

	/**
	 * 统计刻牌
	 */
	public void calcKe(MJSetPos mSetPos) {
		List<Integer> integers = getRepeatMJCard(mSetPos.getPrivateCard());
		Set<Integer> uniqueSet = new HashSet<Integer>(integers);
		for (Object temp : uniqueSet) {
			int value = Collections.frequency(integers, temp);
			int key = Integer.parseInt(String.valueOf(temp));
			if (value >= 2) {
				countCardType(mSetPos, key, MJOpType.AnKe);
			}
		}
	}

	public List<Integer> getRepeatMJCard(List<MJCard> players) {
		List<Integer> repeat = new ArrayList<Integer>();
		HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
		for (MJCard string : players) {
			if (hashMap.get(string.type) != null) {
				Integer value = hashMap.get(string.type);
				hashMap.put(string.type, value + 1);
				repeat.add(string.type);
			} else {
				hashMap.put(string.type, 1);
			}
		}
		return repeat;
	}

	private void countCardType(MJSetPos mSetPos, int cardType, MJOpType mOpType) {
		MJCardType mType = checkCardType(cardType);
		countOpType(mSetPos, mType, mOpType);
	}

	private XMMJPoint countOpType(MJSetPos mSetPos, MJCardType mType,
			MJOpType mOpType) {


		XMMJPoint xPoint = XMMJPoint.Not;
		switch (mOpType) {
		case AnKe:
			switch (mType) {
			case JBCard:
				xPoint = XMMJPoint.JBAnKe;
				this.kePoint += xPoint.value();
				break;
			case JCard:
				xPoint = XMMJPoint.JAnKe;
				this.kePoint += xPoint.value();
				break;
			case FCard:
				xPoint = XMMJPoint.FAnKe;
				this.kePoint += xPoint.value();
				break;
			default:
				break;
			}
			break;
		case Peng:
			switch (mType) {
			case JCard:
				xPoint = XMMJPoint.JPeng;
				this.pengPoint += xPoint.value();
				break;
			case FCard:
				xPoint = XMMJPoint.FPeng;
				this.pengPoint += xPoint.value();
				break;
			default:
				break;
			}
			break;
		case Gang:
			if (isDaiDaPai) {
				switch (mType) {
				case JBCard:
					xPoint = XMMJPoint.JBGang;
					this.gangPoint += xPoint.value();
					break;
				case JCard:
					xPoint = XMMJPoint.JGang;
					this.gangPoint += xPoint.value();
					break;
				case HuaCard:
					xPoint = XMMJPoint.FGang;
					this.gangPoint += xPoint.value();
					break;
				default:
					break;
				}
			} else {
				xPoint = XMMJPoint.Gang;
				this.gangPoint += xPoint.value();

			}
			break;
		case AnGang:
			if (isDaiDaPai) {
				switch (mType) {
				case JBCard:
					xPoint = XMMJPoint.JBAnGang;
					this.anGangPoint += xPoint.value();
					break;
				case JCard:
					xPoint = XMMJPoint.JAnGang;
					this.anGangPoint += xPoint.value();
					break;
				case HuaCard:
					xPoint = XMMJPoint.FAnGang;
					this.anGangPoint += xPoint.value();
					break;
				default:
					break;
				}
			} else {
				xPoint = XMMJPoint.AnGang;
				this.anGangPoint += xPoint.value();

			}
			break;
		case JieGang:
			if (isDaiDaPai) {
				switch (mType) {
				case JBCard:
					xPoint = XMMJPoint.JBGang;
					this.gangPoint += xPoint.value();
					break;
				case JCard:
					xPoint = XMMJPoint.JGang;
					this.gangPoint += xPoint.value();
					break;
				case FCard:
					xPoint = XMMJPoint.FGang;
					this.gangPoint += xPoint.value();
					break;
				default:
					break;
				}
			} else {
				xPoint = XMMJPoint.BuGang;
				this.gangPoint += xPoint.value();

			}
			break;
		case Not:
			break;
		default:
			break;
		}
		return xPoint;
	}

	private MJCardType checkCardType(int cardType) {
		if (cardType >= 10 && cardType <= 40) {
			// 基本牌型 暗刻
			return MJCardType.JBCard;
		} else if (cardType >= 41 && cardType <= 44) {
			// 箭牌型 暗刻
			return MJCardType.JCard;
		} else if (cardType >= 45 && cardType < 47) {
			// 风牌型 暗刻
			return MJCardType.FCard;
		} else if (this.jinCardId >= 41 && cardType == 47) {
			return MJCardType.FCard;
		} else if (this.jinCardId <= 40 && cardType == 47) {
			return MJCardType.JBCard;
		}
		return MJCardType.Not;
	}

	/**
	 * 统计花牌
	 */
	public void calcHua(MJSetPos mSetPos) {
		if (mSetPos.sizeHua() == 0)
			return;

		List<Integer> flowerList = new ArrayList<Integer>(mSetPos.getHuaList());
		// 春夏秋冬
		List<Integer> cxqd = Arrays.asList(5501, 5601, 5701, 5801);
		List<Integer> mlzj = Arrays.asList(5101, 5201, 5301, 5401);
		if (this.isYiKao) {
			// 梅兰竹菊
			if (flowerList.size() == 8) {
				flowerList.removeAll(cxqd);
				flowerList.removeAll(mlzj);
				huaPoint += XMMJPoint.AllFlower.value();
			} else if (flowerList.containsAll(cxqd)) {
				flowerList.removeAll(cxqd);
				huaPoint += XMMJPoint.CXQD.value();
			} else if (flowerList.containsAll(mlzj)) {
				flowerList.removeAll(mlzj);
				huaPoint += XMMJPoint.MLZJ.value();
			}
			if (flowerList.size() == 0)
				return;
			this.huaPoint += flowerList.size();

		} else {
			// 梅兰竹菊
			if (flowerList.size() == 8) {
				flowerList.removeAll(cxqd);
				flowerList.removeAll(mlzj);
				huaPoint += XMMJPoint.AllFlower.value();
			} else if (flowerList.containsAll(cxqd)) {
				flowerList.removeAll(cxqd);
				huaPoint += XMMJPoint.CXQD.value();
			} else if (flowerList.containsAll(mlzj)) {
				flowerList.removeAll(mlzj);
				huaPoint += XMMJPoint.MLZJ.value();
			}
			if (flowerList.size() == 0)
				return;
			int  huaSize = flowerList.size();
			huaSize -= 2;
			if (huaSize == 0) {
				this.huaPoint += 1;
			} else if (huaSize > 0) {
				this.huaPoint += huaSize+1;
			}
		}
	}	
}
