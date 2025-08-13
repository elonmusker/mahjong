package com.ddm.server.business.global.mj.npgzmj;

import com.ddm.common.cenum.mj.MJCEnum.*;
import com.ddm.server.business.global.mjbase.MJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsCalcPosEnd;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 光泽麻将结算
 * @author Huaxing
 *
 */
public class NPGZMJCalcPosEnd extends AbsCalcPosEnd {

	private int gangPoint = 0;	
	private int jieGangPoint = 0;
	private int anGangPoint = 0;
	private int huPoint = 0;
	private int zhaMaPoint = 0;
	private int yaPoint = 0;
	private int zhongPos = -1;
	private String zhongName = "";
	private List<Integer> maCardList = new ArrayList<>(); //扎码的牌
	
	public void calcPosEnd(MJSetPos mSetPos) {
		NPGZMJSetCard nSetCard= (NPGZMJSetCard) mSetPos.getMJSetCard();
		NPGZMJRoomSet setRoom = (NPGZMJRoomSet) mSetPos.getMJSetRoom();
		if (mSetPos.getRoom().getWanfa() == NPGZMJCfg.ZhaMa159.ordinal()) {
			if (!HuType.NotHu.equals(mSetPos.getHuType()) && !HuType.DianPao.equals(mSetPos.getHuType())) {
				this.zhaMaPoint = nSetCard.calcZhongMaCnt();
				this.maCardList = nSetCard.calcZhongMaList();
			}
		} else {
			this.zhaMaPoint = -1;
			if (setRoom.getYaZhuList().contains(mSetPos.getPid())) {
				this.maCardList = nSetCard.calcYaMaList();
			}
		}
		calcGang(mSetPos);
		calcHu(mSetPos);
	}
	
	/**
	 * 压中
	 * @param set
	 * @param mSetPos
	 */
	public void yaZhong (NPGZMJRoomSet set,MJSetPos mSetPos) {

		if (!(mSetPos.getRoom().getWanfa() == NPGZMJCfg.ZhaMaYaZhu.ordinal())) {
			return;
		}
		if (!set.getYaZhuList().contains(mSetPos.getPid())) {
			return;
		}
		if (this.maCardList.size() <= 0)
			return;
		int type = this.maCardList.get(0) /100;
		int cardPoint = type % 10;
		int posId= ((mSetPos.getPosId()-1)+cardPoint)%set.getRoom().getPlayerNum();
		this.zhongPos = posId;
		MJSetPos YaSetPos= set.getMJSetPos(posId).getmSetPos();
		RoomPosDelegateAbstract<?> pos = set.getRoom().getPosMgr().getPosByPid(YaSetPos.getPid());
		if (pos != null) {
			this.zhongName = pos.getShortPlayer().name;
		}
		calcYaGang(YaSetPos,mSetPos);
		if (set.getHuPos() == -1) {
			return;
		}
		calcYaHu(YaSetPos,mSetPos);
	}

	public void calcPosPoint (MJSetPos mSetPos) {
		mSetPos.setEndPoint(mSetPos.getEndPoint() + mSetPos.getDeductPoint());
	}

	
	private void calcYaGang (MJSetPos YaSetPos,MJSetPos setPos) {
		countGang(YaSetPos,setPos);
		for (int i = 0; i < setPos.getMJSetRoom().getPlayerNum(); i++) {
			MJSetPos mjSetPos = setPos.getMJSetRoom().getMJSetPos(i)
					.getmSetPos();
			if (mjSetPos == null)
				continue;	
			if (YaSetPos.getPid() == mjSetPos.getPid())
				continue;
			countGangC(mjSetPos,YaSetPos.getPosId(),setPos);
		}
		
	}
	
