package com.m57.hermescontrol.ui.chat.tool

/**
 * UI-only Persian display names for canonical tool identifiers.
 *
 * Canonical tool names in chat history, RPC payloads, and [ToolCatalog] keys
 * remain unchanged; translation happens strictly at render time when the active
 * locale is Persian (`fa`).
 */
internal object ToolNameLocalizer {
    private val persianNames: Map<String, String> =
        mapOf(
            "browser_back" to "بازگشت مرورگر",
            "browser_cdp" to "کنترل مرورگر",
            "browser_click" to "کلیک در مرورگر",
            "browser_console" to "کنسول مرورگر",
            "browser_dialog" to "پنجره مرورگر",
            "browser_fill" to "پر کردن فرم",
            "browser_get_images" to "دریافت تصاویر صفحه",
            "browser_navigate" to "باز کردن صفحه وب",
            "browser_press" to "فشردن کلید در مرورگر",
            "browser_scroll" to "اسکرول مرورگر",
            "browser_snapshot" to "اسکرین‌شات مرورگر",
            "browser_type" to "تایپ در مرورگر",
            "browser_vision" to "تحلیل تصویر مرورگر",
            "clarify" to "پرسش توضیحی",
            "computer_use" to "کنترل رایانه",
            "cronjob" to "زمان‌بندی کار",
            "cronjob_manage" to "مدیریت زمان‌بندی",
            "delegate_task" to "واگذاری کار",
            "edit_file" to "ویرایش فایل",
            "execute_code" to "اجرای کد",
            "fact_feedback" to "بازخورد دانش",
            "fact_store" to "ذخیره دانش",
            "image_generate" to "تولید تصویر",
            "memory" to "حافظه",
            "patch" to "اعمال تغییرات فایل",
            "process" to "فرایند",
            "process_manage" to "مدیریت فرایند",
            "project_create" to "ایجاد پروژه",
            "project_list" to "فهرست پروژه‌ها",
            "project_switch" to "تغییر پروژه",
            "read_file" to "خواندن فایل",
            "read_terminal" to "خواندن ترمینال",
            "search_files" to "جستجوی فایل‌ها",
            "send_message" to "ارسال پیام",
            "session_search" to "جستجوی نشست‌ها",
            "skill_manage" to "مدیریت مهارت",
            "skill_view" to "مشاهده مهارت",
            "skills_list" to "فهرست مهارت‌ها",
            "terminal" to "ترمینال",
            "text_to_speech" to "تبدیل متن به گفتار",
            "todo" to "فهرست کارها",
            "todo_list" to "فهرست کارها",
            "tool_call" to "فراخوانی ابزار",
            "tool_describe" to "توضیح ابزار",
            "tool_search" to "جستجوی ابزار",
            "video_generate" to "تولید ویدیو",
            "vision_analyze" to "تحلیل تصویر",
            "web_extract" to "استخراج متن وب",
            "web_search" to "جستجوی وب",
            "write_file" to "نوشتن فایل",
            "x_search" to "جستجو در ایکس",
        )

    fun isPersian(language: String?): Boolean = language.equals("fa", ignoreCase = true)

    fun hasPersianTranslation(toolName: String): Boolean = toolName.lowercase() in persianNames

    fun displayName(
        toolName: String,
        language: String?,
    ): String {
        if (!isPersian(language)) return toolName
        return persianNames[toolName.lowercase()] ?: toolName
    }
}
