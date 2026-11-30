package com.lifedays.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lifedays.logic.LifeStats
import com.lifedays.logic.Teasing
import com.lifedays.logic.computeLifeStats
import com.lifedays.logic.daysInMonth
import com.lifedays.logic.grouped
import java.time.Duration
import java.time.LocalDate

private const val MIN_YEAR = 1900
private const val FUTURE_YEARS = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: LifeViewModel = viewModel()) {

    // 静态统计只依赖「选中日期」和「当天」—— 每天才重算一次，不会因秒表而整页重组
    val stats = remember(vm.selected, vm.todayAnchor) {
        computeLifeStats(vm.selected, vm.todayAnchor)
    }

    val scroll = rememberScrollState()
    val background = Brush.verticalGradient(
        0.00f to MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.70f),
        0.40f to MaterialTheme.colorScheme.background,
        1.00f to MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "岁月",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Text(
                                text = "算一算你已经走了多远",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
        ) { insets ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(insets)
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                HeroCard(stats, vm)

                if (!stats.isFuture && !vm.needsIntro) {
                    LifeProgressCard(stats)
                }

                PickerCard(vm)
                ActionRow(stats, vm)

                if (vm.needsIntro) {
                    IntroHintCard()
                } else if (stats.isFuture) {
                    SectionTitle("关于这个未来的日子")
                    InfoGrid(futureItems(stats))
                } else {
                    SectionTitle("你的人生档案")
                    InfoGrid(archiveItems(stats))

                    SectionTitle("换个角度看")
                    InfoGrid(funItems(stats))

                    SpecialNote(stats)
                }

                Text(
                    text = "仅按公历计算，生肖未按农历春节精确切分，趣味数据为粗略估算。",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    lineHeight = 16.sp,
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ══════════════════════════════════════════════════════════ 头部主卡

@Composable
private fun HeroCard(stats: LifeStats, vm: LifeViewModel) {
    val seed = Teasing.seedOf(stats.birth.year, stats.birth.monthValue, stats.birth.dayOfMonth)

    val gradient = when {
        vm.needsIntro -> Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.82f),
            )
        )
        stats.isFuture -> Brush.linearGradient(
            listOf(
                Color(0xFFE4572E),
                Color(0xFFF08A3C),
            )
        )
        else -> Brush.linearGradient(
            listOf(
                Color(0xFF6C4CE0),
                Color(0xFF8B5CF6),
                Color(0xFFE4572E),
            )
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
    ) {
        Box(modifier = Modifier.background(gradient)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when {
                    vm.needsIntro -> IntroContent()
                    stats.isFuture -> FutureContent(stats, seed)
                    else -> PastContent(stats, vm, seed)
                }
            }
        }
    }
}

