package com.lifedays.logic

import kotlin.math.abs

/**
 * 各种场景下的调侃文案。
 *
 * 所有 pick 都基于 [seed] 做稳定选择 —— 同一个生日每次打开看到的句子一致，
 * 不会因为重组而闪烁跳变。
 */
object Teasing {

    // ---------------------------------------------------------------- 未来日期

    /** 选了一个还没到的日子 */
    fun future(daysAhead: Long, seed: Int): String {
        val pool = when {
            daysAhead <= 0L -> TODAY
            daysAhead == 1L -> listOf(
                "明天才出生？你这也太心急了。",
                "还有整整 1 天，先在你该待的地方再躺一会儿。",
                "提前一天报到，医生还没准备好产房呢。",
            )
            daysAhead <= 7L -> listOf(
                "预产期就在这周了，祝母子平安。",
                "还要再等几天，别着急，外面没你想的那么好玩。",
                "再熬几天，你妈比你还想早点卸货。",
            )
            daysAhead <= 40L -> listOf(
                "预产期都还没到，你催什么催。",
                "这日子还在襁褓里呢，你先把自己活明白。",
                "先别出生，外面的房价你还没了解清楚。",
            )
            daysAhead <= 300L -> listOf(
                "急什么，你连受精卵都还不是。",
                "这是明年的事，先把今年的班加完。",
                "你还有大半年时间慢慢想，别急着来受苦。",
            )
            daysAhead <= 365L * 3 -> listOf(
                "小朋友，先把作业写完再来算人生。",
                "你还没上幼儿园呢，学人家感慨什么时间。",
                "这么着急投胎，是想赶着上小学吗？",
            )
            daysAhead <= 365L * 10 -> listOf(
                "穿越者你好，请问未来世界有飞天汽车了吗？",
                "这一天还躺在日历的后半本里，慢慢等吧。",
                "提前 ${daysAhead / 365} 年报到，是不是有点太积极了？",
            )
            daysAhead <= 365L * 31 -> listOf(
                "你确定这是出生日期，不是退休计划？",
                "这么远的未来，我可能都换了好几代了。",
                "提前三十年来报到，属实是有点隆重了。",
            )
            else -> listOf(
                "恭喜，你将见证一个世纪。",
                "这个日期已经超出我的知识范围了。",
            )
        }
        return pool[Math.floorMod(seed, pool.size)]
    }

    /** 未来日期主卡的副标题 */
    fun futureHeadline(daysAhead: Long): String = when {
        daysAhead == 1L -> "距离这一天，还有"
        daysAhead <= 30L -> "还有这么多天，才轮到你"
        daysAhead <= 365L -> "再等这些天，你就出生了"
        else -> "这段人生还没开始，倒计时"
    }

    // ---------------------------------------------------------------- 过去日期

    /** 选了上百年前的日子，来一句「老前辈」致敬 */
    fun ancient(days: Long, seed: Int): String? {
        if (days < 365L * 100) return null
        val pool = listOf(
            "这位老前辈，冒昧问一句，您见过几个朝代了？",
            "一百多年的岁月，您本身就是一部近代史。",
            "活过一个世纪的人，说什么都对。",
            "您这岁数，连历史课本都得客气点。",
        )
        return pool[Math.floorMod(seed, pool.size)]
    }

    // ---------------------------------------------------------------- 特殊日期

    /** 生日就是今天 */
    fun isBirthdayToday(ageYears: Int, seed: Int): String {
        val pool = listOf(
            "生日快乐！今天你是全场唯一的主角。",
            "又长了一岁，蛋糕记得许愿。",
            "生日快乐，愿你被这个世界温柔以待。",
        )
        return pool[Math.floorMod(seed, pool.size)]
    }

    /** 出生当天（活了 0 天） */
    private val TODAY = listOf(
        "今天就出生？欢迎来到这个世界，第 0 天。",
        "刚落地就学会玩手机了，前途无量。",
        "你的人生刚刚读完第一行代码。",
    )

    /** 2 月 29 日出生 */
    fun leapDay(seed: Int): String {
        val pool = listOf(
            "2 月 29 日出生 —— 四年才轮到一个真生日，攒着一起过吧。",
            "闰日出生的孩子，你的生日比别人的稀有 4 倍。",
        )
        return pool[Math.floorMod(seed, pool.size)]
    }

    /** 滚动时的引导语 */
    val HINT_PICK = listOf(
        "上下滑动滚轮，选一个你来到这个世界的日子",
        "滑动年、月、日，找到属于你的那一天",
    )

    /** 从日期生成稳定种子 */
    fun seedOf(vararg values: Int): Int {
        var h = 17
        for (v in values) h = h * 31 + abs(v)
        return h
    }
}
