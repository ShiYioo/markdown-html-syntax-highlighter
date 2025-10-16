# Markdown HTML Syntax Highlighter

[English](#english) | [中文](#chinese)

---

## <a name="english"></a>English

### Overview

**Markdown HTML Syntax Highlighter** is an IntelliJ IDEA plugin that provides syntax highlighting for HTML code embedded in Markdown files (outside of code blocks). This plugin enhances the readability of Markdown files that contain inline HTML by applying proper color highlighting to HTML tags, attributes, and comments.

### Features

- ✨ **HTML Tag Highlighting**: Highlights HTML tag names with appropriate colors
- 🎨 **Attribute Highlighting**: Highlights HTML attributes and their values
- 💬 **Comment Highlighting**: Highlights HTML comments (`<!-- -->`)
- 🚫 **Smart Code Block Detection**: Automatically skips HTML inside code blocks and code fences to avoid false highlighting
- 🔧 **Seamless Integration**: Works naturally with IntelliJ IDEA's Markdown editor

### Installation

#### From Source

1. Clone this repository:
   ```bash
   git clone https://github.com/ShiYioo/MarkdownHTMLSyntax.git
   cd MarkdownHTMLSyntax
   ```

2. Build the plugin:
   ```bash
   ./gradlew buildPlugin
   ```

3. Install the plugin:
   - Open IntelliJ IDEA
   - Go to `Settings/Preferences` → `Plugins` → `⚙️` → `Install Plugin from Disk...`
   - Select the generated file: `build/distributions/MarkdownHTMLSyntax-0.0.1.zip`
   - Restart the IDE

### Usage

Once installed, the plugin automatically highlights HTML syntax in your Markdown files:

```markdown
# Example Markdown File

This is a paragraph with <span style="color: red;">red text</span>.

<!-- This is an HTML comment -->

<div class="container">
  <p>HTML content in Markdown</p>
</div>

```html
<!-- HTML in code blocks will NOT be highlighted by this plugin -->
<div>This is in a code block</div>
```
```

### How It Works

The plugin uses a custom `Annotator` implementation that:

1. **Detects HTML patterns** using regular expressions for:
   - HTML tags: `<tag>`, `</tag>`, `<tag/>`
   - HTML attributes: `attr="value"`
   - HTML comments: `<!-- comment -->`

2. **Checks context**: Ensures HTML is not inside code blocks (`CODE_FENCE`, `CODE_BLOCK`, `CODE_SPAN`)

3. **Applies highlighting**: Uses IntelliJ's default language highlighter colors for consistent theming

### Technical Details

- **Language**: Kotlin
- **Minimum IDE Version**: IntelliJ IDEA 2025.1.4.1 (build 251+)
- **Dependencies**: 
  - IntelliJ Platform SDK
  - Markdown plugin (`org.intellij.plugins.markdown`)
- **JDK**: Java 21

### Regex Patterns

The plugin uses the following patterns to identify HTML elements:

```kotlin
// HTML tags (opening, closing, and self-closing)
private val HTML_TAG_PATTERN = Regex(
    "</?([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?>|<([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?/>"
)

// HTML tag names
private val HTML_TAG_NAME_PATTERN = Regex("</?([a-zA-Z][a-zA-Z0-9]*)")

// HTML attributes (name="value", name='value', name=value)
private val HTML_ATTRIBUTE_PATTERN = Regex("([a-zA-Z][a-zA-Z0-9-]*)\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)")

// HTML comments
private val HTML_COMMENT_PATTERN = Regex("<!--[\\s\\S]*?-->")
```

### Development

#### Prerequisites

- IntelliJ IDEA 2025.1.4.1 or later
- JDK 21
- Gradle 8.14.3 (included via wrapper)

#### Building

```bash
# Build the plugin
./gradlew buildPlugin

# Run the plugin in a sandbox IDE
./gradlew runIde

# Run tests
./gradlew test
```

#### Project Structure

```
MarkdownHTMLSyntax/
├── src/
│   └── main/
│       ├── kotlin/
│       │   └── org/shiyi/markdownhtmlsyntax/
│       │       └── MarkdownHtmlSyntaxHighlighter.kt
│       └── resources/
│           └── META-INF/
│               └── plugin.xml
├── build.gradle.kts
└── README.md
```

### Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.

### License

This project is open source. Please check the repository for license details.

### Author

**ShiYi**
- GitHub: [@ShiYioo](https://github.com/ShiYioo)

---

## <a name="chinese"></a>中文

### 概述

**Markdown HTML 语法高亮插件** 是一个 IntelliJ IDEA 插件，为 Markdown 文件中嵌入的 HTML 代码（代码块外）提供语法高亮。此插件通过对 HTML 标签、属性和注释应用适当的颜色高亮，增强了包含内联 HTML 的 Markdown 文件的可读性。

### 功能特性

- ✨ **HTML 标签高亮**：为 HTML 标签名称应用适当的颜色高亮
- 🎨 **属性高亮**：高亮显示 HTML 属性及其值
- 💬 **注释高亮**：高亮显示 HTML 注释（`<!-- -->`）
- 🚫 **智能代码块检测**：自动跳过代码块和代码围栏中的 HTML，避免误高亮
- 🔧 **无缝集成**：与 IntelliJ IDEA 的 Markdown 编辑器自然集成

### 安装

#### 从源码安装

1. 克隆此仓库：
   ```bash
   git clone https://github.com/ShiYioo/MarkdownHTMLSyntax.git
   cd MarkdownHTMLSyntax
   ```

2. 构建插件：
   ```bash
   ./gradlew buildPlugin
   ```

3. 安装插件：
   - 打开 IntelliJ IDEA
   - 转到 `设置/偏好设置` → `插件` → `⚙️` → `从磁盘安装插件...`
   - 选择生成的文件：`build/distributions/MarkdownHTMLSyntax-0.0.1.zip`
   - 重启 IDE

### 使用方法

安装后，插件会自动在 Markdown 文件中高亮 HTML 语法：

```markdown
# 示例 Markdown 文件

这是一个包含 <span style="color: red;">红色文本</span> 的段落。

<!-- 这是一个 HTML 注释 -->

<div class="container">
  <p>Markdown 中的 HTML 内容</p>
</div>

```html
<!-- 代码块中的 HTML 不会被此插件高亮 -->
<div>这在代码块中</div>
```
```

### 工作原理

该插件使用自定义的 `Annotator` 实现：

1. **检测 HTML 模式**：使用正则表达式检测：
   - HTML 标签：`<tag>`、`</tag>`、`<tag/>`
   - HTML 属性：`attr="value"`
   - HTML 注释：`<!-- comment -->`

2. **检查上下文**：确保 HTML 不在代码块内（`CODE_FENCE`、`CODE_BLOCK`、`CODE_SPAN`）

3. **应用高亮**：使用 IntelliJ 的默认语言高亮颜色以保持主题一致性

### 技术细节

- **语言**：Kotlin
- **最低 IDE 版本**：IntelliJ IDEA 2025.1.4.1（构建版本 251+）
- **依赖项**：
  - IntelliJ Platform SDK
  - Markdown 插件（`org.intellij.plugins.markdown`）
- **JDK**：Java 21

### 正则表达式模式

插件使用以下模式识别 HTML 元素：

```kotlin
// HTML 标签（开始标签、结束标签和自闭合标签）
private val HTML_TAG_PATTERN = Regex(
    "</?([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?>|<([a-zA-Z][a-zA-Z0-9]*)(\\s+[^>]*)?/>"
)

// HTML 标签名称
private val HTML_TAG_NAME_PATTERN = Regex("</?([a-zA-Z][a-zA-Z0-9]*)")

// HTML 属性（name="value"、name='value'、name=value）
private val HTML_ATTRIBUTE_PATTERN = Regex("([a-zA-Z][a-zA-Z0-9-]*)\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)")

// HTML 注释
private val HTML_COMMENT_PATTERN = Regex("<!--[\\s\\S]*?-->")
```

### 开发

#### 前置要求

- IntelliJ IDEA 2025.1.4.1 或更高版本
- JDK 21
- Gradle 8.14.3（通过 wrapper 包含）

#### 构建

```bash
# 构建插件
./gradlew buildPlugin

# 在沙箱 IDE 中运行插件
./gradlew runIde

# 运行测试
./gradlew test
```

#### 项目结构

```
MarkdownHTMLSyntax/
├── src/
│   └── main/
│       ├── kotlin/
│       │   └── org/shiyi/markdownhtmlsyntax/
│       │       └── MarkdownHtmlSyntaxHighlighter.kt
│       └── resources/
│           └── META-INF/
│               └── plugin.xml
├── build.gradle.kts
└── README.md
```

### 贡献

欢迎贡献！请随时提交问题或拉取请求。

### 作者

**ShiYi**
- GitHub: [@ShiYioo](https://github.com/ShiYioo)

---

## Troubleshooting / 故障排除

### Common Issues / 常见问题

1. **HTML is not being highlighted / HTML 未被高亮**
   - Ensure the plugin is enabled in `Settings` → `Plugins`
   - Try restarting the IDE
   - Check that you're editing a `.md` file

2. **Highlighting appears in code blocks / 代码块中出现高亮**
   - This should not happen. If it does, please report an issue with an example

3. **"Locale must be default" error / "Locale must be default" 错误**
   - This is typically a build configuration issue. Ensure you're using the correct Gradle settings and JDK version

### Reporting Issues / 报告问题

If you encounter any issues, please report them on the [GitHub Issues page](https://github.com/ShiYioo/MarkdownHTMLSyntax/issues) with:
- IDE version
- Plugin version
- Steps to reproduce
- Example Markdown content

如果您遇到任何问题，请在 [GitHub Issues 页面](https://github.com/ShiYioo/MarkdownHTMLSyntax/issues) 报告，并提供：
- IDE 版本
- 插件版本
- 重现步骤
- 示例 Markdown 内容

