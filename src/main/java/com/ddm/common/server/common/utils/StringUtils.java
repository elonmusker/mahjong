/*
 * Distributed as part of mchange-commons-java 0.2.6.5
 *
 * Copyright (C) 2014 Machinery For Change, Inc.
 *
 * Author: Steve Waldman <swaldman@mchange.com>
 *
 * This library is free software; you can redistribute it and/or modify
 * it under the terms of EITHER:
 *
 *     1) The GNU Lesser General Public License (LGPL), version 2.1, as
 *        published by the Free Software Foundation
 *
 * OR
 *
 *     2) The Eclipse Public License (EPL), version 1.0
 *
 * You may choose which license to accept if you wish to redistribute
 * or modify this work. You may offer derivatives of this work
 * under the license you have chosen, or you may provide the same
 * choice of license which you have been offered here.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 *
 * You should have received copies of both LGPL v2.1 and EPL v1.0
 * along with this software; see the files LICENSE-EPL and LICENSE-LGPL.
 * If not, the text of these licenses are currently available at
 *
 * LGPL v2.1: http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 *  EPL v1.0: http://www.eclipse.org/org/documents/epl-v10.php
 *
 */
package com.ddm.common.server.common.utils;

import com.ddm.common.server.common.CommLogD;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class StringUtils {

	final static Pattern COMMA_SEP_TRIM_REGEX;
	final static Pattern COMMA_SEP_NO_TRIM_REGEX;

	static {
		try {
			COMMA_SEP_TRIM_REGEX = Pattern.compile("\\s*\\,\\s*");
			COMMA_SEP_NO_TRIM_REGEX = Pattern.compile("\\,");
		} catch (PatternSyntaxException e) {
			CommLogD.error(null, e);
			throw new InternalError(e.toString());
		}
	}

	public final static String[] EMPTY_STRING_ARRAY = new String[0];

	public static List<Integer> string2Integer(String str) {
		try {
			List<Integer> intList = new ArrayList<>();
			String[] strList = str.split(";");

			for (String item : strList) {
				intList.add(Integer.valueOf(item));
			}
			return intList;
		} catch (Exception e) {
			return new ArrayList<>();
		}
	}

	public static String replaceArgs(String src, String... args) {
		if (args == null || src == null) {
			return src;
		}
		for (int i = 0; i < args.length; i++) {
			src = src.replaceAll("\\{" + i + "\\}", args[i]);
		}
		return src;
	}

	public static String joinList(String[] list, String sep) {
		StringBuffer sb = new StringBuffer();
		if (list == null || list.length == 0) {
			return "";
		}
		for (int i = 0; i < list.length; i++) {
			sb.append(list[i]);
			if (i != list.length - 1) {
				sb.append(sep);
			}
		}

		return sb.toString();
	}

	public static <T> String list2String(List<T> intList) {
		try {
			StringBuilder sBuilder = new StringBuilder();
			for (T num : intList) {
				sBuilder.append(num + ";");
			}
			return sBuilder.toString();
		} catch (Exception e) {
			return "";
		}
	}

	public static List<String> mailArgs(String str) {
		return stringToList(str, "\t");
	}

	public static List<String> stringToList(String str, String splitor) {
		List<String> ret = new ArrayList<>();
		if (str == null || splitor == null) {
			return ret;
		}
		return Arrays.asList(str.split(splitor));
	}

	public static int compareToBytes(String str, byte[] rawString) {
		byte[] raw1 = str.getBytes(Charset.forName("US-ASCII"));

		int min = Math.min(raw1.length, rawString.length);
		int diff = 0;
		int i;
		for (i = 0; i < min; i++) {
			diff = (raw1[i]) - (rawString[i]);
			if (diff != 0) {
				return diff > 0 ? 1 : -1;
			}
		}
		if (rawString.length == raw1.length) {
			return 0;
		}

		return i == rawString.length ? 1 : -1;
	}

	public static int httpLikeHeader(byte[] input, int size) throws IOException {
		int cur = 0;
		int line_start = 0;
		int state = 0;
		int c = 0;

		int ContentLength = 0;
		boolean firstLine = true;

		while (cur < size) {
			c = input[cur];

			if (state == 0) {
				if (c == '\r') {
					state = 1;
				}
			} else if (state == 1) {
				if (c == '\n') {
					state = 2;
					// process line
					if (!firstLine) {
						int lineLen = cur - line_start - 1;
						if (lineLen > 0) {
							String line = new String(input, line_start, lineLen);
							String[] split = line.split(":");
							if (split.length == 2) {
								String key = split[0].trim();
								if (key.equals("Content-Length")) {
									ContentLength = Integer.parseInt(split[1].trim());
								}
							}
						} else {
							if (ContentLength > 0) {
								if (cur + ContentLength + 1 <= size) {
									return cur + ContentLength + 1;
								} else {
									return -3;
								}
							}

							return cur + 1;
						}

					} else {
						firstLine = false;
					}
					state = 0;
					line_start = cur + 1;
				} else {
					return -2;
				}
			}
			cur++;
		}
		return -1;
	}

	/**
	 * 判断字符串是否为空
	 * 
	 * @param str
	 * @return
	 */
	public static boolean isNotStrNull(String str) {
		if (str == null || str.length() <= 0) {
			return false;
		}
		return true;
	}

	/**
	 * 将短Pid补充成长Pid
	 * 
	 * @param pid
	 * @return
	 */
	public static long getPid(String pid) {
		try {
			StringBuffer buffer = new StringBuffer(pid);
			int len = pid.length();
			int num = 15 - len;
			if (num == 0) {
				return Long.parseLong(pid);
			}
			StringBuffer strBuff = new StringBuffer();
			for (int i = 0; i < num; i++) {
				strBuff.append("0");
			}
			buffer.insert(4, strBuff);
			return Long.parseLong(buffer.toString());
		} catch (Exception e) {
			CommLogD.error("errors getPid ", pid);
		}
		return 0;
	}

	/**
	 * Longid2Sortid 长的玩家ID变成短ID
	 * 
	 * @param $id
	 * @return string
	 */
	public static String Longid2Sortid(long pid) {
		String longStr = String.valueOf(pid);
		String pidStr = longStr.substring(0, 4);
		String pidLeng = longStr.substring(4, longStr.length());
		String newStr = pidLeng.replaceFirst("^0*", "");
		return pidStr + newStr;
	}

	public static String getString(String body) throws UnsupportedEncodingException {
		HashMap<String, String> hashMap = new HashMap<String, String>();
		String[] keyV = body.split("&");
		for (int i = 0; i < keyV.length; i++) {
			String[] v = keyV[i].split("=");
			for (int j = 0; j < v.length; j++) {
				String key = v[0];
				String value = v[1];
				hashMap.put(key, URLDecoder.decode(value, "UTF-8"));
			}
		}

		Gson gson = new Gson();
		String jsonStr = gson.toJson(hashMap);
		return jsonStr;
	}

	public static String getMatcher(String regex, String source) {
		String result = "";
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(source);
		while (matcher.find()) {
			result = matcher.group(1);
		}
		return result;
	}

	/**
	 * 是否数字
	 * 
	 * @param str
	 * @return
	 */
	public static boolean isNumeric(String str) {
		if (str == null || str.length() <= 0) {
			return false;
		}
		Pattern pattern = Pattern.compile("[0-9]*");
		Matcher isNum = pattern.matcher(str);
		if (!isNum.matches()) {
			return false;
		}
		return true;
	}

	/**
	 * 转义正则特殊字符 （$()*+.[]?\^{},|）
	 * 
	 * @param keyword
	 * @return
	 */
	public static String escapeExprSpecialWord(String keyword) {
		if (StringUtils.isNotStrNull(keyword)) {
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < keyword.length(); i++) {
				char src = keyword.charAt(i);
				switch (src) {
				case '\'':
					sb.append("''");// hibernate转义多个单引号必须用两个单引号
					break;
				case '\"':
				case '\\':
					sb.append('\\');
				default:
					sb.append(src);
					break;
				}
			}
			return sb.toString();
		}
		return keyword;
	}

}
