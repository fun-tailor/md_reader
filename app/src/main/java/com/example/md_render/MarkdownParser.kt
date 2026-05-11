package com.example.md_render


import org.intellij.markdown.MarkdownTokenTypes
//import org.intellij.markdown.flavours.commonmark.CommonMarkFlavourDescriptor //不支持表格
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser
import org.intellij.markdown.parser.sequentialparsers.SequentialParser
import org.intellij.markdown.html.HtmlGenerator



class MarkdownParser {

    fun parseToHtml(markdownText: String): String {
        return try {
//            val flavour = CommonMarkFlavourDescriptor()
            val flavour = GFMFlavourDescriptor()  // 替换为 GFM （support table)
            val parsedTree = MarkdownParser(flavour).buildMarkdownTreeFromString(markdownText)
            val html = HtmlGenerator(markdownText, parsedTree, flavour).generateHtml()
            wrapHtml(html)
        } catch (e: Exception) {
            wrapHtml("<p>Error parsing markdown: ${e.message}</p>")
        }
    }

    private fun wrapHtml(content: String): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
                body {
                    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                    line-height: 1.6;
                    padding: 16px;
                    max-width: 800px;
                    margin: 0 auto;
                    color: #333;
                }
                h1, h2, h3, h4, h5, h6 {
                    color: #2c3e50;
                    margin-top: 24px;
                    margin-bottom: 16px;
                }
                code {
                    background-color: #f8f9fa;
                    padding: 2px 4px;
                    border-radius: 3px;
                    font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
                }
                pre {
                    background-color: #f8f9fa;
                    padding: 16px;
                    border-radius: 6px;
                    overflow-x: auto;
                }
                pre code {
                    background-color: transparent;
                    padding: 0;
                }
                blockquote {
                    border-left: 4px solid #dfe2e5;
                    padding-left: 16px;
                    margin-left: 0;
                    color: #6a737d;
                }
                table {
                    border-collapse: collapse;
                    width: 100%;
                }
                th, td {
                    border: 1px solid #dfe2e5;
                    padding: 8px 12px;
                    text-align: left;
                }
                th {
                    background-color: #f6f8fa;
                }
                img {
                    max-width: 100%;
                    height: auto;
                }
                a {
                    color: #0366d6;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
                }
            </style>
        </head>
        <body>
            $content
        </body>
        </html>
        """.trimIndent()
    }
}