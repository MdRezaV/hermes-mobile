package com.m57.hermescontrol.ui.chat.tool

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolNameLocalizerTest {
    @Test
    fun displayName_translatesKnownToolsInPersianOnly() {
        assertEquals("ترمینال", ToolNameLocalizer.displayName("terminal", "fa"))
        assertEquals("ترمینال", ToolNameLocalizer.displayName("TERMINAL", "FA"))
        assertEquals("جستجوی وب", ToolNameLocalizer.displayName("web_search", "fa"))
        assertEquals("خواندن فایل", ToolNameLocalizer.displayName("read_file", "fa"))
    }

    @Test
    fun displayName_keepsCanonicalNameInNonPersianLocales() {
        assertEquals("terminal", ToolNameLocalizer.displayName("terminal", "en"))
        assertEquals("web_search", ToolNameLocalizer.displayName("web_search", "ar"))
        assertEquals("read_file", ToolNameLocalizer.displayName("read_file", ""))
        assertEquals("read_file", ToolNameLocalizer.displayName("read_file", null))
    }

    @Test
    fun displayName_fallsBackToOriginalNameForUnknownOrMcpTools() {
        assertEquals("mcp_custom_tool", ToolNameLocalizer.displayName("mcp_custom_tool", "fa"))
        assertEquals("unknown_tool", ToolNameLocalizer.displayName("unknown_tool", "fa"))
    }

    @Test
    fun persianTranslationsCoverEveryCatalogTool() {
        ToolCatalog.entries.keys.forEach { toolName ->
            assertTrue(
                "Missing Persian translation for $toolName",
                ToolNameLocalizer.hasPersianTranslation(toolName),
            )
        }
    }
}
