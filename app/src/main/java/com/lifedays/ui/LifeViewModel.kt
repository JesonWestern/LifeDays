package com.lifedays.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lifedays.data.BirthdayStore
import com.lifedays.logic.safeDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 页面唯一状态源。
 *
 * 维护两套时间状态：
 * - [now]        每秒跳动，只被「实时秒表」那一个小组件读取，避免整页每秒重组；
 * - [todayAnchor] 仅在跨天时更新，所有静态统计（天数、年龄、周数……）都以它为基准，
 *                 于是这些卡片一天只重算一次。
 *
 * 滚轮的三个维度最终都收敛到同一个 [selected]，所以「2 月 30 日」这类非法组合
 * 天然被 [safeDate] 收敛掉，不存在需要跨滚轮协调的中间状态。
 */
class LifeViewModel(app: Application) : AndroidViewModel(app) {

    private val store = BirthdayStore(app)

    /** 当前滚轮选中的日期 */
    var selected by mutableStateOf(LocalDate.now())
        private set

    /** 秒级跳动的当前时刻 */
    var now by mutableStateOf(LocalDateTime.now())
        private set

    /** 静态统计的时间基准，跨天才更新 */
    var todayAnchor by mutableStateOf(LocalDateTime.now())
        private set

    /** 已保存的生日，null 表示还没设置过 */
    var savedBirthday by mutableStateOf<LocalDate?>(null)
        private set

    /** 用户是否动过滚轮 */
    var hasInteracted by mutableStateOf(false)
        private set

    /** 存档是否已读取完毕（避免启动瞬间闪一下引导文案） */
    var restoreDone by mutableStateOf(false)
        private set

    val today: LocalDate get() = todayAnchor.toLocalDate()

    /** 当前选中日期是否就是已保存的生日 */
    val isCurrentSaved: Boolean get() = savedBirthday == selected

    /** 是否该显示「还没选生日」的引导 */
    val needsIntro: Boolean get() = restoreDone && savedBirthday == null && !hasInteracted

    init {
        // 恢复存档，独立于秒表，避免 IO 阻塞首帧
        viewModelScope.launch {
            val saved = store.load()
            if (saved != null) {
                selected = saved
                savedBirthday = saved
                hasInteracted = true
            }
            restoreDone = true
        }
        // 秒表：对齐到整秒，让显示的秒数每秒准时跳
        viewModelScope.launch {
            while (true) {
                val ms = System.currentTimeMillis()
                val t = LocalDateTime.now()
                now = t
                if (t.toLocalDate() != todayAnchor.toLocalDate()) todayAnchor = t
                delay(1000L - ms % 1000L + 5L)
            }
        }
    }

    // ------------------------------------------------------------ 滚轮回调

    fun onYearPicked(year: Int) {
        if (year == selected.year) return
        selected = safeDate(year, selected.monthValue, selected.dayOfMonth)
        hasInteracted = true
    }

    fun onMonthPicked(month: Int) {
        if (month == selected.monthValue) return
        selected = safeDate(selected.year, month, selected.dayOfMonth)
        hasInteracted = true
    }

    fun onDayPicked(day: Int) {
        if (day == selected.dayOfMonth) return
        selected = safeDate(selected.year, selected.monthValue, day)
        hasInteracted = true
    }

    // ------------------------------------------------------------ 快捷操作

    fun resetToToday() {
        selected = LocalDate.now()
        hasInteracted = true
    }

    fun saveBirthday() {
        val value = selected
        viewModelScope.launch {
            store.save(value)
            savedBirthday = value
        }
    }
}
