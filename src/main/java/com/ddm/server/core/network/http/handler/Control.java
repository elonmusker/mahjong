package com.ddm.server.core.network.http.handler;


public class Control {

//    @RequestMapping(uri = "/cmd")
//    public void script(HttpRequest request, HttpResponse response) throws Exception {
//        JsonObject json = HttpUtils.abstractGMParams(request.getRequestBody());// 确认参数合法
//        String scrpit = HttpUtils.getString(json, "cmd");
//        long pid = HttpUtils.getLong(json, "pid");
//        String mode = HttpUtils.getString(json, "mode");
//        boolean async = HttpUtils.getBool(json, "async", false);
//        if (async) {
//            new Thread(() -> runScript(mode, pid, scrpit, response)).start();
//        } else {
//            runScript(mode, pid, scrpit, response);
//        }
//    }
//
//    public void runScript(String mode, long pid, String script, HttpResponse response) {
//        Object rslt = null;
//        if (mode.equalsIgnoreCase("script")) {
//            rslt = new BshRunner().eval(script);
//        } else {// 命令行模式执行
//            try {
//                Player player = null;
//                PlayerMgr playerMgr = PlayerMgr.getInstance();
//                if(pid > 0){
//                	player = playerMgr.getPlayer(pid);
//                }
//                //没有传PID随机一个玩家ID
//                else{
//                	long randPid = playerMgr.randomLoadPlayerID();
//                	player = playerMgr.getPlayer(randPid);
//                	CommLogD.info("runScript({}) use randPid:{}", script, randPid);
//                }
//                
//                rslt = CommandMgr.getInstance().run(player, script);
//            } catch (Exception e) {
//                response.response(WebJava_Result.make(4, "执行命令[" + script + "]错误，异常：" + e.toString()));
//                return;
//            }
//        }
//        String msg = rslt == null ? "执行成功" : rslt.toString();
//
//        response.response(WebJava_Result.make(0, msg));
//    }
//
//    @RequestMapping(uri = "/game/control/set")
//    public void set(HttpRequest request, HttpResponse response) throws Exception {
//        JsonObject json = HttpUtils.abstractGMParams(request.getRequestBody());// 确认参数合法
//        String key = HttpUtils.getString(json, "key");
//        String value = HttpUtils.getString(json, "value");
//
//        DynamicConfig.set(key, value);
//
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.addProperty("msg", "set [" + key + "] to [" + value + "]");
//        response.response(rtn.toString());
//    }
//
//    @RequestMapping(uri = "/game/control/setlist")
//    public void setlist(HttpRequest request, HttpResponse response) throws Exception {
//        HttpUtils.abstractGMParams(request.getRequestBody());// 确认参数合法
//        Map<String, ServerConfigBO> settings = DynamicConfig.getAllConfig();
//
//        JsonObject jSettings = new JsonObject();
//        for (ServerConfigBO config : settings.values()) {
//            jSettings.addProperty(config.getKey(), config.getValue());
//        }
//
//        String msg = "";
//        JsonObject rtn = new JsonObject();
//        rtn.addProperty("state", 1000);
//        rtn.addProperty("msg", msg);
//        rtn.add("settings", jSettings);
//        response.response(rtn.toString());
//    }
}
