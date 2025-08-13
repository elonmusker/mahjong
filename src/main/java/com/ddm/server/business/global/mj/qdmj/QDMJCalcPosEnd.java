package com.ddm.server.business.global.mj.qdmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;
import com.ddm.common.cenum.mj.MJCEnum.MJHuOpType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 青岛麻将结算
 * 
 * @author Huaxing
 *
 */
public class QDMJCalcPosEnd extends AbsCalcPosEnd {

//	private int huPoint = 0;	//胡分
	private int huangZhuang = 0;//慌庄
	private int diFenPoint = 0;	//底分
	private int gangPoint = 0;	//杠
	private int jieGangPoint = 0;//接杠
	private int anGangPoint = 0;//暗杠
	private int kouTingPoint = 0;//扣听
	private int GSKHPoint = 0;	//杠上开花
	private int QGPoint = 0;	//抢杠
	private int ziMoPoint = 0;//自摸
	private int zhuoPaoPoint = 0;//点炮
	private int tianHuPoint = 0;//天胡
	private int diHuPoint = 0;//地胡
	private int tianGangPoint = 0;//天杠
	private int HHDDHPoint = 0;//豪华七对
	private int DDUIPoint = 0;//对对胡
	private int QIDUIPoint = 0;//七对
	private int shouBaYiPoint = 0;//手把一
	private int QYSPoint = 0;//清一色
	private int HYSPoint = 0;//混一色
	private int QingLongPoint = 0;//青龙
	private int SanAnKePoint = 0;//三暗刻
	private int BQRPoint = 0;//不求人
	private int HDLPoint = 0;//海底捞月
	public QDMJCalcPosEnd(MJSetPos mSetPos) {
		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
		this.diFenPoint =  set.getGold();
	}

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		return 0;
	}

	public void calcPosEnd(MJSetPos mSetPos) {
		//慌庄
		if (mSetPos.getMJSetRoom().getHuPos() == -1) {
			return;
		}
		
		calcGang(mSetPos);
		
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			setDianPao(mSetPos);
			huDianPaoPai(mSetPos, 1);
		}else if (MJHuOpType.ZiMo.equals(mSetPos.getmHuOpType())) {
			huZiMoPai(mSetPos, 1 );
		}else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			huQGHuPai(mSetPos, 1 );
		}

		calcHuPoint(mSetPos);
		calcKouTingPoint(mSetPos);
		calcHuangZhuangPoint(mSetPos);
	}
	
	public void calcPosPoint(MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
	}
	
	/**
	 * 扣听
	 * */
	public void  calcKouTingPoint(MJSetPos mSetPos) {
		if (HuType.NotHu.equals(mSetPos.getHuType())) {
			return;
		}
		QDMJSetPos setPos = (QDMJSetPos) mSetPos.getMJSetPos();
		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
		if (!setPos.isKouTing()) {
			return;
		}
		if ( MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int point = calcHuDianPaoPai(mSetPos, 2);
			kouTingPoint += point;
			mSetPos.setEndPoint(mSetPos.getEndPoint()  +  kouTingPoint);
			return;
		}
		int num = 2;
		
		int playerNum = set.getRoom().getPlayerNum();
		kouTingPoint += (playerNum - 1) * num;
		for (int i = 0; i < playerNum; i++) {
			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
			if(mjSetPos.getPosId() == mSetPos.getPosId()) continue;
			mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - num);
		}
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  kouTingPoint);
	}
	
	/**
	 * 根据胡的类型加分
	 * */
	public void   calcHuPoint(MJSetPos mSetPos) {
		if (HuType.NotHu.equals(mSetPos.getHuType())) {
			return;
		}
		QDMJSetPos setPos = (QDMJSetPos) mSetPos.getMJSetPos();
		for (OpType opType : setPos.getHuOpTypeList()) {
			switch (opType) {
			case BuQiuR:
				BQRPoint = calcHuPoint(mSetPos, opType);
				break;
			case HaiDiLao:
				HDLPoint = calcHuPoint(mSetPos, opType);
				break;
			case SanAnKe:
				SanAnKePoint = calcHuPoint(mSetPos, opType);
				break;
			case QingLong:
				QingLongPoint = calcHuPoint(mSetPos, opType);
				break;
			case HunYiSe:
				HYSPoint = calcHuPoint(mSetPos, opType);
				break;
			case QingYiSe:
				QYSPoint = calcHuPoint(mSetPos, opType);
				break;
			case DanDiao:
				shouBaYiPoint = calcHuPoint(mSetPos, opType);
				break;
			case DDHu:
				QIDUIPoint = calcHuPoint(mSetPos, opType);
				break;
			case HHDDHu:
				HHDDHPoint = calcHuPoint(mSetPos, opType);
				break;
			case DaDuiPeng:
				DDUIPoint = calcHuPoint(mSetPos, opType);
				break;
			case SiJinDao:
				tianGangPoint = calcHuPoint(mSetPos, opType);
				break;
			case GSKH:
				GSKHPoint = calcHuPoint(mSetPos, opType);
				break;
			case DiHu:
				diHuPoint = calcHuPoint(mSetPos, opType);
				break;
			case TianHu:
				tianHuPoint = calcHuPoint(mSetPos, opType);
				break;
			default:
				CommLogD.info("calcHuPoint not calc opType = "+opType);
				break;
			}
		}
		int huPoint = diHuPoint + tianHuPoint + GSKHPoint+tianGangPoint+ DDUIPoint + HHDDHPoint + QIDUIPoint + shouBaYiPoint + QYSPoint +  HYSPoint+ QingLongPoint + SanAnKePoint + HDLPoint + BQRPoint; 
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  huPoint);
	}
	
	/**
	 * 根据胡的类型加分
	 * */
	public int  calcHuPoint(MJSetPos mSetPos, OpType opType) {
		int num =  calcPointByType(opType);
		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			return calcHuDianPaoPai(mSetPos,num);
		}
		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
		int playerNum = set.getRoom().getPlayerNum();
		int huPoint = (playerNum - 1) * num;
		for (int i = 0; i < playerNum; i++) {
			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
			if(mjSetPos.getPosId() == mSetPos.getPosId()) continue;
			mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - num);
		}
		return huPoint;
	}
	
	/**
	 * 点炮胡类型
	 * */
	public int  calcHuDianPaoPai(MJSetPos mSetPos, int point) {
		int tempPoint = 0;		
		AbsMJSetPos aSetPos = null;
		for (int i = 0 ; i < mSetPos.getRoom().getPlayerNum();i++) {
			int posD = (mSetPos.getPosId() + i) % mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (null == aSetPos)
				continue;
			if (HuType.DianPao.equals(aSetPos.getmSetPos().getHuType())){
				aSetPos.getmSetPos().setDeductPoint(aSetPos.getmSetPos().getDeductPoint() - point);
				tempPoint += point;
			}	
		}
		return tempPoint;
	}
	
	/**
	 * 类型加分
	 * */
	public int calcPointByType(OpType opType) {
		int num = 0;
		switch (opType) {
		
		case TianHu:
		case DiHu:
		case SiJinDao:
			num = 5;
			break;
		case QYS_HHDDHu:
		case HHDDHu:
		case KouTing:
			num = 2;
			break;
		default:
			num = 1;
			break;
		}
		return num;
	}
	
	/**
	 * 慌庄  需要在room哪儿做记录
	 * */
	public void calcHuangZhuangPoint(MJSetPos mSetPos){
		if (HuType.NotHu.equals(mSetPos.getHuType()) || HuType.DianPao.equals(mSetPos.getHuType())) {
			return;
		}
		
		QDMJRoom<?> room = (QDMJRoom<?>) mSetPos.getRoom();
		int num = 1 * room.getHuangZhuangCount();
		
		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
		
		if ( MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {
			int point = calcHuDianPaoPai(mSetPos, num);
			huangZhuang += point;
			mSetPos.setEndPoint(mSetPos.getEndPoint()  +  huangZhuang);
			return;
		}
		
		
		int playerNum = set.getRoom().getPlayerNum();
		huangZhuang += (playerNum - 1) * num;
		for (int i = 0; i < playerNum; i++) {
			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i).getmSetPos();
			if(mjSetPos.getPosId() == mSetPos.getPosId()) continue;
			mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - num);
		}
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  huangZhuang);
	}
	
	/**
	 * 计算杠
	 * */
	public void  calcGang(MJSetPos mSetPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				this.jieGangPoint +=1;
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos).getmSetPos();
				mjSetPos.getMJSetPos().getCalcPosEnd().setDianGangPoint(1);
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 1);

			} else if (type == OpType.AnGang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int anGang = 1 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.anGangPoint += anGang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint()
								+ anGang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
					}
				}
			} else if (type == OpType.Gang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int gang = 1 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.gangPoint += gang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint() + gang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 1);
					}
				}
			}

		}
	}
	/**
	 * 自摸
	 * */
	public void huZiMoPai(MJSetPos mSetPos, int point) {
		if ( !MJHuOpType.ZiMo.equals(mSetPos.getmHuOpType())){
			return;
		}
		if(HuType.NotHu.equals(mSetPos.getHuType()) ){
			return;
		}
		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
		int playerNum = set.getRoom().getPlayerNum();
		ziMoPoint += (playerNum - 1) * point;
		for (int index = 1; index < playerNum; index++) {
			int idx  = (mSetPos.getPosId() + index) % playerNum;
			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(idx).getmSetPos();
			if(mjSetPos.getPosId() == mSetPos.getPosId()) continue;
			mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - point);
		}
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  ziMoPoint);
	}
	
	
	/**
	 * 抢杠胡
	 * */
	public void huQGHuPai(MJSetPos mSetPos, int point) {
		if ( !MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())){
			return;
		}
		
		AbsMJSetPos LastOpPos = mSetPos.getMJSetRoom().getMJSetPos(mSetPos.getMJSetRoom().getLastOpPos());
		
		AbsMJSetPos aSetPos = null;
		for (int i = 0 ; i < mSetPos.getRoom().getPlayerNum();i++) {
			int posD = (mSetPos.getPosId() + i) % mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (null == aSetPos)
				continue;
			if (LastOpPos.getmSetPos().getPosId() == posD){
				aSetPos.getmSetPos().setDeductPoint(aSetPos.getmSetPos().getDeductPoint() - point);
				QGPoint += point;
			}	
		}
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  QGPoint);
	}
	
