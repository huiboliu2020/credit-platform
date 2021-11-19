package io.renren.modules.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 日期工具类
 */
public class DateUtils {
    /**
     * 英文简写 如：2010-12-01
     */
    public static final String FORMAT_SHORT = "yyyy-MM-dd";
    /**
     * 英文全称（默认） 如：2010-12-01 23:15:06
     */
    public static final String FORMAT_LONG = "yyyy-MM-dd HH:mm:ss";
    /**
     * 精确到毫秒的完整时间 如：yyyy-MM-dd HH:mm:ss.S
     */
    public static final String FORMAT_FULL = "yyyy-MM-dd HH:mm:ss.SSS";


    /**
     * 返回格式化日期字符串, 如：2010-12-01
     *
     * @param date
     * @return
     */
    public static String formatShortDate(Date date) {
        return format(date, FORMAT_SHORT);
    }

    /**
     * 返回格式化日期字符串, 如：2010-12-01 23:15:06
     *
     * @param date
     * @return
     */
    public static String formatLongDate(Date date) {
        return format(date, FORMAT_LONG);
    }

    /**
     * 返回用户格式格式化日期字符串
     *
     * @param date
     * @param pattern
     * @return
     */
    public static String format(Date date, String pattern) {
        String result = "";
        if (date != null) {
            SimpleDateFormat df = new SimpleDateFormat(pattern);
            result = df.format(date);
        }
        return (result);
    }

    /**
     * 返回当前系统日期
     *
     * @return
     */
    public static String getNowDate() {
        return format(new Date(), FORMAT_SHORT);
    }

    /**
     * 返回当前系统日期时间
     *
     * @return
     */
    public static String getNowDateTime() {
        return format(new Date(), FORMAT_LONG);
    }

    /**
     * 根据用户格式返回当前系统日期或时间
     *
     * @param format
     * @return
     */
    public static String getNow(String format) {
        return format(new Date(), format);
    }

    /**
     * 获取时间戳
     *
     * @return
     */
    public static String getTimeString() {
        return format(Calendar.getInstance().getTime(), FORMAT_FULL);
    }

