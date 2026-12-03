package com.m57.hermescontrol.ui.chat

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.m57.hermescontrol.theme.HermesControlTheme

private val readFilePayload =
    """
    {
      "args": {"path": "/repo/src/Main.kt", "offset": 1, "limit": 2},
      "result": {"content": "1|fun main() {\n2|    println(\"hi\")\n3|}"}
    }
    """.trimIndent()

private val writeFilePayload =
    """
    {
      "args": {"path": "/repo/src/Utils.kt"},
      "result": {
        "inline_diff": "--- a/Utils.kt\n+++ b/Utils.kt\n@@ -1,1 +1,1 @@\n-old\n+new"
      }
    }
    """.trimIndent()

@Preview(showBackground = true)
@Composable
private fun ToolBubbleExpandedPreview() {
    HermesControlTheme {
        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            ToolBubble(
                message =
                    ChatMessage(
                        role = MessageRole.TOOL,
                        content = readFilePayload,
                        toolName = "read_file",
                        toolStatus = ToolStatus.COMPLETED,
                    ),
                initiallyExpanded = true,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ToolBubbleCollapsedPreview() {
    HermesControlTheme {
        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            ToolBubble(
                message =
                    ChatMessage(
                        role = MessageRole.TOOL,
                        content = "opaque",
                        toolName = "terminal",
                        toolStatus = ToolStatus.FAILED,
                    ),
            )
            ToolBubble(
                message =
                    ChatMessage(
                        role = MessageRole.TOOL,
                        content = readFilePayload,
                        toolName = "read_file",
                        toolStatus = ToolStatus.COMPLETED,
                    ),
            )
            ToolBubble(
                message =
                    ChatMessage(
                        role = MessageRole.TOOL,
                        content = writeFilePayload,
                        toolName = "write_file",
                        toolStatus = ToolStatus.COMPLETED,
                    ),
            )
        }
    }
}
