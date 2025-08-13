package com.ddm.common.server.common;

import BaseServer.BaseServerInit;
import bsh.EvalError;
import com.ddm.common.server.common.utils.CommProperties;
import com.ddm.common.server.common.utils.CommTime;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public abstract class IApp {

	public void init(String[] args)  {
		//String configfile = "../bin/conf";

		//configfile 默认位置resources里面的conf

		//String configfile = getClass().getClassLoader().getResource("configs/server").getPath();
//		if (args != null && args.length > 0) {
//			configfile = args[0];
//		}

		String configPath = "./configs/server";
		// 初始化最基础配置：服务器的配置文件路径，logback配置路径
		this.beforeInit(configPath);

		// 输出git记录
		this.outputVersion();

		// 初始化服务器及其相关任务线程等
		BaseServerInit.initBaseServer();
		if (!initBase()) {
			CommLogD.error("初始化基础服务失败, 退出服务器启动");
			System.exit(-1);
		}
		if (!initNetwork()) {
			CommLogD.error("初始化网络组建失败, 退出服务器启动");
			System.exit(-1);
		}
		if (!initLogic()) {
			CommLogD.error("初始化逻辑组建失败, 退出服务器启动");
			System.exit(-1);
		}

		afterInit();
		CommLogD.info("[服务器启动完毕]!");
	}

	/**
	 * 启动底层模块
	 * 
	 * @param configdir
	 */
	protected abstract void beforeInit(String configdir);

	/**
	 * 基础组建 - 除了基础模块外最先启动的模块
	 */
	protected abstract boolean initBase();

	/**
	 * 网络组建 - 基础管理器初始化后马上进行初始化
	 */
	protected abstract boolean initNetwork();

	/**
	 * 逻辑组建 - 在网络组建初始化后初始化
	 */
	protected abstract boolean initLogic();

	/**
	 * 初始化后的事件
	 */
	protected abstract void afterInit();

	/**
	 * 服务器启动
	 */
	protected abstract void start();

	/**
	 * 初始化基础配置
	 * 
	 * @param configDir
	 *            配置文件的路径
	 * @param logback
	 *            logback配置文件
	 */
	protected void loadBasicConfig(String configDir, String logback) {
		// 初始化first配置
		CommLogD.info("config dir:" + configDir);
		String firstPropFile = configDir + "/first.properties";
		if (!CommProperties.load(firstPropFile, false)) {
			System.err.printf("first配置文件[" + firstPropFile + "]读取失败，服务器退出!");
			//System.exit(-1);
		}

		String gamePropFile = configDir + "/game_conf.properties";
		if (!CommProperties.load(gamePropFile, false)) {
			System.err.printf("game_conf配置文件[" + firstPropFile + "]读取失败，服务器退出!");
			//System.exit(-1);
		}


		// 初始化日志配置
		String logbackDir = configDir + File.separator + logback;
		System.setProperty("logback.configurationFile", logbackDir);
		System.setProperty("logback.configurationFile_bak", logbackDir);
		CommLogD.initLog();
		Config.setStartTime(CommTime.nowSecond());
	}

	/**
	 * @param serverType
	 * @param serverId
	 * @param location
	 * @param configfile
	 */
	/**
	 * @param serverType
	 * @param serverId
	 * @param location
	 * @param configfile
	 */
	protected void loadRemoteConfig(String serverType, String serverId, String location, String configfile) {
		String url = System.getProperty("downConfUrl");
		if (url != null && !url.trim().isEmpty()) {
			/*
			 * url = "http://" + url + "/gm/gmNotice!loadConfig?" + serverType +
			 * "=" + serverId; CommLogD.info("从远端[{}]下载配置", url); try {
			 * JsonObject root = new JsonParser().parse(new
			 * String(HttpUtil.GetAll(url))).getAsJsonObject(); String template
			 * = CommFile.bufferedReader(location + "/template/" + configfile);
			 * for (Entry<String, String> properties :
			 * toMapValues(root).entrySet()) { template =
			 * template.replaceAll("\\{" + properties.getKey() + "\\}",
			 * properties.getValue()); } if(template.contains("\\{")){
			 * CommLogD.info("存在未替换的参数"); } CommFile.Write(location + "/" +
			 * configfile, template); CommLogD.info(
			 * "download and write config ok"); } catch (Exception e) {
			 * CommLogD.error("写入下载来的配置文件失败 ,退出程序,url：[{}],文件:[{}] ", url,
			 * configfile, e); System.exit(-1); }
			 */
		}
		// 加载下载下来的配置文件
		CommProperties.load(location + "/" + configfile);
	}

	public Map<String, String> toMapValues(JsonObject root) {
		Map<String, String> map = new HashMap<>();
		for (Entry<String, JsonElement> element : root.entrySet()) {
			String name = element.getKey();
			JsonObject jsonObject = element.getValue().getAsJsonObject();
			for (Entry<String, JsonElement> property : jsonObject.entrySet()) {
				JsonElement value = property.getValue();
				if (value != null && !value.isJsonNull()) {
					map.put(name + "\\." + property.getKey(), value.getAsString());
				}
			}
		}
		return map;
	}

	private void outputVersion() {
		String version = outputVersion("kernel", BaseServerInit.class);
		if (!version.equals(outputVersion("Common", IApp.class))) {
			CommLogD.error("BaseServer的包和Common的Jar包不一致! 运维注意拷贝Server的jar包的时候要拷贝Lib包的内容");
			System.exit(-1);
		}
		if (!version.equals(outputVersion("Server", this.getClass()))) {
			CommLogD.error("BaseServer的包和Server的Jar包不一致! 运维注意拷贝Server的jar包的时候要拷贝Lib包的内容");
			System.exit(-1);
		}
		CommLogD.info("----------------version.txt--------------------");
		for (String line : version.split("\n")) {
			CommLogD.info(line);
		}
		CommLogD.info("-----------------------------------------------");
	}

	private String outputVersion(String jarPackage, Class<?> rootclass) {
		StringBuilder stringBuilder = new StringBuilder();
		try (InputStream res = rootclass.getResourceAsStream("version.txt")) {
			if (res == null) {
				return "Release Only!";
			}
			BufferedReader br = new BufferedReader(new InputStreamReader(res));
			String line = null;
			while ((line = br.readLine()) != null) {
				stringBuilder.append(line).append("\n");
			}
		} catch (Exception e) {
			CommLogD.error("IApp.outputVersion", e);
		}
		return stringBuilder.toString();
	}
}
