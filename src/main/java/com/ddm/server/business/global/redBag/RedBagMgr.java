package com.ddm.server.business.global.redBag;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.redBag.ReadPackUtils;
import com.ddm.common.server.common.redBag.user.UserController;
import com.ddm.common.server.common.redBag.user.UserInfo;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;


public class RedBagMgr {
	private static RedBagMgr redBagMgr ;
	private RedBagConfig redBagConfig ;
	private UserController userController;
	private Map<String, UserInfo> allUserInfo = new HashMap<>();
	private long lastRefreshTime = 0;
	

    public static RedBagMgr getInstance() {
        if (redBagMgr == null) {
            synchronized (RedBagMgr.class) {
                if (redBagMgr == null) {
                	redBagMgr = new RedBagMgr();
                }
            }
        }
        return redBagMgr;
    }
	
    private RedBagMgr(){
		redBagConfig = new RedBagConfig();
		userController = new UserController(redBagConfig.getWxappid(), redBagConfig.getAppSecret());
	}
	
	/**
	 * 发送普通红包
	 * @param total_amount  付款现金(单位分)
	 * @param total_num 红包发放总人数
	 * @param wishing 红包祝福语
	 * @param act_name 活动名称
	 * @param remark 备注
	 * @param wx_unionid 用户unionid
	 * @param sendName 商户名称
	 * @return
	 */
	public boolean sendredpack(String total_amount,String total_num,String wishing,String act_name,String remark,String wx_unionid,String sendName) {
		String openid = getOpenidByUnionid(wx_unionid);
		if (!StringUtils.isNotStrNull(openid)) {
			CommLogD.error("sendredpack error not find wx_unionid ="+ wx_unionid+" plaer");
			return false;
		}
		boolean isSend = ReadPackUtils.sendredpack(redBagConfig.getIp(), total_amount, total_num, wishing,
				act_name, remark, openid,
				redBagConfig.getPartner(), redBagConfig.getWxappid(), sendName, redBagConfig.getPaternerKey(), redBagConfig.getCertPath());
		return isSend;
	}
	
	/**
	 * 发送裂变红包
	 * @param sendName
	 * @param total_amount
	 * @param total_num
	 * @param wishing
	 * @param act_name
	 * @param remark
	 * @return
	 */
	public  boolean sendGroupRedPack(String sendName, String wx_unionid, String total_amount, String total_num, String wishing, String act_name, String remark){
		String openid = getOpenidByUnionid(wx_unionid);
		if (!StringUtils.isNotStrNull(openid)) {
			CommLogD.error("sendredpack error not find wx_unionid ="+ wx_unionid+" plaer");
			return false;
		}
		boolean isSend = ReadPackUtils.sendGroupRedPack(redBagConfig.getPartner(), redBagConfig.getWxappid(), sendName, openid, 
				total_amount, total_num, wishing, act_name,
				remark, redBagConfig.getPaternerKey(), redBagConfig.getCertPath());
		return isSend;
	}
	
	/**
	 * 根据商户订单号查询红包
	 * @param mch_billno 商户订单号
	 * @return
	 */
	public String query(String mch_billno) {
		String query = ReadPackUtils.query(mch_billno, redBagConfig.getPartner(), redBagConfig.getWxappid(), redBagConfig.getPaternerKey(), redBagConfig.getCertPath());
		return query;
	}
	
	/**
	 * 通过微信unionid获得玩家在公众号里面的openid
	 * */
	protected String getOpenidByUnionid(String unionid){
		String openid = "";
		Map<String, UserInfo> allUserInfo = getAllUserInfo();
		if (!allUserInfo.isEmpty()) {
			UserInfo userInfo = allUserInfo.get(unionid);
			if (null != userInfo) {
				openid = userInfo.getOpenid();
			}
		} else {
			CommLogD.error("not find user unionid="+unionid);
		}
		return openid;
	}
	
	/**
	 * 根据openId列表获取用户信息
	 * @param allOpenId  
	 * @return
	 */
	public Map<String, UserInfo> getAllUserInfo(){
		if (CommTime.nowSecond() - lastRefreshTime  > redBagConfig.getRefreshTime()) {
			allUserInfo.clear();
			allUserInfo = userController.getAllUserInfo(userController.getAllOpenId());
			return allUserInfo;
		} else {
			return allUserInfo;
		}
	}
	
	public static void main(String [] arg){
//		boolean isSend = RedBagMgr.getInstance().sendredpack( "100", "1", "感谢您参加猜灯谜活动，祝您元宵节快乐！",
//				"猜灯谜抢红包活动", "猜越多得越多，快来抢！", openid,
//				partner, wxappid, sendName, paternerKey, certPath);
	}
}
