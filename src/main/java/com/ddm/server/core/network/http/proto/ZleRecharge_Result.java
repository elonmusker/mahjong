package com.ddm.server.core.network.http.proto;

import com.google.gson.JsonObject;

public class ZleRecharge_Result {
	boolean state;
	String msg;

	
  public static String make(boolean state, String msg) {
      JsonObject rtn = new JsonObject();
      rtn.addProperty("state", state);
      rtn.addProperty("msg", msg);
      return rtn.toString();
  }
}
