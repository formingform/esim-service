package com.topos.esim.common;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author Administrator
 */
@Slf4j
public class TimeUtils {


    /**
     * 字符串时间转Date
     *
     * @param blockTimeStr 字符串时间
     * @return date
     */
    public static Date changeStringTimeToDate(String blockTimeStr) {
        if (blockTimeStr.length() < 10) {
            return new Date();
        }
        try {
            blockTimeStr = blockTimeStr.toLowerCase().startsWith("0x") ? blockTimeStr.substring(2) : blockTimeStr;
            long blockTime = Long.parseLong(blockTimeStr, 16);
            blockTime = String.valueOf(blockTime).length() == 10 ? blockTime * 1000 : blockTime;
            return new Date(blockTime);
        } catch (Exception e) {
            log.error("BlockChain time change error so use default");
            return new Date();
        }
    }

    /**
     * 计算昨日的开始时间，结束时间
     * 开始时间是：00:00:00，结束时间是：23:59:59
     *
     * @return 昨日的开始时间，结束时间。
     */
    public static Pair<Date, Date> getYesterdayTime() {
        //获取当前已期的实例
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        //获歌昨天的日期
        calendar.add(Calendar.DAY_OF_MONTH, -1);

        // 设置评始时间为昨天的点0点0分0秒。
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        // 获取开始时间
        Date startTime = calendar.getTime();
        // 设置结束时间为昨天的23点59分59秒
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        // 获跟结束时间
        Date endTime = calendar.getTime();
        return new ImmutablePair<>(startTime, endTime);
    }


    /**
     * 获取前一天日期
     * @param date 当前日期
     * @return 前一天日期
     */
    public static Date getPreDay(Date date) {
        // 使用 Calendar 减去一天
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        // 减去一天
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        return calendar.getTime();
    }

    public static Pair<Long, Long> getYesterdayUTCTimestampInSecond() {
        LocalDateTime yesterday = LocalDateTime.now(ZoneId.of("UTC")).minusDays(1);         // 获取昨日的日期和时间

        Long startOfDay = yesterday.with(LocalTime.MIN).toEpochSecond(ZoneOffset.UTC);
        Long endOfDay = yesterday.with(LocalTime.MAX).toEpochSecond(ZoneOffset.UTC);

        return new ImmutablePair<>(startOfDay, endOfDay);
    }

    public static Pair<Long, Long> getYesterdayUTCTimestampInSecond2() {
        LocalDate yesterday = LocalDate.now().minusDays(1);         // 获取昨日的日期和时间

        Long startOfDay = yesterday.atTime(LocalTime.MIN).toEpochSecond(ZoneOffset.UTC);
        Long endOfDay = yesterday.atTime(LocalTime.MAX).toEpochSecond(ZoneOffset.UTC);

        return new ImmutablePair<>(startOfDay, endOfDay);
    }

    /**
     * blockTime = 1726042499L,
     *
     * 表示的UTC时间是：2024-09-11 08:14:59
     * 如果在一个本地时区是东8区的机器上展示，则是：2024-09-11 16:14:59
     *
     * @param blockTime
     * @return
     */
    public static Date changeBigIntegerTimeToDate(long blockTime) {
        if (String.valueOf(blockTime).length() == 10) {
            return new Date(blockTime * 1000);
        }
        if (String.valueOf(blockTime).length() == 13) {
            return new Date(blockTime);
        }
        log.error("block time is wrong");
        return new Date();
    }

    public static LocalDate timestampToLocalDate(long blockTime) {
         if (String.valueOf(blockTime).length() == 10) {
            return Instant.ofEpochSecond(blockTime).atZone(ZoneOffset.UTC).toLocalDate();
        }
        if (String.valueOf(blockTime).length() == 13) {
            return Instant.ofEpochMilli(blockTime).atZone(ZoneOffset.UTC).toLocalDate();
        }
        log.error("block time is wrong");
        return LocalDate.now();
    }

    public static String changeDateToString8(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return sdf.format(date);
    }

    public static Date int8ToDate(int intDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        try {
            return sdf.parse(String.valueOf(intDate));
        } catch (ParseException e) {
            throw new RuntimeException("int8 转日期失败，失败原因：" + e.getMessage());
        }
    }


    public static void sleepSecond(int second) {
        try {
            TimeUnit.SECONDS.sleep(second);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static Date dayAddOne(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTime();
    }

    public static LocalTime getLocalTime(String timeStr) {
        return LocalTime.parse(timeStr);
    }

    /**
     * 计算当前时间距离今天结束时间还有多少秒
     *
     * @param currentDate 当前时间
     * @return 相差多少秒
     */
    public static long getRemainSecondsOneDay(Date currentDate) {
        LocalDateTime currentDateTime = LocalDateTime.ofInstant(currentDate.toInstant(), ZoneId.systemDefault());
        LocalDateTime midnight = currentDateTime.toLocalDate().plusDays(1).atStartOfDay();
        return ChronoUnit.SECONDS.between(currentDateTime, midnight);
    }

    public static long getRemainMillis(Date currentDate) {
        LocalDateTime currentDateTime = LocalDateTime.ofInstant(currentDate.toInstant(), ZoneId.systemDefault());
        LocalDateTime midnight = currentDateTime.toLocalDate().plusDays(1).atStartOfDay();
        return ChronoUnit.MILLIS.between(currentDateTime, midnight);
    }


    /**
     * 格式化日期为：yyyy年mm月dd日
     *
     * @param date 当前时间
     * @return 格式化的时间
     */
    public static String formatChineseDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年MM月dd日");
        // 格式化日期
        return formatter.format(date);
    }

    public static String formatChineseDateTime(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
        // 格式化日期
        return formatter.format(date);
    }

    /**
     * 时间字符串转date
     * @param dateStr 日期时间字符串
     * @return date
     */
    public static Date parseDateStr(String dateStr) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            return format.parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

/*
    public static void main(String[] args) {

        System.out.println("UUID:+" + UUID.randomUUID());

        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        Instant instant =  Instant.ofEpochSecond(1726042499L);
        Date date = Date.from(instant);

        System.out.println("date:+" + date.toString());

        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        System.out.println("localDateTime:+" + localDateTime.toString());
    }
*/


//    public static void main(String[] args) throws IOException {
//        String timeStr = "0x66a07022";
//        System.out.println("转换后的时间为>>>" + changeStringTimeToDate(timeStr));
//        String testNetHttpsUrl = "https://devnet2openapi.platon.network/rpc";
//        String block = "60306211";
//        org.web3j.protocol.Web3j web3j = org.web3j.protocol.Web3j.build(new org.web3j.protocol.http.HttpService(testNetHttpsUrl));
//        EthBlock ethBlock = web3j.ethGetBlockByNumber(new DefaultBlockParameterNumber(Long.parseLong(block)), true).send();
//        Date date = changeBigIntegerTimeToDate(ethBlock.getBlock().getTimestamp().longValue());
//        System.out.println(date);
//        System.out.println(changeDateToString8(date));

//        LocalTime time1 = getLocalTime("17:30:00");
//        LocalTime time2 = LocalTime.now();
//
//        // 使用isBefore()方法
//        if (time2.isBefore(time1)) {
//            System.out.println(time1 + " 在 " + time2 + " 之前");
//        }
//        for (int i = 101; i < 367; i++) {
//            System.out.println("select "+i+" union");
//        }
//
//    }
}
