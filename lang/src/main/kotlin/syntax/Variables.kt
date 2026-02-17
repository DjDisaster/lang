package me.kian.syntax

import me.kian.ParseInstance
import me.kian.ParsedLine

class LocalVariable(pattern: String) : GenericSyntax(pattern) {

    override fun toJava(context: ParseInstance, tokens: ParsedLine): String {
        return ""
    }

    fun getInitialSetter(name: String, isMultiple: Boolean): String {
        if (isMultiple) {
            return "ArrayList<Object> lv_$name = new ArrayList<Object>();"
        } else {
            return "Object v_$name = null;"
        }
    }

}