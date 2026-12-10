package com.biliktv.util

/**
 * 手机号验证码登录的纯函数校验/格式化工具，便于单元测试且不依赖 Android 环境。
 */
object SmsLoginValidator {

    const val PHONE_LENGTH = 11
    const val CODE_LENGTH = 6

    private val PHONE_PATTERN = Regex("^1[3-9]\\d{9}$")
    private val CODE_PATTERN = Regex("^\\d{6}$")

    fun normalizePhone(raw: String): String =
        raw.filter { it.isDigit() }.take(PHONE_LENGTH)

    fun normalizeCode(raw: String): String =
        raw.filter { it.isDigit() }.take(CODE_LENGTH)

    fun isValidPhone(phone: String): Boolean = PHONE_PATTERN.matches(phone)

    fun isValidCode(code: String): Boolean = CODE_PATTERN.matches(code)

    /** 138 0013 8000 形式，便于大屏阅读 */
    fun formatPhoneDisplay(phone: String): String {
        val digits = normalizePhone(phone)
        if (digits.isEmpty()) return ""
        val sb = StringBuilder(digits.length + 2)
        digits.forEachIndexed { index, ch ->
            if (index == 3 || index == 7) sb.append(' ')
            sb.append(ch)
        }
        return sb.toString()
    }

    /** 138****8000，用于提示文案脱敏 */
    fun maskPhone(phone: String): String {
        val digits = normalizePhone(phone)
        return if (digits.length == PHONE_LENGTH) {
            "${digits.take(3)}****${digits.takeLast(4)}"
        } else {
            digits
        }
    }

    fun formatCodeDisplay(code: String): String =
        normalizeCode(code).chunked(3).joinToString(" ")
}
