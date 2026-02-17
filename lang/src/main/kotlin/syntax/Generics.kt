package me.kian.syntax

import me.kian.ParseInstance
import me.kian.ParsedLine
import me.kian.Parser
import me.kian.TokenType

abstract class GenericSyntax(var pattern: String) {

    fun isMatch(context: ParseInstance, tokens: ParsedLine): Boolean {

        val tokens2 = Parser.parseLine(pattern)

        if (tokens.tokens.size == tokens2.tokens.size) { return false }

        repeat(tokens.tokens.size) {
            val tokenA  = tokens.tokens[it]
            val tokenB = tokens2.tokens[it]
            if (tokenA.getType() == TokenType.LITERAL && tokenB.getType() == TokenType.LITERAL) {
                if (tokenA.getValue() != tokenB.getValue()) {
                    return false
                }
            }

            if (
                tokenA.getType() != tokenB.getType()
                && tokenA.getType() != TokenType.LOCAL_VARIABLE
                && tokenA.getType() != TokenType.GLOBAL_VARIABLE)
            { return false }
        }
        return true
    }

    abstract fun toJava(context: ParseInstance, tokens: ParsedLine): String

    fun getImports(): String { return "" }

}