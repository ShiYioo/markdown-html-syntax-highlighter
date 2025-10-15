package org.shiyi.markdownhtmlsyntax

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.util.elementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownFile

/**
 * Annotator for highlighting HTML syntax in Markdown files (outside of code blocks)
 */
class MarkdownHtmlSyntaxHighlighter : Annotator {

    companion object {
        // Regex patterns for HTML elements
        private val HTML_TAG_PATTERN = Regex(
            "</?([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?>|<([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?/>"
        )
        private val HTML_TAG_NAME_PATTERN = Regex("</?([a-zA-Z][a-zA-Z0-9]*)")
        private val HTML_ATTRIBUTE_PATTERN = Regex("([a-zA-Z][a-zA-Z0-9-]*)\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)")
        private val HTML_COMMENT_PATTERN = Regex("<!--[\\s\\S]*?-->")
    }

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        // Only process elements in Markdown files
        if (element.containingFile !is MarkdownFile) {
            return
        }

        // Skip code blocks and code fences
        if (isInCodeBlock(element)) {
            return
        }

        val text = element.text
        if (text.isNullOrBlank()) {
            return
        }

        // Only process if the text actually contains HTML tags or comments
        if (!text.contains("<")) {
            return
        }

        // Check if this text actually contains HTML patterns
        if (!HTML_TAG_PATTERN.containsMatchIn(text) && !HTML_COMMENT_PATTERN.containsMatchIn(text)) {
            return
        }

        val elementStartOffset = element.textRange.startOffset

        // Highlight HTML comments
        highlightHtmlComments(text, elementStartOffset, holder)

        // Highlight HTML tags
        highlightHtmlTags(text, elementStartOffset, holder)
    }

    private fun isInCodeBlock(element: PsiElement): Boolean {
        var current: PsiElement? = element
        while (current != null) {
            val elementType = current.elementType
            // Check if we're inside a code fence or code block
            if (elementType == MarkdownElementTypes.CODE_FENCE ||
                elementType == MarkdownElementTypes.CODE_BLOCK ||
                elementType == MarkdownElementTypes.CODE_SPAN) {
                return true
            }
            current = current.parent
        }
        return false
    }

    private fun highlightHtmlComments(text: String, baseOffset: Int, holder: AnnotationHolder) {
        HTML_COMMENT_PATTERN.findAll(text).forEach { matchResult ->
            val start = baseOffset + matchResult.range.first
            val end = baseOffset + matchResult.range.last + 1
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(start, end))
                .textAttributes(DefaultLanguageHighlighterColors.BLOCK_COMMENT)
                .create()
        }
    }

    private fun highlightHtmlTags(text: String, baseOffset: Int, holder: AnnotationHolder) {
        HTML_TAG_PATTERN.findAll(text).forEach { matchResult ->
            val tagStart = baseOffset + matchResult.range.first
            val tagEnd = baseOffset + matchResult.range.last + 1
            val tagText = text.substring(matchResult.range.first, matchResult.range.last + 1)

            // Highlight opening/closing brackets
            highlightBrackets(tagText, tagStart, holder)

            // Highlight tag name
            highlightTagName(tagText, tagStart, holder)

            // Highlight attributes
            highlightAttributes(tagText, tagStart, holder)
        }
    }

    private fun highlightBrackets(tagText: String, tagStart: Int, holder: AnnotationHolder) {
        // Opening bracket
        if (tagText.startsWith("<")) {
            val end = if (tagText.length > 1 && tagText[1] == '/') 2 else 1
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(tagStart, tagStart + end))
                .textAttributes(DefaultLanguageHighlighterColors.BRACKETS)
                .create()
        }

        // Closing bracket
        if (tagText.endsWith(">")) {
            val start = if (tagText.length > 1 && tagText[tagText.length - 2] == '/')
                tagText.length - 2 else tagText.length - 1
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(tagStart + start, tagStart + tagText.length))
                .textAttributes(DefaultLanguageHighlighterColors.BRACKETS)
                .create()
        }
    }

    private fun highlightTagName(tagText: String, tagStart: Int, holder: AnnotationHolder) {
        HTML_TAG_NAME_PATTERN.find(tagText)?.let { matchResult ->
            val nameStart = tagStart + matchResult.groups[1]!!.range.first
            val nameEnd = tagStart + matchResult.groups[1]!!.range.last + 1
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(nameStart, nameEnd))
                .textAttributes(DefaultLanguageHighlighterColors.KEYWORD)
                .create()
        }
    }

    private fun highlightAttributes(tagText: String, tagStart: Int, holder: AnnotationHolder) {
        HTML_ATTRIBUTE_PATTERN.findAll(tagText).forEach { matchResult ->
            // Highlight attribute name
            val attrNameStart = tagStart + matchResult.groups[1]!!.range.first
            val attrNameEnd = tagStart + matchResult.groups[1]!!.range.last + 1
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(attrNameStart, attrNameEnd))
                .textAttributes(DefaultLanguageHighlighterColors.INSTANCE_FIELD)
                .create()

            // Highlight attribute value
            matchResult.groups[2]?.let { valueGroup ->
                val attrValueStart = tagStart + valueGroup.range.first
                val attrValueEnd = tagStart + valueGroup.range.last + 1
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .range(TextRange(attrValueStart, attrValueEnd))
                    .textAttributes(DefaultLanguageHighlighterColors.STRING)
                    .create()
            }
        }
    }
}
