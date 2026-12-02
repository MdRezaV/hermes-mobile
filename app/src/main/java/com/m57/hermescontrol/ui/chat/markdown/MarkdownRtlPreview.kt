package com.m57.hermescontrol.ui.chat.markdown

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.m57.hermescontrol.theme.HermesControlTheme
import com.m57.hermescontrol.ui.chat.MarkdownText

private val PERSIAN_SAMPLE_MARKDOWN =
    """
    ## گزارش وضعیت سرویس‌ها

    این سرویس با `Hermes Gateway` متصل است و به‌صورت خودکار راست‌به‌چپ نمایش داده می‌شود.

    | شناسه | نام سرویس | Status | مصرف |
    |:---:|---|---:|---|
    | 101 | درگاه اصلی | OK | ۲۴٪ |
    | 102 | موتور حافظه | Active | ۱۲٪ |
    | 103 | زمان‌بند کرون | Idle | ۳٪ |

    - بررسی سلامت سرور و **گواهی TLS**
    - همگام‌سازی خودکار نشست‌ها با `WebSocket`

    1. مرحله اول: اتصال به سرور
    2. مرحله دوم: دریافت داده‌ها

    > نکته: در محیط فارسی، تمام تیترها و ستون‌های جدول به درستی تراز می‌شوند.

    ```kotlin
    fun greet(name: String): String = "Salam ${'$'}name"
    ```
    """.trimIndent()

private val MIXED_LOCALE_ENGLISH_BLOCK =
    """
    | ID | Service | State |
    |---|---|---|
    | 1 | gateway | running |
    | 2 | memory | ready |

    - Check `API` health endpoint
    - Verify `TLS` certificate

    ```kotlin
    val ok = true
    ```
    """.trimIndent()

@Preview(name = "Persian auto-RTL in English UI", widthDp = 380, heightDp = 760, locale = "en")
@Composable
private fun PersianAutoRtlInEnglishUiPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        HermesControlTheme {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    MarkdownText(
                        text = PERSIAN_SAMPLE_MARKDOWN,
                        textColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Preview(name = "Persian locale full RTL", widthDp = 380, heightDp = 960, locale = "fa")
@Composable
private fun PersianLocaleFullRtlPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        HermesControlTheme {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    MarkdownText(
                        text = PERSIAN_SAMPLE_MARKDOWN + "\n\n" + MIXED_LOCALE_ENGLISH_BLOCK,
                        textColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