//	/**
//	 * 杠上开花
//	 * */
//	public void huGSKHPai(MJSetPos mSetPos, int point) {
//		if ( !MJHuOpType.GSKH.equals(mSetPos.getmHuOpType())){
//			return;
//		}
//		QDMJRoomSet set = (QDMJRoomSet) mSetPos.getMJSetRoom();
//		int playerNum = set.getRoom().getPlayerNum();
//		GSKHPoint += (playerNum - 1) * point;
//		for (int index = 1; index < playerNum; index++) {
//			int idx  = (mSetPos.getPosId() + index) % playerNum;
//			MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(idx).getmSetPos();
//			if(mjSetPos.getPosId() == mSetPos.getPosId()) continue;
//			mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - point);
//		}
//		huPoint += GSKHPoint;
//	}
	
	/**
	 * 点炮
	 * */
	public void huDianPaoPai(MJSetPos mSetPos, int point) {
		if (HuType.NotHu.equals(mSetPos.getHuType())){
			return;
		}
		
		
		AbsMJSetPos aSetPos = null;
		for (int i = 0 ; i < mSetPos.getRoom().getPlayerNum();i++) {
			int posD = (mSetPos.getPosId() + i) % mSetPos.getMJSetRoom().getPlayerNum();
			aSetPos = mSetPos.getMJSetRoom().getMJSetPos(posD);
			if (null == aSetPos)
				continue;
			if (/*!HuType.NotHu.equals(aSetPos.getmSetPos().getHuType()) && */ HuType.DianPao.equals(aSetPos.getmSetPos().getHuType())){
//				mSetPos.setEndPoint((mSetPos.getEndPoint() + point));
				aSetPos.getmSetPos().setDeductPoint(aSetPos.getmSetPos().getDeductPoint() - point);
				zhuoPaoPoint += point;
			}	
		}
		mSetPos.setEndPoint(mSetPos.getEndPoint()  +  zhuoPaoPoint);
	}

