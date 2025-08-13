package com.ddm.common.server.common.redBag.user;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ddm.common.server.common.redBag.user.UserConfig.LangType;
import com.jfinal.kit.JsonKit;
import com.jfinal.weixin.sdk.api.ApiConfig;
import com.jfinal.weixin.sdk.api.ApiConfigKit;
import com.jfinal.weixin.sdk.api.ApiResult;
import com.jfinal.weixin.sdk.api.UserApi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



/**
 * 
 * @author Javen
 * 2016年5月22日
 */
public class UserController {
	/**
	 * 如果要支持多公众账号，只需要在此返回各个公众号对应的 ApiConfig 对象即可 可以通过在请求 url 中挂参数来动态从数据库中获取
	 * ApiConfig 属性值
	 */
	public  UserController(String appid, String appSecret) {
		ApiConfig ac = new ApiConfig();
		ac.setAppId(appid);
		ac.setAppSecret(appSecret);
		ApiConfigKit.putApiConfig( ac);
		ApiConfigKit.setThreadLocalAppId(appid);
	}
	
//	public void index(){
//		Map<String, UserInfo> allUserInfo = getAllUserInfo(getAllOpenId());
//		
//		if (!allUserInfo.isEmpty()) {
//			System.out.println(allUserInfo.toString());
//		}else {
//			System.out.println("目前暂无用户...");
//		}
//	}
	
	/**
	 * 根据openId列表获取用户信息
	 * @param allOpenId  
	 * @return
	 */
	public Map<String, UserInfo> getAllUserInfo(List<String> allOpenId){
		Map<String, UserInfo> userInfos = new HashMap<>();
		int total=allOpenId.size();
		UserConfig[] user_list=null;
		//开发者可通过该接口来批量获取用户基本信息。最多支持一次拉取100条。
		int temp=100;//一次获取100
		if (total>temp) {
			int page=0;//当前页面
			int count=total/100+(total%100>0?1:0);//总共获取多少次
			int index=0;
			while (page<count) {
				index=(temp*(page+1))>total?total:(temp*(page+1));
				System.out.println("/////////"+page*temp+" "+index);
				user_list=new UserConfig[index-(page*temp)];
				for (int i = page*temp; i <index; i++) {
					UserConfig config=new UserConfig();
					config.setLang(LangType.zh_CN);
					config.setOpenid(allOpenId.get(i));
					user_list[i-(page*temp)]=config;
				}
				GetUserInfo getUserInfo = new GetUserInfo();
				getUserInfo.setUser_list(user_list);
				String jsonGetUserInfo = JsonKit.toJson(getUserInfo);
				System.out.println("jsonGetUserInfo："+jsonGetUserInfo);
				
				ApiResult apiResult = UserApi.batchGetUserInfo(jsonGetUserInfo);
				
				String jsonResult = apiResult.getJson();
				//将json转化为对象
				List<UserInfo> userInfo = parseJsonToUserInfo(jsonResult);
				for (UserInfo userInfo2 : userInfo) {
					userInfos.put(userInfo2.getUnionid(), userInfo2);
				}
				page++;
			}
		}else {
			user_list=new UserConfig[total];
			for (int i = 0; i < user_list.length; i++) {
				System.out.println(allOpenId.get(i));
				UserConfig config=new UserConfig();
				config.setLang(LangType.zh_CN);
				config.setOpenid(allOpenId.get(i));
				user_list[i]=config;
			}
			GetUserInfo getUserInfo = new GetUserInfo();
			getUserInfo.setUser_list(user_list);
			String jsonGetUserInfo = JsonKit.toJson(getUserInfo);
			
			
			ApiResult batchGetUserInfo = UserApi.batchGetUserInfo(jsonGetUserInfo);
			List<UserInfo> userInfo = parseJsonToUserInfo(batchGetUserInfo.getJson());
			for (UserInfo userInfo2 : userInfo) {
				userInfos.put(userInfo2.getUnionid(), userInfo2);
			}
		}
		return userInfos;
	}
	
	/**
	 * 获取所有的openid
	 * @return
	 */
	public List<String> getAllOpenId(){
		List<String> openIds = getOpenIds(null);
		return openIds;
	}
	
	private List<String> getOpenIds(String next_openid){
		List<String> openIdList=new ArrayList<String>();
		ApiResult apiResult=UserApi.getFollowers(next_openid);
		String json=apiResult.getJson();
		if (apiResult.isSucceed()) {
			JSONObject result = JSON.parseObject(json);
			next_openid = apiResult.getStr("next_openid");
			int count = apiResult.getInt("count");
			JSONObject openIdObject = result.getJSONObject("data");
			if (count>0) {
				JSONArray openids=openIdObject.getJSONArray("openid");
				for (int i = 0; i < openids.size(); i++) {
					openIdList.add(openids.getString(i));
				}
			}
			//下一页
			if (next_openid!=null&& !next_openid.equals("")) {
				List<String> list = getOpenIds(next_openid);
				openIdList.addAll(list);
			}
		}
		return openIdList;
	}
	
	private List<UserInfo> parseJsonToUserInfo(String jsonResult){
		JSONObject jo=JSONObject.parseObject(jsonResult);
		JSONArray user_list=jo.getJSONArray("user_info_list");
		List<UserInfo> list = JSON.parseArray(user_list.toString(),UserInfo.class);
		return  list;

	}

	
	
	
//	public static void main(String[] args) {
//		
//		UserController userController = new UserController();
//		ApiConfigKit.putApiConfig( userController.getApiConfig());
//		ApiConfigKit.setThreadLocalAppId("wxf9e9dd35a373f234");
//		userController.index();
//
//	}
}
