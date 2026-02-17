package me.kian

enum class TokenType(
    private val matcher: (ParseInstance) -> Boolean,
    private val toValue: (String) -> String = { it }
) {
    STRING({
        val line = it.current()
        (line.startsWith("\"") && line.endsWith("\"") && line.length > 1)
    }, {
        it.substring(1, it.length-1)
    }),
    INTEGER({
        val line = it.current()
        var fail = false
        if (it.canPeek() && it.peek().matches(Regex("[0-9|.]+"))) {
            fail = true
        }
        (line.matches("[0-9]+".toRegex()) && !fail)
    }),
    DECIMAL({
        val line = it.current()
        (
                line.matches("[0-9|.]+".toRegex()) &&
                !(it.canPeek() && it.peek().matches(Regex("[0-9|.]+"))))
    }),
    SECTION_START( { false } ),
    LITERAL({ false }),
    LOCAL_VARIABLE( {false}),
    GLOBAL_VARIABLE({false});

    fun isMatch(context: ParseInstance): Boolean {
        return this.matcher(context)
    }

    fun getValue(string: String): String {
        return toValue.invoke(string)
    }
}

class Token(
    private var type: TokenType,
    private var value: String
) {

    fun getType(): TokenType {
        return this.type
    }

    fun getValue(): String {
        return this.type.getValue(value)
    }

    fun setValue(value: String) {
        this.value = value
    }

    override fun toString(): String {
        if (this.type == TokenType.LITERAL) {
            return this.value
        }
        return "%${this.type.toString().lowercase()}%"
    }

}