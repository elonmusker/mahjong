package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.server.common.utils.Txt2Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * 余干六副里 配置文件
 * @author zaf
 * */
public class YGLFLConfigMgr {
	public static final String fileName = "YGLFLConfig.txt";
	public static final String filePath = "conf/";
	private Map<String, String> configMap = new HashMap<String, String>();
	private int handleCard; //底分
	private ArrayList<Integer> deleteCard; //底注
	private int God_Card ;
	private ArrayList<Integer> Private_Card1; 
	private ArrayList<Integer> Private_Card2; 
	private ArrayList<Integer> Private_Card3; 
	private ArrayList<Integer> Private_Card4; 
	private ArrayList<Integer> scoreCardList;
	public YGLFLConfigMgr(){
		this.configMap = Txt2Utils.txt2Map(filePath, fileName, "GBK");
		this.handleCard = Integer.valueOf(this.configMap.get("handleCard"));
		this.deleteCard = Txt2Utils.String2ListInteger(this.configMap.get("deleteCard"));
		this.God_Card = Integer.valueOf(this.configMap.get("God_Card"));
		this.Private_Card1 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card1"));
		this.Private_Card2 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card2"));
		this.Private_Card3 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card3"));
		this.Private_Card4 = Txt2Utils.String2ListInteger(this.configMap.get("Private_Card4"));
		this.scoreCardList = Txt2Utils.String2ListInteger(this.configMap.get("scoreCardList"));
	}
	/**
	 * @return handleCard
	 */
	public int getHandleCard() {
		return handleCard;
	}
	/**
	 * @return deleteCard
	 */
	public ArrayList<Integer> getDeleteCard() {
		return deleteCard;
	}
	/**
	 * @return god_Card
	 */
	public boolean isGodCard() {
		return God_Card == 1;
	}
	/**
	 * @return private_Card1
	 */
	public ArrayList<Integer> getPrivate_Card1() {
		return Private_Card1;
	}
	/**
	 * @return private_Card2
	 */
	public ArrayList<Integer> getPrivate_Card2() {
		return Private_Card2;
	}
	/**
	 * @return private_Card3
	 */
	public ArrayList<Integer> getPrivate_Card3() {
		return Private_Card3;
	}
	/**
	 * @return private_Card4
	 */
	public ArrayList<Integer> getPrivate_Card4() {
		return Private_Card4;
	}
	/**
	 * @return scoreCardList
	 */
	public ArrayList<Integer> getScoreCardList() {
		return scoreCardList;
	}
}