	private void countGang (MJSetPos YaSetPos,MJSetPos setPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				YaSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				
				this.yaPoint +=3;
				MJSetPos mjSetPos = YaSetPos.getMJSetRoom().getMJSetPos(fromPos).getmSetPos();
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
				setPos.setDeductPoint(setPos.getDeductPoint() + 3);

				
			} else if (type == OpType.AnGang.value()) {
				for (int i = 0; i < YaSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = YaSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == YaSetPos.getPid()) {
						int anGang = 3 * (YaSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.yaPoint += anGang;

						setPos.setDeductPoint(setPos.getDeductPoint()
								+ anGang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
					}
				}
			} else if (type == OpType.Gang.value()) {
				for (int i = 0; i < YaSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = YaSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == YaSetPos.getPid()) {
						int gang = 3 * (YaSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.yaPoint += gang;

						setPos.setDeductPoint(setPos.getDeductPoint() + gang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
					}
				}
			}

		}

	}
	
	
	private void countGangC (MJSetPos mSetPos,int pos,MJSetPos setPos) {
		List<List<Integer>> publicCardList = new ArrayList<List<Integer>>(
				mSetPos.getPublicCardList());
		for (List<Integer> publicCards : publicCardList) {
			int type = publicCards.get(0);
			int fromPos = publicCards.get(1);
			if (type == OpType.JieGang.value()) {
				if (fromPos != pos)
					continue;
				this.yaPoint -=3;
				setPos.setDeductPoint(setPos.getDeductPoint() - 3);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 3);

			} else if (type == OpType.AnGang.value()) {
				this.yaPoint -=3;
				setPos.setDeductPoint(setPos.getDeductPoint() - 3);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 3);

			} else if (type == OpType.Gang.value()) {
				this.yaPoint -=3;
				setPos.setDeductPoint(setPos.getDeductPoint() - 3);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 3);

			}

		}

	}

	private void calcYaHu (MJSetPos YaSetPos,MJSetPos setPos) {
		int calcPoint = calcYaHu(YaSetPos);
		for (int i = 0; i < setPos.getMJSetRoom().getPlayerNum(); i++) {
			MJSetPos mjSetPos = setPos.getMJSetRoom().getMJSetPos(i)
					.getmSetPos();
			if (mjSetPos == null)
				continue;
			if (mjSetPos.getPosId() == YaSetPos.getPosId())
				continue;		
			
			
			//押中的人没胡
			if (YaSetPos.getHuType().equals(HuType.NotHu) || YaSetPos.getHuType().equals(HuType.DianPao)) {
				//检查用户是否胡
				if (!mjSetPos.getHuType().equals(HuType.NotHu) && !mjSetPos.getHuType().equals(HuType.DianPao)) {
					int calcNotPoint = calcYaHu(mjSetPos);
					//押中的人没胡了，判断是平胡还是自摸胡
					if (MJHuOpType.PingHu.equals(mjSetPos.getmHuOpType()) || MJHuOpType.PingHu.equals(mjSetPos.getmHuOpType())) {
						//平胡，目标人扣分，
						if (YaSetPos.getMJSetRoom().getLastOpPos() == YaSetPos.getPosId()) {
							this.yaPoint -= calcNotPoint;
							setPos.setEndPoint(setPos.getEndPoint() - calcNotPoint);
							mjSetPos.setEndPoint(mjSetPos.getEndPoint() + calcNotPoint);
						}
					} else {
						this.yaPoint -= calcNotPoint;
						setPos.setEndPoint(setPos.getEndPoint() - calcNotPoint);
						mjSetPos.setEndPoint(mjSetPos.getEndPoint() + calcNotPoint);
					}
				}
			} else {
				//押中的人 胡了，判断是平胡还是自摸胡
				if (MJHuOpType.PingHu.equals(YaSetPos.getmHuOpType()) || MJHuOpType.QGHu.equals(YaSetPos.getmHuOpType())) {
					//平胡，目标人扣分，
					if (YaSetPos.getMJSetRoom().getLastOpPos() == mjSetPos.getPosId()) {
						this.yaPoint += calcPoint;
						setPos.setEndPoint(setPos.getEndPoint() + calcPoint);
						mjSetPos.setEndPoint(mjSetPos.getEndPoint() - calcPoint);
					}
				} else {
					this.yaPoint += calcPoint;
					setPos.setEndPoint(setPos.getEndPoint() + calcPoint);
					mjSetPos.setEndPoint(mjSetPos.getEndPoint() - calcPoint);
				}
			}
			
			
		}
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
			if (type == OpType.JieGang.value()) {
				this.jieGangPoint +=3;
				MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(fromPos).getmSetPos();
				mjSetPos.getMJSetPos().getCalcPosEnd().setDianGangPoint(3);
				mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
				mSetPos.setDeductPoint(mSetPos.getDeductPoint() + 3);

			} else if (type == OpType.AnGang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int anGang = 3 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.anGangPoint += anGang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint()
								+ anGang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
					}
				}
			} else if (type == OpType.Gang.value()) {
				for (int i = 0; i < mSetPos.getMJSetRoom().getPlayerNum(); i++) {
					MJSetPos mjSetPos = mSetPos.getMJSetRoom().getMJSetPos(i)
							.getmSetPos();
					if (mjSetPos == null)
						continue;
					if (mjSetPos.getPid() == mSetPos.getPid()) {
						int gang = 3 * (mSetPos.getMJSetRoom().getPlayerNum() - 1);
						this.gangPoint += gang;
						mSetPos.setDeductPoint(mSetPos.getDeductPoint() + gang);
					} else {
						mjSetPos.setDeductPoint(mjSetPos.getDeductPoint() - 3);
					}
				}
			}

		}
	}

	
	private int calcYaHu(MJSetPos mSetPos) {
		int calcPoint = 0;
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case ZiMo:
			calcPoint = oTypePoint(mSetPos);
			break;
		case DanDiao:
			calcPoint = oTypePoint(mSetPos);
			break;
		case DDHu:
			calcPoint = oTypePoint(mSetPos);
			break;
		case DaDuiPeng:
			calcPoint = oTypePoint(mSetPos);
			break;
		case DaSanYuan:
			calcPoint = oTypePoint(mSetPos);
			break;
		case QingYiSe:
			calcPoint = oTypePoint(mSetPos);
			break;	
		case TianHu:
			calcPoint = (oTypePoint(mSetPos) + 15);
			break;
		case DiHu:
			calcPoint = (oTypePoint(mSetPos) + 15);
			break;
		case QGH:
			calcPoint = oTypePoint(mSetPos);
			break;
		default:
			break;
		}
		return calcPoint;
	}

	
	
	
	private void calcHu(MJSetPos mSetPos) {
		switch (mSetPos.getHuType()) {
		case NotHu:
		case DianPao:
			break;
		case ZiMo:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		case DanDiao:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		case DDHu:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		case DaDuiPeng:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		case DaSanYuan:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		case QingYiSe:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;	
		case TianHu:
			calcHu(mSetPos,oTypePoint(mSetPos) + 15);
			break;
		case DiHu:
			calcHu(mSetPos,oTypePoint(mSetPos) + 15);
			break;
		case QGH:
			calcHu(mSetPos,oTypePoint(mSetPos));
			break;
		default:
			break;
		}
	}
	
	private int oTypePoint (MJSetPos mSetPos) {
		int point = 0;
		if (mSetPos.getOpType().equals(OpAType.QYS_QGH)) {
			point = 30;
		} else if (mSetPos.getOpType().equals(OpAType.QYS_DaSanYuan)) {
			point = 30;
		} else if (mSetPos.getOpType().equals(OpAType.QYS_HHDDHu)) {
			point = 25;
		} else if (mSetPos.getOpType().equals(OpAType.QYS_DanDiao)) {
			point = 25;
		} else if (mSetPos.getOpType().equals(OpAType.QYS_DDHu)) {
			point = 18;
		} else if (mSetPos.getOpType().equals(OpAType.QYS_DaDuiPeng)) {
			point = 16;
		} else if (mSetPos.getOpType().equals(OpAType.DaSanYuan)) {
			point = 20;
		} else if (mSetPos.getOpType().equals(OpAType.DanDiao)) {
			point = 15;
		} else if (mSetPos.getOpType().equals(OpAType.HHDDHu)) {
			point = 15;
		} else if (mSetPos.getOpType().equals(OpAType.QingYiSe)) {
			point = 10;
		} else if (mSetPos.getOpType().equals(OpAType.DDHu)) {
			point = 8;
		} else if (mSetPos.getOpType().equals(OpAType.DaDuiPeng)) {
			point = 6;
		} else if (mSetPos.getOpType().equals(OpAType.Hu)) {
			point = 2;
		} else if (mSetPos.getOpType().equals(OpAType.QiangGangHu)) {
			point = 6;
		}
		return point;
	}
		
	public static final int HuPoint = 1;

	private void calcHu(MJSetPos mSetPos, int hu) {
		HashMap<Integer, Integer> mCalcEndMap = new HashMap<Integer, Integer>();
		if(zhaMaPoint <= 0) {
			mCalcEndMap.put(HuPoint, hu);
			this.huPoint = hu;	
		} else {
			this.huPoint = hu*(1+zhaMaPoint);
			mCalcEndMap.put(HuPoint, this.huPoint);
			
		}

		if (MJHuOpType.PingHu.equals(mSetPos.getmHuOpType())) {	
			setDianPao(mSetPos);
			calcPoint(mSetPos, mCalcEndMap, false);
		} else if (MJHuOpType.QGHu.equals(mSetPos.getmHuOpType())) {
			calcPoint(mSetPos, mCalcEndMap, false);
		} else {
			calcPoint(mSetPos, mCalcEndMap, true);
		}

	}

	@Override
	public int calcPoint(boolean isZhuang, HashMap<Integer, Integer> mCalcEndMap) {
		int huPoint = mCalcEndMap.get(HuPoint);
		int calcPoint = 0;
		if (isZhuang) {
			calcPoint = huPoint;
		} else {
			calcPoint = huPoint;
		}
		return calcPoint;
	}

	public int getGangPoint() {
		return gangPoint;
	}

	public int getZhaMaPoint() {
		return zhaMaPoint;
	}

	public int getYaPoint() {
		return yaPoint;
	}

	public int getJieGangPoint() {
		return jieGangPoint;
	}

	public int getAnGangPoint() {
		return anGangPoint;
	}

	public int getZhongPos() {
		return zhongPos;
	}

	public String getZhongName() {
		return zhongName;
	}




	
	
}
