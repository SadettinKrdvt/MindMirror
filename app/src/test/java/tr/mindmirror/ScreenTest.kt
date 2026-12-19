package tr.mindmirror

import android.view.*
import android.widget.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ScreenTest {
    private lateinit var app:MainActivity
    @Before fun launch() { app=Robolectric.buildActivity(MainActivity::class.java).setup().get() }
    private fun View.walk():Sequence<View> = sequence {
        yield(this@walk)
        if(this@walk is ViewGroup) for(i in 0 until childCount) yieldAll(getChildAt(i).walk())
    }
    private fun views()=app.window.decorView.walk()
    private fun labels()=views().filterIsInstance<TextView>()
    private fun tap(s:String) { assertTrue(labels().first { it.text.toString()==s }.performClick()) }
    private fun has(s:String)=labels().any { s in it.text.toString() }
    private fun demo()=tap("21 günlük demoyu aç")

    @Test fun isolated() {
        demo()
        assertTrue(has("Deniz"))
        tap("Bugünü düzenle")
        views().filterIsInstance<EditText>().first().setText("demo notu")
        tap("Kaydet")
        tap("Demodan çık")
        assertTrue(has("Gezgin"))
        assertTrue(app.getSharedPreferences("mirror",0).all.isEmpty())
    }
    @Test fun talk() {
        demo(); tap("İkizim"); tap("Ben kimim?")
        assertTrue(has("Dayanak"))
        tap("Sohbeti temizle")
        assertFalse(has("Dayanak"))
    }
    @Test fun insights() {
        demo(); tap("Analiz"); tap("30 gün")
        assertTrue(has("21 / 30"))
        tap("Günlüğü aç")
        views().filterIsInstance<EditText>().first().setText("Kütüphane")
        assertTrue(has("projeme"))
        assertFalse(has("sahilde"))
    }
    @Test fun sealed() {
        demo(); tap("Mektuplar · 1")
        views().filterIsInstance<EditText>().first().setText("yarına not")
        tap("Mektubu mühürle")
        assertFalse(has("yarına not"))
        assertTrue(has("7 gün kaldı"))
    }
    @Test fun compare() {
        demo(); tap("Karar laboratuvarı"); tap("İki yolu karşılaştır")
        assertTrue(ShadowAlertDialog.getLatestAlertDialog().isShowing)
    }
    @Test fun persistenceFormat() {
        val value=Journal.sample(60000)
        assertEquals(value,Codec.decode(Codec.encode(value)))
    }
    @Test fun customProfile() {
        demo(); tap("Profil")
        views().filterIsInstance<EditText>().first().setText("Ada")
        tap("Profili kaydet")
        assertTrue(has("Merhaba, Ada"))
    }
}
