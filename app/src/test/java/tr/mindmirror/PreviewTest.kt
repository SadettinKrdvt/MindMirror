package tr.mindmirror

import android.graphics.*
import android.view.*
import android.widget.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=[34],qualifiers="w390dp-h844dp-xhdpi")
class PreviewTest {
    @Test fun preview() {
        val a=Robolectric.buildActivity(MainActivity::class.java).setup().get()
        fun View.all():Sequence<View> = sequence {
            yield(this@all)
            if(this@all is ViewGroup) for(i in 0 until childCount) yieldAll(getChildAt(i).all())
        }
        fun tap(s:String) = a.window.decorView.all().filterIsInstance<Button>().first { it.text.toString()==s }.performClick()
        fun shot(s:String) {
            val v=a.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
            v.measure(View.MeasureSpec.makeMeasureSpec(780,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1688,View.MeasureSpec.EXACTLY))
            v.layout(0,0,780,1688)
            val b=Bitmap.createBitmap(780,1688,Bitmap.Config.ARGB_8888)
            v.draw(Canvas(b))
            val dir=File("build/previews").apply { mkdirs() }
            File(dir,"$s.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG,100,it) }
        }
        tap("21 günlük demoyu aç")
        shot("home")
        tap("Analiz")
        shot("stats")
        tap("İkizim")
        tap("Ben kimim?")
        shot("chat")
        tap("Ayna")
        tap("Odak simülatörü")
        shot("model")
    }
}
