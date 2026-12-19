package tr.mindmirror

import org.junit.Test
import org.junit.Assert.*

class TwinTest {
    val j=Journal.sample(100)
    @Test fun energy() = assertEquals(Topic.ENERGY,Twin.topic("Enerjim düşük"))
    @Test fun self() = assertEquals(Topic.SELF,Twin.topic("Ben kimim?"))
    @Test fun history() = assertEquals(Topic.MEMORY,Twin.topic("Geçmişte nasıldım"))
    @Test fun work() = assertEquals(Topic.WORK,Twin.topic("Hedefim"))
    @Test fun social() = assertEquals(Topic.PEOPLE,Twin.topic("Arkadaş"))
    @Test fun unknown() = assertNull(Twin.topic("Mars gezegeni"))
    @Test fun dates() = assertEquals(7,j.recent(100,7).size)
    @Test fun noFuture() = assertEquals(0,j.recent(79,7).size)
    @Test fun edit() = assertEquals(21,j.record(j.days.last()).days.size)
    @Test fun streak() = assertEquals(2,j.streak(100))
    @Test fun empty() = assertNull(Journal().best(100))
    @Test fun recall() = assertTrue(Twin.answer("Kütüphane",j,100).text.contains("Kütüphanede"))
    @Test fun adaptive() = assertNotEquals(Twin.answer("Enerjim",j,100).text,
        Twin.answer("Enerjim",j.record(j.days.last().copy(energy=5)),100).text)
    @Test fun strong() = assertEquals(100,Choice(5,5,1).score(Profile(),3))
    @Test fun tired() = assertTrue(Choice(5,5,5).score(Profile(),1)<Choice(5,5,5).score(Profile(),5))
}
