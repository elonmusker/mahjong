package com.ddm.server.core.network.http.handler;


public class MailRequest {

//    @RequestMapping(uri = "/game/mail/send")
//    public void send(HttpRequest request, HttpResponse response) throws Exception {
//        JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//        int globalmail = HttpUtils.getInt(postParam, "globalmail");
//        if (globalmail != 0 && globalmail != 1) {
//            response.error(30103, "非法的操作类型:%s", globalmail);
//            return;
//        }
//        if (globalmail == 0) {
//            sendToPointPlayer(postParam);
//        } else if (globalmail == 1) {
//            sendToAllPlayer(postParam);
//        }
//        // 返回Php
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.addProperty("msg", "success");
//        response.response(rtn.toString());
//    }
//
//    /**
//     * 发送给指定玩家
//     * 
//     * @param postParam
//     * @throws Exception
//     */
//    private void sendToPointPlayer(JsonObject postParam) throws Exception {
//        // 发送列表
//        List<Long> cids = HttpUtils.getLongList(postParam, "pid");
//        // 发送者名字
//        String sendName = HttpUtils.getString(postParam, "name");
//        // 邮件标题
//        String title = HttpUtils.getString(postParam, "title");
//        // 邮件内容
//        String content = HttpUtils.getString(postParam, "content");
//        // 奖励物品
//        Reward reward = new Reward(HttpUtils.getJsonArray(postParam, "itemlist"));
//        // 发送邮件
//        for (long cid : cids) {
//            Player player = PlayerMgr.getInstance().getPlayer(cid);
//            if (player != null) {
//                MailCenter.getInstance().sendMail(cid, sendName, title, content, reward.uniformItemIds(), reward.uniformItemCounts());
//            }
//        }
//    }
//
//    /**
//     * 发送全局邮件
//     * 
//     * @param postParam
//     * @throws Exception
//     */
//    private void sendToAllPlayer(JsonObject postParam) throws Exception {
//        // 发送者名字
//        String sendName = HttpUtils.getString(postParam, "name");
//        // 邮件标题
//        String title = HttpUtils.getString(postParam, "title");
//        // 邮件内容
//        String content = HttpUtils.getString(postParam, "content");
//        // 奖励物品
//        Reward reward = new Reward(HttpUtils.getJsonArray(postParam, "itemlist"));
//        // 发送邮件
//        MailCenter.getInstance().sendGlobalMail(sendName, title, content, 0, 0, reward.uniformItemIds(), reward.uniformItemCounts());
//    }
//
//    @RequestMapping(uri = "/game/mail/timerMailList")
//    public void timerMailList(HttpRequest request, HttpResponse response) throws Exception {
//        // 验证签名
//        HttpUtils.abstractGMParams(request.getRequestBody());
//        // 返回PHP
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.add("mails", TimerMailMgr.getInstance().timerMailList());
//        response.response(rtn.toString());
//    }
//
//    @RequestMapping(uri = "/game/mail/timersend")
//    public void timerSend(HttpRequest request, HttpResponse response) throws Exception {
//        JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//        int beginTime = HttpUtils.getTime(postParam, "begintime");
//        if (beginTime == 0) {
//            response.error(30103, "非法的开始时间:%s", beginTime);
//            return;
//        }
//        int cycles = HttpUtils.getInt(postParam, "cycles");
//        if (cycles < 1) {
//            response.error(30103, "非法的循环次数:%s", cycles);
//            return;
//        }
//        TimerMailMgr.getInstance().addTimerMail(postParam);
//
//        // 返回PHP
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.addProperty("msg", "success");
//        response.response(rtn.toString());
//    }
//
//    @RequestMapping(uri = "/game/mail/timerdel")
//    public void timerDel(HttpRequest request, HttpResponse response) throws Exception {
//        JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//        long mailId = HttpUtils.getLong(postParam, "mailid");
//        if (mailId < 0) {
//            response.error(30103, "非法的邮件Id:%s", mailId);
//            return;
//        }
//        TimerMailMgr.getInstance().delTimerMail(mailId);
//        // 返回PHP
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.addProperty("msg", "success");
//        response.response(rtn.toString());
//    }
}
