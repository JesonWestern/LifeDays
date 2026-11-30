package com.lifedays.logic

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * 一次完整的「人生账单」快照。
 *
 * 所有与「现在」相关的字段都由 [computeLifeStats] 在给定时刻一次性算出，
 * 因此界面只需要按秒重建这一个对象，就能拿到全部数据。
 */
data class LifeStats(
    val birth: LocalDate,
    val isFuture: Boolean,

    /** 来到世界的天数（未来日期为 0） */
    val totalDays: Long,
    /** 选了未来日期时，距离那天还有多少天；否则为 0 */
    val daysAhead: Long,
    /** 今天恰好是生日 */
    val isBirthdayToday: Boolean,

    /** 精确年龄：X 岁 Y 月 Z 天 */
    val ageYears: Int,
    val ageMonths: Int,
    val ageDays: Int,

    val totalMonths: Long,
    val totalWeeks: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,

    /** 出生那天是星期几 */
    val weekday: String,
    /** 出生那天的日期在当年是第几天 */
    val dayOfYear: Int,
    val daysInBirthYear: Int,
    val isLeapBirthYear: Boolean,
    val isLeapDayBirth: Boolean,
    /** 出生季节 */
    val season: String,

    val zodiacSign: String,
    val zodiacEmoji: String,
    val chineseZodiac: String,
    val birthStone: String,
    val bornMonthName: String,

    /** 已庆祝过的生日次数 */
    val birthdaysPassed: Int,
    /** 距离下一次生日还有多少天 */
    val nextBirthdayInDays: Long,
    /** 下一次生日将满多少岁 */
    val nextBirthdayAge: Int,
    /** 下一次生日是星期几 */
    val nextBirthdayWeekday: String,

    /** 生命进度（以 80 岁为 100% 的粗略刻度） */
    val lifeProgress: Float,
    /** 下一个「整千天」里程碑 */
    val nextMilestone: Long,
    val daysToMilestone: Long,

    /** 趣味估算 */
    val heartbeats: Long,
    val breaths: Long,
    val sleepDays: Long,
    val moonOrbits: Long,
) {
    /** 已经过完的完整年份是否跨越闰日 */
    val leapDaysLived: Long get() = totalDays / 1461
}

/** 判断某个日期是否是未来 */
fun LocalDate.isFutureDate(today: LocalDate = LocalDate.now()): Boolean = isAfter(today)

/**
 * 核心计算：以 [birth] 为生日、[now] 为此刻，算出全部人生数据。
 *
 * @param birth 生日（允许是未来日期，此时 [LifeStats.isFuture] 为 true）
 * @param now   当前时刻，秒级刷新时每帧传入
 */
fun computeLifeStats(birth: LocalDate, now: LocalDateTime = LocalDateTime.now()): LifeStats {
    val today = now.toLocalDate()
    val isFuture = birth.isAfter(today)

    // ---------- 时间总量 ----------
    // 出生当天 0 点整算作起点，这样「活了几天」的语义最符合直觉：
    // 出生当天是第 1 天（已渡过 0 个完整天）。
    val birthStart = birth.atStartOfDay()
    val lived = if (isFuture) Duration.ZERO else Duration.between(birthStart, now)
    val seconds = lived.seconds.coerceAtLeast(0L)

    val days = seconds / 86_400L
    val hours = seconds / 3_600L
    val minutes = seconds / 60L
    val weeks = days / 7L

    // ---------- 精确年龄 ----------
    val period = if (isFuture) Period.ZERO else Period.between(birth, today)
    val totalMonths = if (isFuture) 0L else ChronoUnit.MONTHS.between(birth, today)

    // ---------- 生日 & 里程碑 ----------
    val nextBirthday = nextBirthdayOf(birth, today)
    val nextBirthdayInDays = ChronoUnit.DAYS.between(today, nextBirthday)
    val nextBirthdayAge = nextBirthday.year - birth.year

    val nextMilestone = ((days / 1000L) + 1L) * 1000L

    // ---------- 生命进度（80 岁刻度） ----------
    val lifeSpanDays = 80.0 * 365.2425
    val progress = (days / lifeSpanDays).coerceIn(0.0, 1.0).toFloat()

    // ---------- 趣味估算（均值粗略折算，仅供娱乐） ----------
    val heartbeats = seconds / 60L * 72L          // ≈72 次/分
    val breaths = seconds / 60L * 16L             // ≈16 次/分
    val sleepDays = days / 3L                     // 约 1/3 时间在睡觉
    val moonOrbits = days / 27L                   // 约 27.3 天绕地一圈

    return LifeStats(
        birth = birth,
        isFuture = isFuture,
        totalDays = days,
        daysAhead = if (isFuture) ChronoUnit.DAYS.between(today, birth) else 0L,
        isBirthdayToday = !isFuture &&
            birth.monthValue == today.monthValue &&
            birth.dayOfMonth == today.dayOfMonth,
        ageYears = period.years,
        ageMonths = period.months,
        ageDays = period.days,
        totalMonths = totalMonths,
        totalWeeks = weeks,
        totalHours = hours,
        totalMinutes = minutes,
        totalSeconds = seconds,
        weekday = weekdayCn(birth.dayOfWeek),
        dayOfYear = birth.dayOfYear,
        daysInBirthYear = birth.lengthOfYear(),
        isLeapBirthYear = birth.isLeapYear,
        isLeapDayBirth = birth.monthValue == 2 && birth.dayOfMonth == 29,
        season = seasonOf(birth.monthValue, birth.dayOfMonth),
        zodiacSign = zodiacSignOf(birth.monthValue, birth.dayOfMonth),
        zodiacEmoji = zodiacEmojiOf(birth.monthValue, birth.dayOfMonth),
        chineseZodiac = chineseZodiacOf(birth.year),
        birthStone = birthStoneOf(birth.monthValue),
        bornMonthName = monthNameCn(birth.monthValue),
        birthdaysPassed = period.years,
        nextBirthdayInDays = nextBirthdayInDays,
        nextBirthdayAge = nextBirthdayAge,
        nextBirthdayWeekday = weekdayCn(nextBirthday.dayOfWeek),
        lifeProgress = progress,
        nextMilestone = nextMilestone,
        daysToMilestone = nextMilestone - days,
        heartbeats = heartbeats,
        breaths = breaths,
        sleepDays = sleepDays,
        moonOrbits = moonOrbits,
    )
}

