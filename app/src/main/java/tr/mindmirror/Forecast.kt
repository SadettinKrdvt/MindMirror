package tr.mindmirror

import kotlin.math.abs

data class Scenario(val sleep:Int,val energy:Int,val activity:String)
data class Forecast(val focus:Double,val neighbors:List<Day>)
data class Audit(val error:Double,val baseline:Double,val count:Int)

object FocusModel {
    fun estimate(history:List<Day>,s:Scenario):Forecast? {
        if(history.size<5) return null
        val nearest=history.sortedByDescending { it.date }.sortedBy {
            abs(it.energy-s.energy)*2 + abs(it.sleep-s.sleep) + if(it.activity==s.activity) 0 else 3
        }.take(3)
        return Forecast(nearest.map { it.focus }.average(),nearest)
    }
    // Each test day uses exclusively earlier observations.
    fun audit(history:List<Day>):Audit? {
        val list=history.sortedBy { it.date }.takeLast(60)
        if(list.size<8) return null
        var error=0.0
        var baseline=0.0
        for(i in 5 until list.size) {
            val day=list[i]
            val prior=list.take(i)
            val predicted=estimate(prior,Scenario(day.sleep,day.energy,day.activity))!!
            error+=abs(predicted.focus-day.focus)
            baseline+=abs(prior.map { it.focus }.average()-day.focus)
        }
        val n=list.size-5
        return Audit(error/n,baseline/n,n)
    }
}
