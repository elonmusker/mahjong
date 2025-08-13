package com.ddm.server.business.global.mjbase;

import com.ddm.common.server.common.utils.Txt2Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 麻将神牌——配置文件
 * @author Huaxing
 *
 */
public class MJConfigMgr {
	public static final String fileName = "MJConfig.txt";
	public static final String filePath = "conf/";
	private Map<String, String> configMap = new HashMap<String, String>();
	private List<Integer> privateCard1; //玩家一
	private List<Integer> privateCard2; //玩家二
	private List<Integer> privateCard3; //玩家三
	private List<Integer> privateCard4; //玩家四
	private int godCard = 0;

	public MJConfigMgr(){
		this.configMap = Txt2Utils.txt2Map(filePath, fileName, "GBK");
		this.godCard = Integer.valueOf(this.configMap.get("God_Card"));
		this.privateCard1 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card1"));
		this.privateCard2 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card2"));
		this.privateCard3 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card3"));
		this.privateCard4 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card4"));		
	}
	
	public List<List<Integer>> getAllPrivateCard () {
		List<List<Integer>> allPrivateCardList = new ArrayList<List<Integer>>();
		if (this.privateCard1 != null) {
			allPrivateCardList.add(this.privateCard1);
		} else {
			allPrivateCardList.add(new ArrayList<Integer>());
		}
		if (this.privateCard2 != null) {
			allPrivateCardList.add(this.privateCard2);
		} else {
			allPrivateCardList.add(new ArrayList<Integer>());
		}
		if (this.privateCard3 != null) {
			allPrivateCardList.add(this.privateCard3);
		} else {
			allPrivateCardList.add(new ArrayList<Integer>());
		}
		if (this.privateCard4 != null) {
			allPrivateCardList.add(this.privateCard4);
		} else {
			allPrivateCardList.add(new ArrayList<Integer>());
		}
		return allPrivateCardList;
	}

	public List<Integer> getPrivateCard1() {
		return privateCard1;
	}

	public List<Integer> getPrivateCard2() {
		return privateCard2;
	}

	public List<Integer> getPrivateCard3() {
		return privateCard3;
	}

	public List<Integer> getPrivateCard4() {
		return privateCard4;
	}

	public int getGodCard() {
		return godCard;
	}


}