/**
 * 求 [birth] 在 [today] 之后（含判断当天已过）的下一个生日。
 *
 * 2 月 29 日出生的用户，在非闰年会落到 2 月 28 日 —— java.time 的 withYear
 * 会自动把 2/29 收敛到当年有效日期，这里沿用该行为并在界面上特别说明。
 */
private fun nextBirthdayOf(birth: LocalDate, today: LocalDate): LocalDate {
    val thisYear = birth.withYear(today.year)
    return if (thisYear.isAfter(today)) thisYear else birth.withYear(today.year + 1)
}

/** 把 (年, 月, 日) 安全地组合成日期，非法日自动收敛到当月最后一天（如 2 月 30 日 → 2 月 28/29 日） */
fun safeDate(year: Int, month: Int, day: Int): LocalDate {
    val maxDay = YearMonth.of(year, month).lengthOfMonth()
    return LocalDate.of(year, month, day.coerceIn(1, maxDay))
}

/** 某年某月有多少天 */
fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()

fun weekdayCn(dow: DayOfWeek): String = when (dow) {
    DayOfWeek.MONDAY -> "星期一"
    DayOfWeek.TUESDAY -> "星期二"
    DayOfWeek.WEDNESDAY -> "星期三"
    DayOfWeek.THURSDAY -> "星期四"
    DayOfWeek.FRIDAY -> "星期五"
    DayOfWeek.SATURDAY -> "星期六"
    DayOfWeek.SUNDAY -> "星期日"
}

fun monthNameCn(month: Int): String = listOf(
    "一月", "二月", "三月", "四月", "五月", "六月",
    "七月", "八月", "九月", "十月", "十一月", "十二月"
)[month - 1]

private fun seasonOf(month: Int, day: Int): String = when (month) {
    3, 4, 5 -> "春天"
    6, 7, 8 -> "夏天"
    9, 10, 11 -> "秋天"
    12 -> "冬天"
    1 -> "冬天"
    2 -> if (day <= 3) "冬天" else "春天"
    else -> "春天"
}

// 星座：按公历日期区间划分（区间取常见的通行版本）
fun zodiacSignOf(month: Int, day: Int): String {
    val md = month * 100 + day
    return when {
        md in 321..419 -> "白羊座"
        md in 420..520 -> "金牛座"
        md in 521..621 -> "双子座"
        md in 622..722 -> "巨蟹座"
        md in 723..822 -> "狮子座"
        md in 823..922 -> "处女座"
        md in 923..1023 -> "天秤座"
        md in 1024..1122 -> "天蝎座"
        md in 1123..1221 -> "射手座"
        md >= 1222 || md <= 119 -> "摩羯座"
        else -> "水瓶座" // 120..218
    }
}

fun zodiacEmojiOf(month: Int, day: Int): String {
    val md = month * 100 + day
    return when {
        md in 321..419 -> "♈"
        md in 420..520 -> "♉"
        md in 521..621 -> "♊"
        md in 622..722 -> "♋"
        md in 723..822 -> "♌"
        md in 823..922 -> "♍"
        md in 923..1023 -> "♎"
        md in 1024..1122 -> "♏"
        md in 1123..1221 -> "♐"
        md >= 1222 || md <= 119 -> "♑"
        else -> "♒"
    }
}

// 生肖：按公历年份近似（未按农历春节精确切分，界面上会注明）
fun chineseZodiacOf(year: Int): String {
    val names = listOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")
    return names[Math.floorMod(year - 4, 12)]
}

private fun birthStoneOf(month: Int): String = listOf(
    "石榴石", "紫水晶", "海蓝宝石", "钻石", "祖母绿", "月光石",
    "红宝石", "橄榄石", "蓝宝石", "欧泊", "托帕石", "绿松石"
)[month - 1]

/** 把秒数转成「1,234」这种带千分位的字符串 */
fun Long.grouped(): String {
    val s = this.toString()
    val neg = s.startsWith("-")
    val digits = if (neg) s.substring(1) else s
    val sb = StringBuilder()
    for ((i, c) in digits.withIndex()) {
        if (i > 0 && (digits.length - i) % 3 == 0) sb.append(',')
        sb.append(c)
    }
    return if (neg) "-$sb" else sb.toString()
}
