package com.example.forkmathgame.data.model

import android.content.Context
import androidx.core.text.isDigitsOnly
import com.example.forkmathgame.R
import com.example.forkmathgame.utils.getHundred
import com.example.forkmathgame.utils.getTens
import org.json.JSONArray
import org.json.JSONObject

data class FormulaModel(
    var list: ArrayList<FormulaItemModel> = ArrayList()
) {
    fun copyMe(): FormulaModel {
        val copyModel = FormulaModel()
        for (formulaItemModel in list) {
            copyModel.list.add(formulaItemModel.copyMe())
        }
        return copyModel
    }

    fun isSame(formulaModel: FormulaModel): Boolean {
        if (list.size != formulaModel.list.size) {
            return false
        }
        for (i in list.indices) {
            if (!list[i].isSame(formulaModel.list[i])) {
                return false
            }
        }
        return true
    }

    fun getNum(index: Int): Int {
        var count = 0
        for (formulaItemModel in list) {
            if (formulaItemModel.isNum()) {
                if (index == count) {
                    return formulaItemModel.num!!
                }
                count++
            }
        }
        return 0
    }

    fun getOperator(index: Int): OperatorType {
        var count = 0
        for (formulaItemModel in list) {
            if (formulaItemModel.isOperator()) {
                if (index == count) {
                    return formulaItemModel.operator!!
                }
                count++
            }
        }
        return OperatorType.ADD
    }

    fun getMaxNum(): Int {
        var maxNum = Int.MIN_VALUE
        for (formulaItemModel in list) {
            if (formulaItemModel.isNum()) {
                if (formulaItemModel.num!! > maxNum) {
                    maxNum = formulaItemModel.num!!
                }
            }
        }
        return maxNum
    }

    fun toQuestionString(questionIndex: Int): String {
        val stringBuilder = StringBuilder()
        for (i in list.indices) {
            if (i == questionIndex) {
                stringBuilder.append("?")
            } else {
                if (list[i].isParentheses() || list[i].isNum()) {
                    stringBuilder.append(list[i].toString())
                } else {
                    stringBuilder.append(" ${list[i]} ")
                }
            }
        }
        return stringBuilder.toString().trim()
    }

    //1 ten 1 hundred
    fun toUnitTextString(context: Context): String {
        val stringBuilder = StringBuilder()
        for (formulaItemModel in list) {
            if (formulaItemModel.isNum()) {
                formulaItemModel.num?.let { num ->
                    if (num >= 100) {
                        if (num == 100) {
                            stringBuilder.append(context.getString(R.string.x_hundred, "1"))
                        } else {
                            stringBuilder.append(context.getString(R.string.x_hundreds, num.getHundred().toString()))
                        }
                    } else if (num >= 10) {
                        if (num == 10) {
                            stringBuilder.append(context.getString(R.string.x_ten, "1"))
                        } else {
                            stringBuilder.append(context.getString(R.string.x_tens, num.getTens().toString()))
                        }
                    } else {
                        stringBuilder.append(num)
                    }
                }
            } else {
                stringBuilder.append(" ").append(formulaItemModel.toString()).append(" ")
            }
        }
        return stringBuilder.toString()
    }

    override fun toString(): String {
        val stringBuilder = StringBuilder()
        for (formulaItemModel in list) {
            if (formulaItemModel.isParentheses() || formulaItemModel.isNum()) {
                stringBuilder.append(formulaItemModel.toString())
            } else {
                stringBuilder.append(" $formulaItemModel ")
            }
        }
        return stringBuilder.toString().trim()
    }

    fun toJson(): JSONObject {
        val jsonObject = JSONObject()
        val jsonArray = JSONArray()
        for (formulaItemModel in list) {
            jsonArray.put(formulaItemModel.toString())
        }
        jsonObject.put(JSON_NAME_ITEM_LIST, jsonArray)
        return jsonObject
    }

    companion object {
        private const val JSON_NAME_ITEM_LIST = "l"

        fun generateModel(value1: Int, operator1: OperatorType): FormulaModel {
            val formulaModel = FormulaModel()
            formulaModel.list.add(FormulaItemModel(value1))
            formulaModel.list.add(FormulaItemModel(null, operator1))
            return formulaModel
        }

        fun generateModel(value1: Int, operator1: OperatorType, value2: Int, operator2: OperatorType, value3: Int? = null): FormulaModel {
            val formulaModel = FormulaModel()
            formulaModel.list.add(FormulaItemModel(value1))
            formulaModel.list.add(FormulaItemModel(null, operator1))
            formulaModel.list.add(FormulaItemModel(value2))
            formulaModel.list.add(FormulaItemModel(null, operator2))

            value3?.let { formulaModel.list.add(FormulaItemModel(it)) }
            return formulaModel
        }

        fun generateModel(value1: Int, operator1: OperatorType, value2: Int, operator2: OperatorType, value3: Int, operator3: OperatorType, value4: Int): FormulaModel {
            val formulaModel = FormulaModel()
            formulaModel.list.add(FormulaItemModel(value1))
            formulaModel.list.add(FormulaItemModel(null, operator1))
            formulaModel.list.add(FormulaItemModel(value2))
            formulaModel.list.add(FormulaItemModel(null, operator2))
            formulaModel.list.add(FormulaItemModel(value3))
            formulaModel.list.add(FormulaItemModel(null, operator3))
            formulaModel.list.add(FormulaItemModel(value4))
            return formulaModel
        }

        fun generateModel(vararg intValues: Int): FormulaModel {
            val formulaModel = FormulaModel()
            for (intValue in intValues) {
                formulaModel.list.add(FormulaItemModel(intValue))
            }
            return formulaModel
        }

        fun generateModel(formulaString: String): FormulaModel {
            val retrofitString = formulaString.replace(" ", "")
            val formulaModel = FormulaModel()
            var index = 0
            while (index < retrofitString.length) {
                if (!retrofitString[index].isDigit()) {
                    formulaModel.list.add(FormulaItemModel.fromString(retrofitString[index].toString()))
                    index++
                } else {
                    val numStringBuilder = StringBuilder(retrofitString[index].toString())
                    index++
                    while (true) {
                        if (index >= retrofitString.length || !retrofitString[index].isDigit()) {
                            formulaModel.list.add(FormulaItemModel.fromString(numStringBuilder.toString()))
                            break
                        } else {
                            numStringBuilder.append(retrofitString[index])
                            index++
                        }
                    }
                }
            }
            return formulaModel
        }

        fun fromJson(jsonObject: JSONObject): FormulaModel {
            val formulaModel = FormulaModel()
            try {
                val jsonArray = jsonObject.getJSONArray(JSON_NAME_ITEM_LIST)
                for (i in 0 until jsonArray.length()) {
                    formulaModel.list.add(FormulaItemModel.fromString(jsonArray.getString(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return formulaModel
        }
    }
}

data class FormulaItemModel(
    var num: Int? = null,
    var operator: OperatorType? = null
) {

    fun copyMe(): FormulaItemModel {
        val copyModel = FormulaItemModel()
        copyModel.num = num
        copyModel.operator = operator
        return copyModel
    }

    fun isNum(): Boolean {
        return num != null
    }

    fun isOperator(): Boolean {
        return operator != null
    }

    fun isParentheses(): Boolean {
        return operator == OperatorType.L || operator == OperatorType.R
    }

    fun isSame(formulaItemModel: FormulaItemModel): Boolean {
        return num == formulaItemModel.num && operator == formulaItemModel.operator
    }

    override fun toString(): String {
        if (num != null) {
            return num.toString()
        }
        return when (operator) {
            OperatorType.ADD -> "+"
            OperatorType.SUB -> "-"
            OperatorType.MUL -> "*"
            OperatorType.DIV -> "/"
            OperatorType.EQUAL -> "="
            OperatorType.L -> "("
            OperatorType.R -> ")"
            null -> ""
        }
    }

    companion object {
        fun fromString(string: String): FormulaItemModel {
            return if (string.trim().isDigitsOnly()) {
                FormulaItemModel(string.trim().toInt())
            } else {
                when (string.trim()) {
                    "+" -> FormulaItemModel(operator = OperatorType.ADD)
                    "-" -> FormulaItemModel(operator = OperatorType.SUB)
                    "*" -> FormulaItemModel(operator = OperatorType.MUL)
                    "/" -> FormulaItemModel(operator = OperatorType.DIV)
                    "=" -> FormulaItemModel(operator = OperatorType.EQUAL)
                    "(" -> FormulaItemModel(operator = OperatorType.L)
                    ")" -> FormulaItemModel(operator = OperatorType.R)
                    else -> FormulaItemModel()
                }
            }
        }
    }
}

enum class OperatorType {
    ADD,
    SUB,
    MUL,
    DIV,
    EQUAL,
    L,  //左括号
    R,  //右括号
}