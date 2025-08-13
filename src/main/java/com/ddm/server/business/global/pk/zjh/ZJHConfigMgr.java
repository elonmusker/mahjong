package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.server.common.utils.Txt2Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/*
 * 配置文件
 * @author zaf
 * */
public class ZJHConfigMgr {
	public static final String fileName = "ZJHConfig.txt";
	public static final String filePath = "conf/";
	private Map<String, String> configMap = new HashMap<String, String>();
	private ArrayList<Integer> difenList; //底分
	private ArrayList<Integer> bottomPointList; //底注、
	private ArrayList<Integer> topPointList; //顶注
	private ArrayList<Integer> comporeCountList;  		//可比轮数
	private ArrayList<Integer> xiQianBeiShuList;  		//喜钱轮数
	private ArrayList<Integer> lunshushangxian;  				//轮数
	private int  robotOpenCard  = 50;
	private int  robotQiPai  = 50;
	private int  robotJiaZhu  = 50;	//机器人加注
	private int  addScoreAll  = 5; //默认
	private ArrayList<Integer> robotJiaZhuList;  		//#加注等级
	public ZJHConfigMgr(){
		this.configMap = Txt2Utils.txt2Map(filePath, fileName, "GBK");
		this.difenList = Txt2Utils.String2ListInteger(this.configMap.get("difenList"));
		this.bottomPointList = Txt2Utils.String2ListInteger(this.configMap.get("bottomPoint"));
		this.topPointList = Txt2Utils.String2ListInteger(this.configMap.get("topPoint"));
		this.comporeCountList = Txt2Utils.String2ListInteger(this.configMap.get("comporeCount"));
		this.xiQianBeiShuList = Txt2Utils.String2ListInteger(this.configMap.get("xiQianBeiShu"));
		this.lunshushangxian = Txt2Utils.String2ListInteger(this.configMap.get("lunshushangxian"));
		this.robotOpenCard = Integer.valueOf(this.configMap.get("robotOpenCard"));
		this.robotQiPai = Integer.valueOf(this.configMap.get("robotQiPai"));
		this.robotJiaZhu = Integer.valueOf(this.configMap.get("robotJiaZhu"));
		this.addScoreAll = Integer.valueOf(this.configMap.get("addScoreAll"));
		this.robotJiaZhuList = Txt2Utils.String2ListInteger(this.configMap.get("robotJiaZhuList"));
	}


	/**
	 * @return endPointList
	 */
	public ArrayList<Integer> getEndPointList() {
		return this.difenList;
	}


	/**
	 * @return bottomPointList
	 */
	public ArrayList<Integer> getBottomPointList() {
		return bottomPointList;
	}


	/**
	 * @return comporeCountList
	 */
	public ArrayList<Integer> getComporeCountList() {
		return comporeCountList;
	}


	/**
	 * @return robotOpenCard
	 */
	public int getRobotOpenCard() {
		return robotOpenCard;
	}


	/**
	 * @return robotJiaZhu
	 */
	public int getRobotJiaZhu() {
		return robotJiaZhu;
	}


	/**
	 * @return robotJiaZhuList
	 */
	public ArrayList<Integer> getRobotJiaZhuList() {
		return robotJiaZhuList;
	}


	/**
	 * @return xiQianBeiShuList
	 */
	public ArrayList<Integer> getXiQianBeiShuList() {
		return xiQianBeiShuList;
	}


	/**
	 * @return addScoreAll
	 */
	public int getAddScoreAll() {
		return addScoreAll;
	}


	/**
	 * @return robotQiPai
	 */
	public int getRobotQiPai() {
		return robotQiPai;
	}


	/**
	 * @return topPointList
	 */
	public ArrayList<Integer> getTopPointList() {
		return topPointList;
	}


	/**
	 * @return turnsList
	 */
	public ArrayList<Integer> getLunShuShangXian() {
		return lunshushangxian;
	}
}
