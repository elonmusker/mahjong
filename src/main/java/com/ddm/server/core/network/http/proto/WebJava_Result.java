package com.ddm.server.core.network.http.proto;
import com.google.gson.JsonObject;

//java后台请求回复
public class WebJava_Result {
	int code;
	String msg;
	
  public static String make(int code, String msg) {
      JsonObject rtn = new JsonObject();
      rtn.addProperty("Code", code);
      rtn.addProperty("Msg", msg);
      return rtn.toString();
  }
}