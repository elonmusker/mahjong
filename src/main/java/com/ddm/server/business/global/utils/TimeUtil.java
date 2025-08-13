package com.ddm.server.business.global.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TimeUtil {
	
	
    /** 
     * 获取现在时间 
     *  
     * @return返回字符串格式 yyyy-MM-dd HH:mm:ss 
     */  
    public static String getStringDate() {  
     SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");  
     String dateString = formatter.format(new Date());  
     return dateString;  
    }  

	 /**
	 * 返回昨天
	 * @param today
	 * @return
	 */
	 public static Date yesterday(Date today) {
		 Calendar calendar = Calendar.getInstance();
		 calendar.setTime(today);
		 calendar.set(Calendar.DATE, calendar.get(Calendar.DATE) - 1);
		 return calendar.getTime();
	 }
	 
	 /**
	  * 返回明天
	  * @param today
	  * @return
	  */
	  public static Date tomorrow(Date today) {
		  Calendar calendar = Calendar.getInstance();
		  calendar.setTime(today);
		  calendar.set(Calendar.DATE, calendar.get(Calendar.DATE) + 1);
		  return calendar.getTime();
	  }
}
