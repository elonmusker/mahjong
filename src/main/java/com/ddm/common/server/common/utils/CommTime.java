package com.ddm.common.server.common.utils;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class CommTime {

	private static final TimeZone _timeZone = TimeZone.getDefault();
	private static Locale _loc = Locale.getDefault(Locale.Category.FORMAT);

	public static int RecentSec = 0;
	public static final int MinSec = 60; // 一分钟
	public static final int HourSec = 60 * 60; // 一个小时
	public static final int DaySec = 24 * 60 * 60; // 一天
	public static final int WeekSec = 7 * 24 * 60 * 60; // 一周
	public static final int MonthSec = 30 * 24 * 60 * 60; // 一个月
	public static final int DayMs = 1000 * 3600 * 24; // 一千天

	/**
	 * 返回当前时区相对于UTC的原始偏移毫秒数
	 *
	 * @return
	 */
	public static long getTimezoneRawOffset() {
		return _timeZone.getRawOffset();
	}

	/**
	 * 返回夏令时偏移毫秒数
	 *
	 * @return
	 */
	public static long getTimezoneDSTSavings() {
		return _timeZone.getDSTSavings();
	}

	/**
	 * 返回指定时间相对于UTC的偏移时区
	 *
	 * @return
	 */
	public static int getDateOffsetTiemZone(long timeMS) {
		return _timeZone.getOffset(timeMS) / (HourSec * 1000);
	}

	/**
	 * 返回当前时区
	 *
	 * @return
	 */
	public static TimeZone timezone() {
		return _timeZone;
	}

	/**
	 * 设置某个时区
	 *
	 * @param tz
	 */
	public static void setTimezone(TimeZone tz) {
		_timeZone.setID(tz.getID());
		_timeZone.setRawOffset(tz.getRawOffset());
	}

	public static Locale getLocale() {
		return _loc;
	}

	public static void setLocale(Locale loc) {
		_loc = loc;
	}

	/**
	 * 获取时间标记 - 精确到秒
	 *
	 * @return
	 */
	public static int getTodaySecond() {
		return nowSecond() - getTodayZeroClockS();
	}

	/**
	 * 获取时间标记 - 精确到分钟
	 *
	 * @return
	 */
	public static int getTodayMinute() {
		Calendar objCalendar = newCalendar();
		int hour = objCalendar.get(Calendar.HOUR_OF_DAY);
		int minute = objCalendar.get(Calendar.MINUTE);

		return (hour * 100) + minute;
	}

	/**
	 * 获取当前时间的小时部分（24小时制）
	 *
	 * @return
	 */
	public static int getTodayHour() {
		Calendar objCalendar = newCalendar();
		return objCalendar.get(Calendar.HOUR_OF_DAY);
	}

	/**
	 * 获取今天指定小时的毫秒数
	 *
	 * @param hour
	 * @return
	 */
	public static long getTodayHourMS(int hour) {
		return getTodayZeroClockMS(0) + hour * 3600000;
	}

	/**
	 * 获取当前时间距纪元所经历的毫秒数
	 *
	 * @return
	 */
	public static long nowMS() {
		Calendar objCalendar = newCalendar();
		// TimeZone tz = TimeZone.getTimeZone("UTC");
		// objCalendar.setTimeZone(tz);
		return objCalendar.getTimeInMillis();
	}

	/**
	 * 获取当前时间距纪元所经历的秒数 可表示从1970.1.1后 68年时间
	 *
	 * @return
	 */
	public static int nowSecond() {
		Calendar objCalendar = newCalendar();
		int iNowTime = (int) (objCalendar.getTimeInMillis() / 1000);
		return iNowTime;
	}

	/**
	 * 获取指定时间当天0点的时间,单位毫秒
	 *
	 * @param timeMS
	 * @return
	 */
	public static long getZeroClockMS(long timeMS) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(timeMS);
		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		objCalendar.set(year, month, day, 0, 0, 0);

		return objCalendar.getTimeInMillis();
	}

	/**
	 * 获取指定时间当天0点的时间,单位秒
	 *
	 * @param timeSec
	 * @return
	 */
	public static int getZeroClockS(int timeSec) {
		return (int) (getZeroClockMS((long) timeSec * (long) 1000) / 1000);
	}

	/**
	 * 获取指定时间当天24点的时间,单位毫秒
	 *
	 * @param timeMS
	 * @return
	 */
	public static long get24ClockMS(long timeMS) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(timeMS);
		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		objCalendar.set(year, month, day + 1, 0, 0, 0);

		return objCalendar.getTimeInMillis();
	}

	/**
	 * 获取指定时间当天24点的时间,单位秒
	 *
	 * @param timeSec
	 * @return
	 */
	public static int get24ClockS(int timeSec) {
		return (int) (getZeroClockMS((long) timeSec * (long) 1000) / 1000);
	}

	/**
	 * 获取今天0点时间，毫秒
	 *
	 * @return
	 */
	public static long getTodayZeroClockMS() {
		return getTodayZeroClockMS(0);
	}

	/**
	 * 获取今天0点时间，毫秒
	 *
	 * @param offsetSec
	 *            (偏移量)
	 * @return
	 */
	public static long getTodayZeroClockMS(int offsetSec) {
		Calendar objCalendar = newCalendar();
		objCalendar.add(Calendar.HOUR_OF_DAY, -offsetSec / 3600);

		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		objCalendar.set(year, month, day, 0, 0, 0);

		return objCalendar.getTimeInMillis();
	}

	/**
	 * 获取今天0点时间，秒
	 *
	 * @return
	 */
	public static int getTodayZeroClockS() {
		return (int) (getTodayZeroClockMS(0) / 1000);
	}

	/**
	 * 获取今天0点时间，秒
	 *
	 * @param offsetSec
	 *            (偏移量)
	 * @return
	 */
	public static int getTodayZeroClockS(int offsetSec) {
		return (int) (getTodayZeroClockMS(offsetSec) / 1000);
	}

	/**
	 * 获取指定时间是第几天
	 *
	 * @param time
	 * @return
	 */
	public static int getDayIndex(int time) {
		return getZeroClockS(time) / (60 * 60 * 24);
	}

	/**
	 * 获取今天是第几天
	 *
	 * @param time
	 * @return
	 */
	public static int getTodayIndex() {
		return getDayIndex(nowSecond());
	}

	/**
	 * 获取今天是周几
	 *
	 * @return
	 */
	public static int getDayOfWeek() {
		Calendar cal = Calendar.getInstance();
		int w = cal.get(Calendar.DAY_OF_WEEK) - 1; // 周0 - 6， 0是周日
		if (0 == w) {
			w = 7;
		}
		return w;
	}

	/**
	 * 到下一小时的秒数
	 *
	 * @return
	 */
	public static int getNextHourSecond() {
		Calendar objCalendar = newCalendar();
		int minute = objCalendar.get(Calendar.MINUTE);
		int second = objCalendar.get(Calendar.SECOND);
		return (60 - minute) * 60 - second;
	}

	/**
	 * 获取距离下一个12点整的时间
	 *
	 * @return
	 */
	public static int getNext12ColockLeft() {
		Calendar objCalendar = newCalendar();
		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);

		Calendar targetCalendar = newCalendar();
		targetCalendar.set(year, month, day, 0, 0, 0);
		targetCalendar.add(Calendar.DAY_OF_MONTH, 1);

		long nextRound = targetCalendar.getTimeInMillis() - objCalendar.getTimeInMillis();

		return (int) (nextRound / 1000);
	}

	/**
	 * 获取本周第一天0点时间，毫秒
	 *
	 * @return
	 */
	public static long getFirstDayOfWeekZeroClockMS(long timeMS) {

		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(timeMS);
		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		int weekday = objCalendar.get(Calendar.DAY_OF_WEEK);

		Calendar targetCalendar = newCalendar();
		targetCalendar.set(year, month, day - weekday + 1, 0, 0, 0); // 周日那天0点的时间
		return targetCalendar.getTimeInMillis();
	}

	/**
	 * 获取本周第一天0点时间，毫秒
	 *
	 * @return
	 */
	public static long getFirstDayOfWeekZeroClockMS() {
		Calendar objCalendar = newCalendar();
		int year = objCalendar.get(Calendar.YEAR);
		int month = objCalendar.get(Calendar.MONTH);
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		int weekday = objCalendar.get(Calendar.DAY_OF_WEEK);
		Calendar targetCalendar = newCalendar();
		targetCalendar.set(year, month, day - weekday + 1, 0, 0, 0); // 周日那天0点的时间

		return targetCalendar.getTimeInMillis();
	}

	/**
	 * 获取本周第一天0点时间，秒
	 *
	 * @return
	 */
	public static int getFirstDayOfWeekZeroClockS() {
		return (int) (getFirstDayOfWeekZeroClockMS() / 1000);
	}

	/**
	 * 获取本月第一天0点时间，毫秒
	 *
	 * @param offsetSecond
	 *            (偏移量：秒)
	 * @return
	 */
	public static long getFirstDayOfMonthZeroClockMS(int offsetSecond) {
		Calendar targetCalendar = newCalendar();
		if (offsetSecond != 0) {
			int offsetHour = offsetSecond / 3600;
			targetCalendar.add(Calendar.HOUR_OF_DAY, -offsetHour);
		}
		int year = targetCalendar.get(Calendar.YEAR);
		int month = targetCalendar.get(Calendar.MONTH);

		targetCalendar.set(year, month, 1, 0, 0, 0);
		targetCalendar.set(Calendar.MILLISECOND, 0);

		return targetCalendar.getTimeInMillis();
	}

	/**
	 * 获取本月第一天0点时间，秒
	 *
	 * @return
	 */
	public static int getFirstDayOfMonthZeroClockS(int offsetSecond) {
		return (int) (getFirstDayOfMonthZeroClockMS(0) / 1000);
	}

	/**
	 * 获取一个数值表示当前的周编号 小时 偏移。 eg: 3 则周一3点才认为是周一
	 *
	 * @return 返回YYWW形式
	 */
	public static int getNowWeekNum(int offsetHour) {
		Calendar objCalendar = newCalendar();

		objCalendar.add(Calendar.HOUR_OF_DAY, -offsetHour);
		objCalendar.add(Calendar.DAY_OF_YEAR, -1);

		int yearNum = objCalendar.get(Calendar.YEAR);
		int weekNum = objCalendar.get(Calendar.WEEK_OF_YEAR);

		if (weekNum == 1) {
			Calendar tmpWeek = newCalendar();
			tmpWeek.add(Calendar.HOUR_OF_DAY, -offsetHour);
			objCalendar.add(Calendar.DAY_OF_YEAR, -1);

			tmpWeek.set(Calendar.DAY_OF_MONTH, 1);
			if (tmpWeek.get(Calendar.DAY_OF_WEEK) > 1) {
				// 本周第一天不是本月第一天年份需要减一
				yearNum--;

				// get the max week count for last year
				tmpWeek.set(Calendar.YEAR, yearNum);
				weekNum = tmpWeek.getActualMaximum(Calendar.WEEK_OF_YEAR);
			}
		}

		int weekSerialize = yearNum * 100 + weekNum;

		return weekSerialize;
	}

	/**
	 * 获取当前时间的礼拜值,星期
	 *
	 * @return
	 */
	public static int getNowDay() {
		Calendar cal = newCalendar();
		cal.setTime(new Date());
		int calDay = cal.get(Calendar.DAY_OF_WEEK) - 1;
		if (calDay == 0) {
			return 7;
		}
		return calDay;
	}

	/**
	 * 获取当前时间-指定偏移量的礼拜值,星期(参数：秒偏移量)
	 *
	 * @return
	 */
	public static int getNowDay(int offsetSecond) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTime(new Date());

		int offsetHour = offsetSecond / 3600;

		objCalendar.add(Calendar.HOUR_OF_DAY, -offsetHour);
		int calDay = objCalendar.get(Calendar.DAY_OF_WEEK) - 1;
		if (calDay == 0) {
			return 7;
		}
		return calDay;
	}

	/**
	 * 获取一个数值表示当前的月编号
	 *
	 * @return
	 */
	public static int getNowMonthNum() {
		Calendar objCalendar = newCalendar();
		int yearNum = objCalendar.get(Calendar.YEAR);
		int monthNum = objCalendar.get(Calendar.MONTH);

		int monthSerialize = yearNum * 100 + monthNum;

		return monthSerialize;
	}

	/**
	 * 获取当前日期的月份(加上指定偏移量【秒】)
	 *
	 * @return
	 */
	public static int getNowMonth(int offsetSecond) {
		Calendar objCalendar = newCalendar();

		if (offsetSecond != 0) {
			int offsetHour = offsetSecond / 3600;
			objCalendar.add(Calendar.HOUR_OF_DAY, -offsetHour);
		}

		int monthNum = objCalendar.get(Calendar.MONTH);

		return monthNum + 1;
	}

	public static int getFirstDayOfMonth() {
		Calendar objCalendar = newCalendar();
		int day = objCalendar.get(Calendar.DAY_OF_MONTH);
		return day;
	}

	/**
	 * 获取当前日期的月份
	 *
	 * @return
	 */
	public static int getNowMonth() {
		Calendar objCalendar = newCalendar();
		int monthNum = objCalendar.get(Calendar.MONTH);

		return monthNum;
	}

	/**
	 * 获取当前时间的，获取年月日时分秒
	 *
	 * @return
	 */
	public static Timestamp getNowTimestamp() {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", _loc);
		return Timestamp.valueOf(df.format(objCalendar.getTime()));
	}

	public static Timestamp getTimestamp(int timeSec) {
		if (timeSec <= 0) {
			return null;
		}
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(timeSec * 1000l);
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", _loc);
		return Timestamp.valueOf(df.format(objCalendar.getTime()));
	}

	// 当前日期描述为指定格式
	/**
	 * 获取当前时间的字符串描述 yyyy-MM-dd HH:mm:ss
	 *
	 * @return
	 */
	public static String getNowTimeString() {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取当前时间的字符串描述yyyy-MM-dd HH:mm:ss.SSS
	 *
	 * @return
	 */
	public static String getStringMS() {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取当前时间的字符串描述，只获取年月日 yyyyMMdd
	 *
	 * @return
	 */
	public static String getNowTimeStringYMD() {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取当前时间的字符串描述，获取年月日时分秒，中间不分隔 yyyyMMddHHmmss
	 *
	 * @return
	 */
	public static String getNowTimeStringYMDHMS() {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取当前时间的字符串描述 (指定格式)
	 *
	 * @return
	 */
	public static String getNowTimeString(String format) {
		Calendar objCalendar = newCalendar();
		SimpleDateFormat df = new SimpleDateFormat(format, _loc);
		return df.format(objCalendar.getTime());
	}

	// 指定日期描述为指定格式
	/**
	 * 获取指定时间点的字符串描述 yyyy-MM-dd HH:mm:ss.SSS，毫秒
	 *
	 * @param lTimeS
	 *            距纪元所经历的毫秒
	 * @return
	 */
	public static String getTimeStringMS(long lTimeMS) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(lTimeMS);
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取指定时间点的字符串描述 yyyy-MM-dd HH:mm:ss，秒
	 *
	 * @param lTimeS
	 *            距纪元所经历的秒数
	 * @return
	 */
	public static String getTimeString(long lTimeS) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(lTimeS * 1000);
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取指定时间点的字符串描述 yyyy-MM-dd(E) HH:mm:ss，秒
	 *
	 * @param lTimeS
	 *            距纪元所经历的秒数
	 * @return
	 */
	public static String getTimeStringS(long lTimeS) {
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(lTimeS * 1000);
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd(E) HH:mm:ss", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * 获取指定时间点的字符串描述yyyyMMdd，秒
	 *
	 * @param lTimeS
	 *            距纪元所经历的秒数
	 * @return
	 */
	public static String getTimeStringSYMD(long lTimeS) {
		if (lTimeS <= 0) {
			return "";
		}
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(lTimeS * 1000);
		SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd", _loc);
		return df.format(objCalendar.getTime());
	}

	/**
	 * ********************************************************
	 * 获取YYYYMMDD的整型数值(偏移量：秒)
	 *
	 * @return
	 */
	public static int getNowTimeDate(int offsetSecond) {
		Calendar objCalendar = newCalendar();

		int offsetHour = offsetSecond / 3600;
		objCalendar.add(Calendar.HOUR_OF_DAY, -offsetHour);

		return _getDateNum(objCalendar);
	}

	/**
	 * ******************************************************** 获取YYYYMMDD的整型数值
	 *
	 * @return
	 */
	public static int getNowTimeDate() {
		Calendar objCalendar = newCalendar();
		return _getDateNum(objCalendar);
	}

	/**
	 * ******************************************************** 获取YYYYMMDD的整型数值
	 *
	 * @param objCalendar
	 * @return
	 */
	public static int getNowTimeDate(Calendar objCalendar) {
		int nDate = objCalendar.get(Calendar.YEAR) * 10000 + (objCalendar.get(Calendar.MONTH) + 1) * 100 + objCalendar.get(Calendar.DAY_OF_MONTH);
		return nDate;
	}

	/**
	 * ******************************************************** 获取YYYYMMDD的整型数值
	 *
	 * @return
	 */
	public static int getYesterdayDate() {
		Calendar objCalendar = newCalendar();
		objCalendar.add(Calendar.DAY_OF_MONTH, -1);

		return _getDateNum(objCalendar);
	}

	/**
	 * ******************************************************** 获取YYYYMMDD的整型数值
	 *
	 * @return
	 */
	public static int getDateNum(int _deltaDay) {
		Calendar objCalendar = newCalendar();
		objCalendar.add(Calendar.DAY_OF_MONTH, _deltaDay);

		return _getDateNum(objCalendar);
	}

	protected static int _getDateNum(Calendar _date) {
		int nDate = _date.get(Calendar.YEAR) * 10000 + (_date.get(Calendar.MONTH) + 1) * 100 + _date.get(Calendar.DAY_OF_MONTH);
		return nDate;
	}

	private static Calendar newCalendar() {
		return Calendar.getInstance(_timeZone, _loc);
	}

	/**
	 * 判断时间是否同一天
	 * 
	 * @param a
	 *            秒级时间戳
	 * @param b
	 *            秒级时间戳
	 * @return
	 */
	public static boolean isSameDayWithInTimeZone(int a, int b) {
		int offset = _timeZone.getRawOffset() / 1000;
		final int ONEDAY = 60 * 60 * 24;
		return (a + offset) / ONEDAY == (b + offset) / ONEDAY;
	}

	public static Date getDate(int timeInt) throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date d1 = sdf.parse(CommTime.getTimeString(timeInt));
		return d1;

	}

	/**
	 * 计算两个日期之间相差的天数
	 *
	 * @param smdateInt
	 *            较小的时间
	 * @param bdateInt
	 *            较大的时间
	 * @return 相差天数
	 * @throws ParseException
	 */
	public static int daysBetween(int smdateInt, int bdateInt) {
		long between_days = 0L;
		try {
			Date smdate = getDate(smdateInt);
			Date bdate = getDate(bdateInt);

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			smdate = sdf.parse(sdf.format(smdate));
			bdate = sdf.parse(sdf.format(bdate));
			Calendar cal = Calendar.getInstance();
			cal.setTime(smdate);
			long time1 = cal.getTimeInMillis();
			cal.setTime(bdate);
			long time2 = cal.getTimeInMillis();
			between_days = (time2 - time1) / (1000 * 3600 * 24);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return Integer.parseInt(String.valueOf(between_days));
	}

	/**
	 * 小时 时间差
	 *
	 * @return
	 */
	public static int hourTimeDifference(int endtime) {
		int nowTime = nowSecond();
		// 获得两个时间的毫秒时间差异
		int diff = endtime - nowTime;
		// 计算差多少小时
		int hour = diff % DaySec / HourSec;
		return hour;
	}

	/**
	 * 分 时间差
	 *
	 * @return
	 */
	public static int minTimeDifference(int endtime) {
		int nowTime = nowSecond();
		// 获得两个时间的毫秒时间差异
		int diff = endtime - nowTime;
		// 计算差多少分钟
		int min = diff % DaySec % HourSec / MinSec;
		return min;
	}

	/**
	 * 分 时间差
	 *
	 * @return
	 */
	public static int minTimeDifference(int nowTime, int endtime) {
		// int nowTime = nowSecond();
		// 获得两个时间的毫秒时间差异
		int diff = endtime - nowTime;
		// 计算差多少分钟
		int min = diff % DaySec % HourSec / MinSec;
		return min;
	}

	/**
	 * 秒 时间差
	 *
	 * @return
	 */
	public static int secondTimeDifference(int endtime) {
		int nowTime = nowSecond();
		// 获得两个时间的毫秒时间差异
		int diff = endtime - nowTime;
		// 计算差多少分钟
		int min = diff;
		return min;
	}

	/**
	 * 秒 时间差
	 *
	 * @return
	 */
	public static int secondTimeDifference(int nowTime, int endtime) {
		// int nowTime = nowSecond();
		// 获得两个时间的毫秒时间差异
		int diff = endtime - nowTime;
		// 计算差多少分钟
		int min = diff;
		return min;
	}

	/**
	 * 检查时间是否本周内
	 *
	 * @return
	 */
	public static boolean checkTimeThisWeek(int nowTime) {
		// 本周一
		int mondayClock = (getFirstDayOfWeekZeroClockS() + DaySec);
		// 本周日
		int SundayClock = (mondayClock + WeekSec) - 1;
		// 检查时间是否本周内
		if (mondayClock <= nowTime && nowTime <= SundayClock) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 检查时间区间 检查当前时间是否在指定的时间区间内
	 *
	 * @param startTime
	 *            开始时间
	 * @param endTime
	 *            结束时间
	 */
	public static boolean checkTimeIntervale(int startTime, int endTime) {
		int nowTime = nowSecond();
		if (startTime <= nowTime && nowTime < endTime) {
			return true;
		}
		return false;
	}

	/**
	 * 将时间戳的时间往后推一天
	 *
	 * @return
	 */
	public static int getDayAfter(int nowTime) {
		long longTime = nowTime * (long) 1000;
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(longTime);
		objCalendar.add(Calendar.DATE, 1);
		return (int) (objCalendar.getTime().getTime() / 1000);
	}

	/**
	 * 将时间戳的时间往后推一周
	 *
	 * @return
	 */
	public static int getWeekAfter(int nowTime) {
		long longTime = nowTime * (long) 1000;
		Calendar objCalendar = newCalendar();
		objCalendar.setTimeInMillis(longTime);
		objCalendar.add(Calendar.WEEK_OF_YEAR, 1);
		return (int) (objCalendar.getTime().getTime() / 1000);
	}

	/*
	 * 将时间转换为时间戳
	 */
	public static int dateToStamp(String s) {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date;
		long ts = 0;
		try {
			date = simpleDateFormat.parse(s);
			ts = date.getTime();
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return (int) (ts / 1000);
	}

	public static void main(String[] args) {
		System.out.println(CommTime.getDayAfter(1522029600));
	}

}
