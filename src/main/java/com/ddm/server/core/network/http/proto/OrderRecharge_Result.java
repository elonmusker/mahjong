package com.ddm.server.core.network.http.proto;

import com.google.gson.JsonObject;

public class OrderRecharge_Result {
	long HeroID;
	int ProductID;
	int ProductCount;
	int OrderType;
	String OrderID;
	String ItemType;
	String Result;
	int AppPrice;
	int DiamondNum;
	
  public static String make(long HeroID, int ProductID, int ProductCount, int OrderType, String OrderID, String ItemType, String Result, int AppPrice, int DiamondNum) {
      JsonObject rtn = new JsonObject();
      rtn.addProperty("HeroID", HeroID);
      rtn.addProperty("ProductID", ProductID);
      rtn.addProperty("ProductCount", ProductCount);
      rtn.addProperty("OrderType", OrderType);
      rtn.addProperty("OrderID", OrderID);
      rtn.addProperty("ItemType", ItemType);
      rtn.addProperty("Result", Result);
      rtn.addProperty("AppPrice", AppPrice);
      rtn.addProperty("DiamondNum", DiamondNum);
      return rtn.toString();
  }
}
