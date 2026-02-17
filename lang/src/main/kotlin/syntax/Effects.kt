package me.kian.syntax

import me.kian.ParseInstance
import me.kian.ParsedLine
import me.kian.TokenType

class Effects {
    companion object {
        val effects = listOf(
            PrintEffectInt(), PrintEffectString()
        )
    }
}

abstract class GenericEffect(pattern: String, var javaTranscode: String) : GenericSyntax(pattern) {

    override fun toJava(context: ParseInstance, tokens: ParsedLine): String {
        val expressions = ArrayList<String>()
        tokens.tokens
            .filter { it.getType() != TokenType.LITERAL }
            .forEach { expressions.add(it.getValue()) }

        var text = javaTranscode
        repeat (expressions.size) {
            if (it >= expressions.size) {
                throw Exception("Error in GenericEffect, tried to modify an expression our of bounds.")
            }
            text = text.replace("%expr-${it+1}%", expressions[it])
        }
        return text
    }

}

class PrintEffectInt: GenericEffect("print %integer%", "System.out.println(%expr-1%)")
class PrintEffectString: GenericEffect("print %string%", "System.out.println(\"%expr-1%\")")