//	/**
//	 * @return huPoint
//	 */
//	public int getHuPoint() {
//		return huPoint;
//	}

	/**
	 * @return huangZhuang
	 */
	public int getHuangZhuang() {
		return huangZhuang;
	}

	/**
	 * @return diFenPoint
	 */
	public int getDiFenPoint() {
		return diFenPoint;
	}


	/**
	 * @return gangPoint
	 */
	public int getGangPoint() {
		return gangPoint;
	}

	/**
	 * @return jieGangPoint
	 */
	public int getJieGangPoint() {
		return jieGangPoint;
	}

	/**
	 * @return anGangPoint
	 */
	public int getAnGangPoint() {
		return anGangPoint;
	}

	/**
	 * @return kouTingPoint
	 */
	public int getKouTingPoint() {
		return kouTingPoint;
	}

	/**
	 * @return ziMoPoint
	 */
	public int getZiMoPoint() {
		return ziMoPoint;
	}

	/**
	 * @return dianPaoPoint
	 */
	public int getZhuoPaoPoint() {
		return zhuoPaoPoint;
	}

	/**
	 * @return tianHuPoint
	 */
	public int getTianHuPoint() {
		return tianHuPoint;
	}

	/**
	 * @return diHuPoint
	 */
	public int getDiHuPoint() {
		return diHuPoint;
	}

	/**
	 * @return tianGangPoint
	 */
	public int getTianGangPoint() {
		return tianGangPoint;
	}

	/**
	 * @return hHDDHPoint
	 */
	public int getHHDDHPoint() {
		return HHDDHPoint;
	}

	/**
	 * @return dDUIPoint
	 */
	public int getDDUIPoint() {
		return DDUIPoint;
	}

	/**
	 * @return qIDUIPoint
	 */
	public int getQIDUIPoint() {
		return QIDUIPoint;
	}

	/**
	 * @return shouBaYiPoint
	 */
	public int getShouBaYiPoint() {
		return shouBaYiPoint;
	}

	/**
	 * @return qYSPoint
	 */
	public int getQYSPoint() {
		return QYSPoint;
	}

	/**
	 * @return hYSPoint
	 */
	public int getHYSPoint() {
		return HYSPoint;
	}

	/**
	 * @return qingLongPoint
	 */
	public int getQingLongPoint() {
		return QingLongPoint;
	}

	/**
	 * @return sanAnKePoint
	 */
	public int getSanAnKePoint() {
		return SanAnKePoint;
	}

	/**
	 * @return bQRPoint
	 */
	public int getBQRPoint() {
		return BQRPoint;
	}

	/**
	 * @return hDLPoint
	 */
	public int getHDLPoint() {
		return HDLPoint;
	}

	/**
	 * @return gSKHPoint
	 */
	public int getGSKHPoint() {
		return GSKHPoint;
	}

	/**
	 * @return qGPoint
	 */
	public int getQGPoint() {
		return QGPoint;
	}	
}
