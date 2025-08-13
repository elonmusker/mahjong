package com.ddm.server.core.network.http.proto;

import com.ddm.common.proto.c2s.cclass.RedBagInfo;
import com.google.gson.Gson;

import java.io.Serializable;
import java.util.ArrayList;

public class RedBag_Result implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public int code;
	public ArrayList<RedBagInfo> data;
	public String msg;
	
	
	public RedBag_Result() {
		super();
	}
	public RedBag_Result(int code,String msg) {
		super();
		this.code = code;
		this.msg = msg;
	}
	public RedBag_Result(int code, ArrayList<RedBagInfo> data, String msg) {
		super();
		this.code = code;
		this.data = data;
		this.msg = msg;
	}
	
	
	  public static String make(int code, ArrayList<RedBagInfo> data) {
		  RedBag_Result rtn = new RedBag_Result();
		  rtn.setCode(code);
		  rtn.setData(data);
	      return rtn.toJson(RedBag_Result.class);
	  }
	
	  public static String make(int code,String msg) {
		  RedBag_Result rtn = new RedBag_Result();
		  rtn.setCode(code);
		  rtn.setMsg(msg);
	      return rtn.toJson(RedBag_Result.class);
	  }

	  
	public int getCode() {
		return code;
	}
	public void setCode(int code) {
		this.code = code;
	}
	public ArrayList<RedBagInfo> getData() {
		return data;
	}
	public void setData(ArrayList<RedBagInfo> data) {
		this.data = data;
	}
	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}

	public <T> String toJson(Class<T> clazz) {
		Gson gson = new Gson();
		return gson.toJson(this,RedBag_Result.class);
	}
	
	public static RedBag_Result fromJson(String json) {
		Gson gson = new Gson();
		return gson.fromJson(json, RedBag_Result.class);
	}
}
