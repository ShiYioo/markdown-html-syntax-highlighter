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
import java.util.regex.Pattern

/**
 * Annotator for highlighting HTML syntax in Markdown files (outside of code blocks)
 */
class MarkdownHtmlSyntaxHighlighter : Annotator {

    companion object {
        // Regex patterns for HTML elements
        private val HTML_TAG_PATTERN = Pattern.compile(
            "</?([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?>|<([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?/>"
        )
        private val HTML_TAG_NAME_PATTERN = Pattern.compile("</?([a-zA-Z][a-zA-Z0-9]*)")
        private val HTML_ATTRIBUTE_PATTERN = Pattern.compile("([a-zA-Z][a-zA-Z0-9-]*)\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)")
        private val HTML_COMMENT_PATTERN = Pattern.compile("<!--[\\s\\S]*?-->")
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
        val matcher = HTML_COMMENT_PATTERN.matcher(text)
        while (matcher.find()) {
            val start = baseOffset + matcher.start()
            val end = baseOffset + matcher.end()
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(start, end))
                .textAttributes(DefaultLanguageHighlighterColors.BLOCK_COMMENT)
                .create()
        }
    }

    private fun highlightHtmlTags(text: String, baseOffset: Int, holder: AnnotationHolder) {
        val matcher = HTML_TAG_PATTERN.matcher(text)
        while (matcher.find()) {
            val tagStart = baseOffset + matcher.start()
            val tagEnd = baseOffset + matcher.end()
            val tagText = text.substring(matcher.start(), matcher.end())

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
        val matcher = HTML_TAG_NAME_PATTERN.matcher(tagText)
        if (matcher.find()) {
            val nameStart = tagStart + matcher.start(1)
            val nameEnd = tagStart + matcher.end(1)
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(nameStart, nameEnd))
                .textAttributes(DefaultLanguageHighlighterColors.KEYWORD)
                .create()
        }
    }

    private fun highlightAttributes(tagText: String, tagStart: Int, holder: AnnotationHolder) {
        val matcher = HTML_ATTRIBUTE_PATTERN.matcher(tagText)
        while (matcher.find()) {
            // Highlight attribute name
            val attrNameStart = tagStart + matcher.start(1)
            val attrNameEnd = tagStart + matcher.end(1)
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(TextRange(attrNameStart, attrNameEnd))
                .textAttributes(DefaultLanguageHighlighterColors.INSTANCE_FIELD)
                .create()

            // Highlight attribute value
            if (matcher.groupCount() >= 2 && matcher.group(2) != null) {
                val attrValueStart = tagStart + matcher.start(2)
                val attrValueEnd = tagStart + matcher.end(2)
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .range(TextRange(attrValueStart, attrValueEnd))
                    .textAttributes(DefaultLanguageHighlighterColors.STRING)
                    .create()
            }
        }
    }
}

