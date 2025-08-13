package com.ddm.server.business.global.redBag;

import com.ddm.common.server.common.utils.Txt2Utils;

import java.util.HashMap;
import java.util.Map;

/**
 * 跑得快 配置文件
 * @author zaf
 * */
public class RedBagConfig {
	public static final String fileName = "EMailConfig.txt";
	public static final String filePath = "conf/";
	private Map<String, String> configMap = new HashMap<String, String>();

	//微信证书路径
	private String certPath = "F:/Workship/Cocos/Game258/Sale/YuGan/Server_yg/cert/apiclient_cert.p12";
	//商户相关资料
	private	String wxappid = "wxf9e9dd35a373f234";
	private	String appSecret = "1596dfab19cffa6d98002b39fdb7f412";
	// 微信支付分配的商户号
	private	String partner = "1502126611";
	//API密钥
	private	String paternerKey = "Qfsyfmk789KUhbfxjkmhyx4562148632";
	//ip
	private	String ip ;
	//多少时间刷新一下玩家列表  单位秒
	private	long refreshTime;
	
	public RedBagConfig(){
		this.configMap = Txt2Utils.txt2Map(filePath, fileName, "UTF-8");
		this.certPath = this.configMap.get("certPath");
		this.wxappid = this.configMap.get("wxappid");
		this.appSecret = this.configMap.get("appSecret");
		this.partner = this.configMap.get("partner");
		this.ip = this.configMap.get("ip");
		this.paternerKey = this.configMap.get("paternerKey");
		this.refreshTime = Integer.valueOf(this.configMap.get("refreshTime"));
	}


	public  String getCertPath() {
		return certPath;
	}


	public String getWxappid() {
		return wxappid;
	}


	public String getPartner() {
		return partner;
	}


	public String getPaternerKey() {
		return paternerKey;
	}


	public long getRefreshTime() {
		return refreshTime;
	}


	public String getAppSecret() {
		return appSecret;
	}


	public String getIp() {
		return ip;
	}

	

	
}