    /**
     * 获取日期年份
     *
     * @param date
     * @return
     */
    public static String getYear(Date date) {
        String result = "";
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            result = String.valueOf(cal.get(Calendar.YEAR));
        }
        return result;
    }

    /**
     * 获取日期月份
     *
     * @param date
     * @return
     */
    public static String getMonth(Date date) {
        String result = "";
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            result = String.valueOf(cal.get(Calendar.MONTH) + 1);
        }
        return result;
    }

    /**
     * 获取日期天
     *
     * @param date
     * @return
     */
    public static String getDay(Date date) {
        String result = "";
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            result = String.valueOf(cal.get(Calendar.DATE));
        }
        return result;
    }

    /**
     * 使用预设格式提取字符串日期
     *
     * @param strDate
     * @return
     */
    public static Date parse(String strDate) {
        return parse(strDate, FORMAT_LONG);
    }

    /**
     * 使用用户格式提取字符串日期
     *
     * @param strDate
     * @param pattern
     * @return
     */
    public static Date parse(String strDate, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        try {
            return sdf.parse(strDate);
        } catch (ParseException e) {
            return null;
        }
    }
    /**
     * 根据指定的格式将字符串转换成Date 如输入：2003-11-19 11:20:20将按照这个转成时间
     *
     * @param src     将要转换的原始字符窜
     * @param pattern 转换的匹配格式
     * @return 如果转换成功则返回转换后的日期
     * @throws ParseException
     */
    public static Date parseDate(String src, String pattern) throws ParseException {
        return getSDFormat(pattern).parse(src);

    }
    // 指定模式的时间格式
    private static SimpleDateFormat getSDFormat(String pattern) {
        return new SimpleDateFormat(pattern);
    }
    /**
     * 在日期上增加数个整年
     *
     * @param date 日期
     * @param n    要增加的年数
     * @return
     */
    public static Date addYear(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.YEAR, n);
        return cal.getTime();
    }

    /**
     * 在日期上增加数个整月
     *
     * @param date 日期
     * @param n    要增加的月数
     * @return
     */
    public static Date addMonth(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, n);
        return cal.getTime();
    }

    /**
     * 在日期上增加天数
     *
     * @param date 日期
     * @param n    要增加的天数
     * @return
     */
    public static Date addDay(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, n);
        return cal.getTime();
    }

    /**
     * 在日期上增加分钟数
     *
     * @param date 日期
     * @param n    要增加的分钟数
     * @return
     */
    public static Date addMinute(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, n);
        return cal.getTime();
    }

    /**
     * 比较日期大小
     *
     * @param date1
     * @param date2
     * @return
     */
    public static int compareDate(String date1, String date2) {
        return compareDate(date1, date2, FORMAT_LONG);
    }

    /**
     * 比较日期大小
     *
     * @param date1
     * @param date2
     * @param pattern
     * @return
     */
    public static int compareDate(String date1, String date2, String pattern) {
        date1 = date1 + " 00:00:00";
        date2 = date2 + " 00:00:00";

        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        try {
            c1.setTime(parse(date1, pattern));
            c2.setTime(parse(date2, pattern));
        } catch (Exception e) {
            System.err.println("格式不正确");
        }

        //result==0：相等
        //result<0：date1小于date2
        //result>0：date1大于date2
        int result = c1.compareTo(c2);
        return result;
    }

    /**
     * 计算两个日期之间相差的周年数
     *
     * @param dateStr1
     * @param dateStr2
     * @param pattern
     * @return
     */
    public static int getYearCha(String dateStr1, String dateStr2, String pattern) {
        Date date1 = parse(dateStr1, pattern);
        Date date2 = parse(dateStr2, pattern);
        return getYearCha(date1, date2);
    }

    /**
     * 计算两个日期之间相差的周年数
     *
     * @param date1
     * @param date2
     * @return
     */
    public static int getYearCha(Date date1, Date date2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(date1);
        c2.setTime(date2);
        int c1_year = c1.get(Calendar.YEAR);
        int c2_year = c2.get(Calendar.YEAR);
        int yearCha = c1_year - c2_year;
        return yearCha;
    }

    /**
     * 计算两个日期之间相差的月数
     *
     * @param dateStr1
     * @param dateStr2
     * @param pattern
     * @return
     */
    public static int getMonthCha(String dateStr1, String dateStr2, String pattern) {
        Date date1 = parse(dateStr1, pattern);
        Date date2 = parse(dateStr2, pattern);
        return getMonthCha(date1, date2);
    }

    /**
     * 计算两个日期之间相差的月数
     *
     * @param date1
     * @param date2
     * @return
     */
    public static int getMonthCha(Date date1, Date date2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(date1);
        c2.setTime(date2);
        int c1_year = c1.get(Calendar.YEAR);
        int c2_year = c2.get(Calendar.YEAR);
        int c1_month = c1.get(Calendar.MONTH) + 1;
        int c2_month = c2.get(Calendar.MONTH) + 1;
        int yearCha = c1_year - c2_year;
        int monthCha = c1_month - c2_month;
        return (yearCha * 12) + monthCha;
    }

    /**
     * 计算两个日期之间相差的天数
     *
     * @param dateStr1
     * @param dateStr2
     * @param pattern
     * @return
     */
    public static int getDayCha(String dateStr1, String dateStr2, String pattern) {
        Date date1 = parse(dateStr1, pattern);
        Date date2 = parse(dateStr2, pattern);
        return getDayCha(date1, date2);
    }

    /**
     * 计算两个日期之间相差的天数
     *
     * @param date1
     * @param date2
     * @return
     */
    public static int getDayCha(Date date1, Date date2) {
        Calendar c1 = Calendar.getInstance();
        c1.setTime(date1);
        long t1 = c1.getTime().getTime();

        Calendar c2 = Calendar.getInstance();
        c2.setTime(date2);
        long t2 = c2.getTime().getTime();

        return (int) (t1 / 1000 - t2 / 1000) / 3600 / 24;
    }

    /**
     * 按用户格式字符串计算距离今天的天数
     *
     * @param date
     * @param format
     * @return
     */
    public static int countDays(String date, String format) {
        long bt = Calendar.getInstance().getTime().getTime();
        Calendar c = Calendar.getInstance();
        c.setTime(parse(date, format));
        long at = c.getTime().getTime();
        return (int) (bt / 1000 - at / 1000) / 3600 / 24;
    }

    /**
     * 按默认格式的字符串计算距离今天的天数, 如：2010-12-01 23:15:06
     *
     * @param date
     * @return
     */
    public static int countDays(String date) {
        return countDays(date, FORMAT_LONG);
    }

    /**
     * 日期转化为大写
     *
     * @param dateStr
     * @return
     */
    public static String dataToUpper(String dateStr) {
        String res = "";
        SimpleDateFormat df = new SimpleDateFormat(FORMAT_SHORT);
        Date date = null;
        try {
            date = df.parse(dateStr);
        } catch (Exception e) {
            // 日期型字符串格式错误
            System.out.println("日期型字符串格式错误");
        }
        if (date != null) {
            Calendar ca = Calendar.getInstance();
            ca.setTime(date);
            int year = ca.get(Calendar.YEAR);
            int month = ca.get(Calendar.MONTH) + 1;
            int day = ca.get(Calendar.DAY_OF_MONTH);
            res = numToUpper(year) + "年" + monthToUppder(month) + "月" + dayToUppder(day) + "日";
        }
        return res;
    }

    /**
     * 将数字转化为大写
     *
     * @param num
     * @return
     */
    public static String numToUpper(int num) {
        // String u[] = {"零","壹","贰","叁","肆","伍","陆","柒","捌","玖"};
        String u[] = {"〇", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
        char[] str = String.valueOf(num).toCharArray();
        String rstr = "";
        for (int i = 0; i < str.length; i++) {
            rstr = rstr + u[Integer.parseInt(str[i] + "")];
        }
        return rstr;
    }

    /**
     * 月转化为大写
     *
     * @param month
     * @return
     */
    public static String monthToUppder(int month) {
        if (month < 10) {
            return numToUpper(month);
        } else if (month == 10) {
            return "十";
        } else {
            return "十" + numToUpper(month - 10);
        }
    }

    /**
     * 日转化为大写
     *
     * @param day
     * @return
     */
    public static String dayToUppder(int day) {
        if (day < 20) {
            return monthToUppder(day);
        } else {
            char[] str = String.valueOf(day).toCharArray();
            if (str[1] == '0') {
                return numToUpper(Integer.parseInt(str[0] + "")) + "十";
            } else {
                return numToUpper(Integer.parseInt(str[0] + "")) + "十" + numToUpper(Integer.parseInt(str[1] + ""));
            }
        }
    }

    /**
     * 判断是否过期
     *
     * @param validTime 生产日期
     * @param second    有效期(单位秒)
     * @return
     */
    public static boolean isInValidTime(Date validTime, int second) {
        long currTime = System.currentTimeMillis();
        long valid = validTime.getTime();
        return ((currTime - valid) < (second * 1000));
    }

    /**
     * 根据日期获取日期所在季度
     *
     * @param date
     * @return
     */
    public static int getSeason(Date date) {
        int season = 0;
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int month = c.get(Calendar.MONTH);
        switch (month) {
            case Calendar.JANUARY:
            case Calendar.FEBRUARY:
            case Calendar.MARCH:
                season = 1;
                break;
            case Calendar.APRIL:
            case Calendar.MAY:
            case Calendar.JUNE:
                season = 2;
                break;
            case Calendar.JULY:
            case Calendar.AUGUST:
            case Calendar.SEPTEMBER:
                season = 3;
                break;
            case Calendar.OCTOBER:
            case Calendar.NOVEMBER:
            case Calendar.DECEMBER:
                season = 4;
                break;
            default:
                break;
        }
        return season;
    }

    /**
     * 根据季度数获取季度的开始时间结束时间
     *
     * @param quarter
     * @return
     */
    public static Map<String, Date> getQuarterStartEndTime(int quarter) {
        Map<String, Date> result = new HashMap<String, Date>();
        Calendar start = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        try {
            if (quarter == 1) {
                start.set(Calendar.MONTH, 0);
                start.set(Calendar.DATE, 1);
                end.set(Calendar.MONTH, 2);
                end.set(Calendar.DATE, 31);
            } else if (quarter == 2) {
                start.set(Calendar.MONTH, 3);
                start.set(Calendar.DATE, 1);
                end.set(Calendar.MONTH, 5);
                end.set(Calendar.DATE, 30);
            } else if (quarter == 3) {
                start.set(Calendar.MONTH, 6);
                start.set(Calendar.DATE, 1);
                end.set(Calendar.MONTH, 8);
                end.set(Calendar.DATE, 30);
            } else if (quarter == 4) {
                start.set(Calendar.MONTH, 9);
                start.set(Calendar.DATE, 1);
                end.set(Calendar.MONTH, 11);
                end.set(Calendar.DATE, 31);
            }

            start.set(Calendar.HOUR, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            end.set(Calendar.HOUR, 23);
            end.set(Calendar.MINUTE, 59);
            end.set(Calendar.SECOND, 59);

            result.put("startTime", start.getTime());
            result.put("endTime", end.getTime());
        } catch (Exception e) {

        }
        return result;
    }

    /**
     * 根据时间获取季度的开始时间结束时间
     *
     * @param date
     * @return
     */
    public static Map<String, Date> getQuarterStartEndTime(Date date) {
        int quarter = getSeason(date);
        return getQuarterStartEndTime(quarter);
    }
}
