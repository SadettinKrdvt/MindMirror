package tr.mindmirror

import org.junit.Test
import org.junit.Assert.*

class ForecastTest {
    val days=Journal.sample(100).days
    val query=Scenario(7,4,"Spor")
    @Test fun insufficient() = assertNull(FocusModel.estimate(days.take(4),query))
    @Test fun neighbors() = assertEquals(3,FocusModel.estimate(days,query)!!.neighbors.size)
    @Test fun validation() = assertEquals(16,FocusModel.audit(days)!!.count)
    @Test fun constant() = assertEquals(0.0,FocusModel.audit(days.map { it.copy(focus=2) })!!.error,0.001)
    @Test fun shuffled() = assertEquals(FocusModel.audit(days),FocusModel.audit(days.reversed()))
}
