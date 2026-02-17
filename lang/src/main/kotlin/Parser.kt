package me.kian

import me.kian.syntax.Effects
import kotlin.contracts.Effect

object Parser {

    private lateinit var parseInstance: ParseInstance
    private lateinit var parsedLines: ArrayList<ParsedLine>

    fun parse(lines: List<String>): ParsedFile {
        resetParser()
        for (line in lines) {
            val parsedLine = parseLine(line)
            parsedLines.add(parsedLine)
            println("line: $parsedLine")
        }

        for (line in parsedLines) {
            val effect = Effects.effects.firstOrNull { it.isMatch(parseInstance, line) }
            if (effect == null) {
                println("Parsing failed for line: $line - no syntax found.")
                continue
            }
            println("transcode: ${effect.toJava(parseInstance, line)}")
        }

        return ParsedFile(parsedLines)
    }

    fun parseLine(line: String): ParsedLine {
        val tokens = ArrayList<Token>()
        parseInstance.currentLine = line
        parseInstance.lineEnd = 1
        while (parseInstance.lineStart <= line.length-1) {
            parseInstance.lineEnd++
            val token = parseInstance.match()
            if (parseInstance.lineEnd == line.length && token == null) {
                tokens.add(Token(TokenType.LITERAL, parseInstance.current().substring(0, 1)))
                parseInstance.lineStart++
                parseInstance.lineEnd = parseInstance.lineStart
            } else if (token != null) {
                parseInstance.lineStart = parseInstance.lineEnd
                tokens.add(token)
            }
        }
        val line = ParsedLine(tokens)
        line.mergeLiterals()
        return line
    }


    private fun resetParser() {
        parseInstance = ParseInstance()
        parsedLines = ArrayList()
    }

}

class ParsedFile(val tokens: List<ParsedLine>)

class ParseInstance {

    private val sections = ArrayList<Section>()
    lateinit var currentLine: String
    var lineStart = 0
    var lineEnd = 0

    fun current(): String {
        return currentLine.substring(lineStart, lineEnd)
    }

    fun canPeek(amount: Int=1): Boolean {
        return lineEnd + amount <= currentLine.length
    }

    fun peek(amount: Int=1): String {
        return currentLine.substring(lineStart, lineEnd + amount)
    }

    fun match(): Token? {
        TokenType.entries.forEach {
            if (it.isMatch(this)) {
                return Token(it, current())
            }
        }
        return null
    }

}

class ParsedLine(var tokens: ArrayList<Token>) {

    fun mergeLiterals() {
        val newTokens = ArrayList<Token>()

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            newTokens.add(token)
            if (token.getType() == TokenType.LITERAL) {
                if (i < tokens.size - 1) {
                    while (i < tokens.size - 1) {
                        var nextToken = tokens[i + 1]
                        if (nextToken.getType() != TokenType.LITERAL) {
                            break
                        }
                        token.setValue(token.getValue() + nextToken.getValue())
                        i++
                    }

                }
            }
            i++
        }
        tokens = newTokens
    }

    override fun toString(): String {
        var string = ""
        tokens.forEach { string += it }
        return string
    }

}



class Section