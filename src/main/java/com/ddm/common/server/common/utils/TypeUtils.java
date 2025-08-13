package com.ddm.common.server.common.utils;

public class TypeUtils {
	
	public static int longTypeInt (long typeLong) {
		int typeInt = 0;
		try {
			typeInt = new Long(typeLong).intValue() ;
		} catch (Exception e) {
		}
		return typeInt;
	}
	
	public static long StringTypeLong (String typeStr) {
		long typelong = 0L;
		try {
			typelong = Long.parseLong(typeStr);
		} catch (Exception e) {
		}
		return typelong;
	}
	
	public static int StringTypeInt (String typeStr) {
		int typelong = 0;
		try {
			typelong = Integer.parseInt(typeStr);
		} catch (Exception e) {
		}
		return typelong;
	}
}
