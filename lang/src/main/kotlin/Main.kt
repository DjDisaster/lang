package me.kian


fun main() {
    try {
        println("hello world")

        Parser.parse(
            listOf(
                "print \"test\""
            )
        )
    } catch (exception: Exception) {
        exception.printStackTrace()
    }

}