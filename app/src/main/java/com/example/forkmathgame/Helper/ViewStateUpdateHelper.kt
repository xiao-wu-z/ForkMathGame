package com.example.forkmathgame.Helper

class ViewStateUpdateHelper {
    var groupFinishedUpdateProgressFragment = false
    var groupFinishedSetIndex = 0

    var isStopByGetHPTest = false

    var progressNeedLocationSetIndex: Int? = null
    var progressNeedCheckHP: Boolean = false

    var newUnlockSetIndex: Int? = null
    var newUnlockGroupIndex: Int? = null

    var needShowFirstGuidePopView: Boolean? = null

    companion object {

        @Volatile
        private var instance: ViewStateUpdateHelper? = null

        fun getInstance(): ViewStateUpdateHelper {
            return instance ?: synchronized(this) {
                instance ?: ViewStateUpdateHelper().also { instance = it }
            }
        }
    }
}