@Composable
private fun IntroContent() {
    Text(text = "🎂", fontSize = 42.sp)
    Spacer(Modifier.height(10.dp))
    Text(
        text = "上下滑动滚轮，选一个日子",
        color = Color.White,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "那应该是你来到这个世界的那一天",
        color = Color.White.copy(alpha = 0.88f),
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(14.dp))
    Text(
        text = "滚轮已经停在今天，往回滚就是你的过去",
        color = Color.White.copy(alpha = 0.72f),
        fontSize = 11.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun FutureContent(stats: LifeStats, seed: Int) {
    Text(text = "⏳", fontSize = 38.sp)
    Spacer(Modifier.height(8.dp))
    Text(
        text = Teasing.futureHeadline(stats.daysAhead),
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 14.sp,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = stats.daysAhead.grouped(),
        color = Color.White,
        fontSize = 54.sp,
        fontWeight = FontWeight.Black,
        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
    )
    Text(
        text = "天",
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 15.sp,
    )
    Spacer(Modifier.height(14.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = Teasing.future(stats.daysAhead, seed),
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PastContent(stats: LifeStats, vm: LifeViewModel, seed: Int) {
    val headline = when {
        stats.isBirthdayToday -> Teasing.isBirthdayToday(stats.ageYears, seed)
        stats.totalDays == 0L -> "欢迎来到这个世界"
        else -> "你已经来到这个世界"
    }

    Text(text = if (stats.isBirthdayToday) "🎉" else "🌏", fontSize = 34.sp)
    Spacer(Modifier.height(8.dp))
    Text(
        text = headline,
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(2.dp))
    Text(
        text = stats.totalDays.grouped(),
        color = Color.White,
        fontSize = 56.sp,
        fontWeight = FontWeight.Black,
        style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
    )
    Text(
        text = "天",
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 15.sp,
    )

    Spacer(Modifier.height(12.dp))
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 16.dp, vertical = 7.dp),
    ) {
        Text(
            text = if (stats.totalDays == 0L) {
                "今天刚出生"
            } else {
                "≈ ${stats.ageYears} 岁 ${stats.ageMonths} 个月 ${stats.ageDays} 天"
            },
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }

    Spacer(Modifier.height(16.dp))
    LiveClockRow(vm, stats.birth)
}

/**
 * 实时跳动的秒表。
 *
 * 刻意做成独立的小组件：只有它会读取每秒变化的状态，因此整页其余部分
 * 不会跟着每秒重组一次。
 */
@Composable
private fun LiveClockRow(vm: LifeViewModel, birth: LocalDate) {
    val now = vm.now // ← 只有这里订阅秒级状态
    val seconds = remember(now, birth) {
        Duration.between(birth.atStartOfDay(), now).seconds.coerceAtLeast(0L)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "此时，你已存活",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 11.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${seconds.grouped()} 秒",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
        )
    }
}

// ══════════════════════════════════════════════════════════ 生命进度

@Composable
private fun LifeProgressCard(stats: LifeStats) {
    val percent = (stats.lifeProgress * 100).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "生命进度 · 以 80 岁为刻度",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$percent%",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { stats.lifeProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (stats.totalDays < 365L * 80) {
                    "按这个刻度，你大约还有 ${((365.2425 * 80 - stats.totalDays).toLong()).coerceAtLeast(0).grouped()} 天"
                } else {
                    "已经超过 80 岁刻度，往后的每一天都是赚到的"
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ══════════════════════════════════════════════════════════ 滚轮区

@Composable
private fun PickerCard(vm: LifeViewModel) {
    val currentYear = vm.today.year
    val yearCount = (currentYear + FUTURE_YEARS) - MIN_YEAR + 1
    val dayCount = daysInMonth(vm.selected.year, vm.selected.monthValue)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {

            Row(Modifier.fillMaxWidth()) {
                WheelLabel("年", Modifier.weight(1.25f))
                WheelLabel("月", Modifier.weight(0.85f))
                WheelLabel("日", Modifier.weight(0.85f))
            }
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WheelPicker(
                    itemCount = yearCount,
                    selectedIndex = vm.selected.year - MIN_YEAR,
                    onSelected = { vm.onYearPicked(MIN_YEAR + it) },
                    label = { "${MIN_YEAR + it}" },
                    modifier = Modifier.weight(1.25f),
                )
                WheelPicker(
                    itemCount = 12,
                    selectedIndex = vm.selected.monthValue - 1,
                    onSelected = { vm.onMonthPicked(it + 1) },
                    label = { "${it + 1}" },
                    modifier = Modifier.weight(0.85f),
                )
                WheelPicker(
                    itemCount = dayCount,
                    selectedIndex = vm.selected.dayOfMonth - 1,
                    onSelected = { vm.onDayPicked(it + 1) },
                    label = { "${it + 1}" },
                    modifier = Modifier.weight(0.85f),
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "当前选择：${vm.selected.year} 年 ${vm.selected.monthValue} 月 ${vm.selected.dayOfMonth} 日",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WheelLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        textAlign = TextAlign.Center,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// ══════════════════════════════════════════════════════════ 操作行

@Composable
private fun ActionRow(stats: LifeStats, vm: LifeViewModel) {
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = { vm.resetToToday() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text("回到今天", fontSize = 14.sp)
        }

        Button(
            onClick = { vm.saveBirthday() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1.35f),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (vm.isCurrentSaved) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
        ) {
            Text(
                text = if (vm.isCurrentSaved) "✓ 已设为我的生日" else "设为我的生日",
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        OutlinedButton(
            onClick = { context.startActivity(Intent.createChooser(shareIntent(stats), "分享")) },
            shape = RoundedCornerShape(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
        ) {
            Text("分享", fontSize = 14.sp)
        }
    }
}

private fun shareIntent(stats: LifeStats): Intent {
    val text = if (stats.isFuture) {
        "还有 ${stats.daysAhead.grouped()} 天，ta 才来到这个世界。\n—— 来自「岁月」"
    } else {
        buildString {
            appendLine("我已经来到这个世界 ${stats.totalDays.grouped()} 天了！")
            appendLine("≈ ${stats.ageYears} 岁 ${stats.ageMonths} 个月 ${stats.ageDays} 天")
            appendLine("折合 ${stats.totalWeeks.grouped()} 周 / ${stats.totalHours.grouped()} 小时")
            appendLine("距离下一个生日还有 ${stats.nextBirthdayInDays} 天")
            append("—— 来自「岁月」")
        }
    }
    return Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
}

// ══════════════════════════════════════════════════════════ 信息网格

@Composable
private fun IntroHintCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "选好日子之后，你会看到",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            listOf(
                "你来到这个世界多少天，精确到秒在跳",
                "精确年龄：X 岁 Y 个月 Z 天",
                "出生那天是星期几、什么星座、属什么",
                "下一次生日还有多少天、下一个千天里程碑",
                "以 80 岁为刻度的生命进度条",
                "心跳、呼吸、睡眠时长的趣味估算",
            ).forEach { line ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "·",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = line,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun archiveItems(s: LifeStats): List<Pair<String, String>> = buildList {
    add("精确年龄" to "${s.ageYears} 岁 ${s.ageMonths} 个月 ${s.ageDays} 天")
    add("总周数" to "${s.totalWeeks.grouped()} 周")
    add("总月数" to "${s.totalMonths.grouped()} 个月")
    add("总小时" to "${s.totalHours.grouped()} 小时")
    add("出生那天" to s.weekday)
    add("当年第几天" to "第 ${s.dayOfYear} 天")
    add("星座" to "${s.zodiacEmoji} ${s.zodiacSign}")
    add("生肖" to "属${s.chineseZodiac}")
    add("诞生石" to s.birthStone)
    add("出生季节" to s.season)
    add("已过生日" to "${s.birthdaysPassed} 次")
    add("生日" to if (s.isBirthdayToday) "就是今天 🎂" else "还有 ${s.nextBirthdayInDays} 天")
    add("下次生日将满" to "${s.nextBirthdayAge} 岁")
    add("出生年" to if (s.isLeapBirthYear) "闰年（${s.daysInBirthYear} 天）" else "平年（${s.daysInBirthYear} 天）")
    add("下一个千天" to "${s.nextMilestone.grouped()} 天")
    add("距千天还差" to "${s.daysToMilestone} 天")
}

private fun funItems(s: LifeStats): List<Pair<String, String>> = listOf(
    "心跳约" to "${s.heartbeats.grouped()} 次",
    "呼吸约" to "${s.breaths.grouped()} 次",
    "睡觉约" to "${s.sleepDays.grouped()} 天",
    "月亮绕地球" to "约 ${s.moonOrbits.grouped()} 圈",
)

private fun futureItems(s: LifeStats): List<Pair<String, String>> = listOf(
    "距离这一天" to "${s.daysAhead.grouped()} 天",
    "约合" to "${(s.daysAhead / 7).grouped()} 周",
    "那天是" to s.weekday,
    "那天的星座" to "${s.zodiacEmoji} ${s.zodiacSign}",
    "那天在" to s.season,
    "那天属" to "${s.chineseZodiac}年",
)

@Composable
private fun SectionTitle(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 15.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun InfoGrid(items: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { (label, value) ->
                    InfoTile(label, value, Modifier.weight(1f))
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp,
            )
        }
    }
}

// ══════════════════════════════════════════════════════════ 特别提示

@Composable
private fun SpecialNote(stats: LifeStats) {
    val seed = Teasing.seedOf(stats.birth.dayOfMonth, stats.birth.monthValue, stats.totalDays.toInt())

    val note: String? = when {
        stats.isLeapDayBirth -> Teasing.leapDay(seed)
        else -> Teasing.ancient(stats.totalDays, seed)
    }

    if (note == null) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "💡", fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = note,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// ══════════════════════════════════════════════════════════ 小工具
