package tr.mindmirror

import android.content.Context
import android.graphics.*
import android.view.View
import android.animation.ValueAnimator
import kotlin.math.*

val mint=0xff81efd9.toInt()
val lilac=0xffb8a6ff.toInt()
val coral=0xffffb299.toInt()
val paper=0xfff6f5ff.toInt()
val muted=0xffb5bbd6.toInt()
val ink=0xff0c1021.toInt()

class Avatar(ctx:Context,private val mood:Int,private val energy:Int,private val traits:Profile):View(ctx) {
    private val brush=Paint(Paint.ANTI_ALIAS_FLAG)
    private val wave=Path()
    private val hue=if(mood<3) coral else if(mood==3) lilac else mint
    private val glow=RadialGradient(0f,0f,1.5f,intArrayOf(hue,0x443c57bf,0x00111630),null,Shader.TileMode.CLAMP)
    private val skin=LinearGradient(-1f,-1f,1f,1f,lilac,hue,Shader.TileMode.CLAMP)
    override fun onDraw(c:Canvas) {
        val t=if(ValueAnimator.areAnimatorsEnabled()) android.os.SystemClock.uptimeMillis()*.001*(.45+energy*.14) else 0.0
        val scale=min(width*.28f,height*.32f)
        c.save()
        c.translate(width/2f,height/2f)
        c.scale(scale,scale)
        brush.style=Paint.Style.FILL
        brush.shader=glow
        c.drawCircle(0f,0f,1.5f,brush)
        brush.shader=skin
        brush.style=Paint.Style.STROKE
        brush.strokeWidth=.012f
        for(i in 0..21) {
            wave.rewind()
            for(k in 0..100) {
                val a=k*PI/50
                val r=.76+i*.016+.105*sin((2+traits.explore)*a+t+i*.11)+.065*cos(3*a-t*1.4+i*.19)
                val x=(cos(a)*r).toFloat()
                val y=(sin(a)*r).toFloat()
                if(k==0) wave.moveTo(x,y) else wave.lineTo(x,y)
            }
            brush.alpha=230-i*8
            c.drawPath(wave,brush)
        }
        brush.shader=null
        brush.color=ink
        brush.style=Paint.Style.FILL
        c.drawCircle(0f,0f,.56f,brush)
        brush.color=hue
        val blink=if(t%4<.14) .02f else .105f
        for(x in listOf(-.19f,.19f)) c.drawOval(x-.044f,-.08f-blink,x+.044f,-.08f+blink,brush)
        brush.style=Paint.Style.STROKE
        brush.strokeCap=Paint.Cap.ROUND
        brush.strokeWidth=.035f
        wave.rewind()
        wave.moveTo(-.13f,.17f)
        wave.quadTo(0f,.17f+(mood-3)*.09f,.13f,.17f)
        c.drawPath(wave,brush)
        brush.style=Paint.Style.FILL
        for(i in 0 until 24+traits.social*5) {
            val a=i*2.4+t*.18
            val r=1.14+.28*abs(sin(i*12.0+t*.3))
            brush.color=if(i%2==0) hue else lilac
            c.drawCircle((cos(a)*r*1.45).toFloat(),(sin(a)*r).toFloat(),.009f+i%4*.004f,brush)
        }
        c.restore()
        if(ValueAnimator.areAnimatorsEnabled() && isShown) postInvalidateDelayed(40)
    }
}

class Trend(ctx:Context,val days:List<Day>,val now:Long,val span:Int):View(ctx) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c:Canvas) {
        val gap=width.toFloat()/span
        val unit=height/6f
        paint.color=0xff3b405a.toInt()
        for(i in 1..5) c.drawLine(0f,unit*i,width.toFloat(),unit*i,paint)
        for(d in days) {
            val x=(span-1-(now-d.date)+.5f)*gap
            listOf(mint to d.mood,lilac to d.energy,coral to d.focus).forEachIndexed { i,(color,v) ->
                val left=x+gap*(i-1)*.24f
                paint.color=color
                c.drawRoundRect(left-gap*.095f,(6-v)*unit,left+gap*.095f,height.toFloat(),5f,5f,paint)
            }
        }
    }
}
