package com.dayplan.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text as CommonmarkText
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val parser = remember { Parser.builder().build() }
    val document = remember(markdown) { parser.parse(markdown) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val children = mutableListOf<Node>()
        var child = document.firstChild
        while (child != null) {
            children.add(child)
            child = child.next
        }
        children.forEach { node ->
            RenderNode(node)
        }
    }
}

@Composable
private fun RenderNode(node: Node) {
    when (node) {
        is Heading -> {
            val style = when (node.level) {
                1 -> MaterialTheme.typography.headlineMedium
                2 -> MaterialTheme.typography.headlineSmall
                3 -> MaterialTheme.typography.titleLarge
                else -> MaterialTheme.typography.titleMedium
            }
            Text(
                text = extractText(node),
                style = style,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        is Paragraph -> {
            Text(
                text = buildAnnotatedString(node),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        is BulletList -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                var item = node.firstChild
                while (item != null) {
                    Row(modifier = Modifier.padding(start = 16.dp)) {
                        Text("\u2022 ", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = buildAnnotatedString(item),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    item = item.next
                }
            }
        }
        is OrderedList -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                var item = node.firstChild
                var index = node.markerStartNumber ?: 1
                while (item != null) {
                    Row(modifier = Modifier.padding(start = 16.dp)) {
                        Text("$index. ", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = buildAnnotatedString(item),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    item = item.next
                    index++
                }
            }
        }
        is FencedCodeBlock, is IndentedCodeBlock -> {
            val code = when (node) {
                is FencedCodeBlock -> node.literal
                is IndentedCodeBlock -> node.literal
                else -> ""
            }
            Text(
                text = code.trimEnd(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.small
                    )
                    .padding(12.dp)
            )
        }
        is BlockQuote -> {
            var child = node.firstChild
            while (child != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp)
                        .border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    RenderNode(child)
                }
                child = child.next
            }
        }
        is ThematicBreak -> {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
        else -> {
            // Fallback: render as plain text
            val text = extractText(node)
            if (text.isNotBlank()) {
                Text(text = text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun extractText(node: Node): String {
    val sb = StringBuilder()
    var child = node.firstChild
    while (child != null) {
        when (child) {
            is CommonmarkText -> sb.append(child.literal)
            is Code -> sb.append(child.literal)
            is SoftLineBreak -> sb.append("\n")
            is HardLineBreak -> sb.append("\n")
            else -> sb.append(extractText(child))
        }
        child = child.next
    }
    return sb.toString()
}

@Composable
private fun buildAnnotatedString(node: Node): AnnotatedString {
    return buildAnnotatedString {
        appendNodeContent(node)
    }
}

private fun AnnotatedString.Builder.appendNodeContent(node: Node) {
    var child = node.firstChild
    while (child != null) {
        // 捕获到不可变 val，避免闭包内对可变 var 智能转型失败
        val current = child
        when (current) {
            is CommonmarkText -> append(current.literal)
            is Code -> {
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) {
                    append(current.literal)
                }
            }
            is Emphasis -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendNodeContent(current)
                }
            }
            is StrongEmphasis -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendNodeContent(current)
                }
            }
            is Link -> {
                // 仅做视觉样式（蓝色下划线）；如需可点击链接应改用 LinkAnnotation
                withStyle(
                    SpanStyle(
                        color = androidx.compose.ui.graphics.Color(0xFF4285F4),
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    appendNodeContent(current)
                }
            }
            is SoftLineBreak -> append("\n")
            is HardLineBreak -> append("\n")
            else -> append(extractText(current))
        }
        child = child.next
    }
}
