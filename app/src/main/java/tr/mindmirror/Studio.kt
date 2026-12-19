package tr.mindmirror

import android.app.Activity
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import android.text.InputFilter

abstract class Studio:Activity() {
    fun dp(n:Int)=(resources.displayMetrics.density*n).toInt()
    fun column()=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
    fun shell(color:Int,r:Int=16)=GradientDrawable().apply {
        setColor(color)
        cornerRadius=dp(r).toFloat()
    }
    fun LinearLayout.line(s:String,size:Int=15,tint:Int=muted,bold:Boolean=false)=TextView(this@Studio).also {
        it.text=s
        it.setTextColor(tint)
        it.textSize=size.toFloat()
        if(bold) it.setTypeface(Typeface.DEFAULT,Typeface.BOLD)
        it.setPadding(0,dp(4),0,dp(5))
        it.setLineSpacing(dp(3).toFloat(),1f)
        addView(it,-1,-2)
    }
    fun LinearLayout.title(s:String)=line(s,26,paper,true)
    fun LinearLayout.tag(s:String)=line(s,13,mint,true).apply { letterSpacing=.08f }
    fun LinearLayout.card(block:LinearLayout.()->Unit) {
        val box=column().apply {
            background=GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xff222841.toInt(),0xff181c32.toInt())).apply {
                cornerRadius=dp(22).toFloat()
                setStroke(dp(1),0xff343951.toInt())
            }
            setPadding(dp(16),dp(13),dp(16),dp(15))
            block()
        }
        addView(box,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(13) })
    }
    fun LinearLayout.row(block:LinearLayout.()->Unit) {
        addView(LinearLayout(this@Studio).apply(block),-1,-2)
    }
    fun LinearLayout.action(s:String,accent:Boolean=false,run:()->Unit):Button {
        val horizontal=orientation==LinearLayout.HORIZONTAL
        val b=Button(this@Studio).apply {
            text=s
            isAllCaps=false
            textSize=14f
            setTypeface(Typeface.DEFAULT,Typeface.BOLD)
            minimumWidth=0
            minWidth=0
            minHeight=dp(48)
            setPadding(dp(3),dp(6),dp(3),dp(6))
            setTextColor(if(accent) ink else paper)
            background=shell(if(accent) mint else 0xff343a59.toInt())
            setOnClickListener { run() }
        }
        addView(b,LinearLayout.LayoutParams(if(horizontal) 0 else -1,-2,if(horizontal) 1f else 0f).apply {
            setMargins(dp(2),dp(8),dp(2),0)
        })
        return b
    }
    fun LinearLayout.field(h:String,s:String="",limit:Int=500,lines:Int=1)=EditText(this@Studio).also {
        it.hint=h
        it.contentDescription=h
        it.setText(s)
        it.textSize=16f
        it.isSingleLine=lines==1
        it.minLines=lines
        it.maxLines=lines+3
        it.gravity=Gravity.TOP
        it.setTextColor(paper)
        it.setHintTextColor(muted)
        it.background=shell(ink,12)
        it.setPadding(dp(12),dp(13),dp(12),dp(13))
        it.filters=arrayOf(InputFilter.LengthFilter(limit))
        it.importantForAutofill=View.IMPORTANT_FOR_AUTOFILL_NO
        it.imeOptions=android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        addView(it,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
    }
    fun LinearLayout.scale(s:String,value:Int,low:Int=1,high:Int=5,labels:List<String>?=null):SeekBar {
        val caption=line("",15,paper,true)
        fun refresh(v:Int) { caption.text="$s   ·   ${labels?.get(v-low) ?: v}" }
        refresh(value)
        return SeekBar(this@Studio).also {
            it.min=low
            it.max=high
            it.progress=value
            it.contentDescription=s
            it.progressTintList=android.content.res.ColorStateList.valueOf(lilac)
            it.thumbTintList=android.content.res.ColorStateList.valueOf(mint)
            it.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar:SeekBar,v:Int,user:Boolean)=refresh(v)
                override fun onStartTrackingTouch(bar:SeekBar) {}
                override fun onStopTrackingTouch(bar:SeekBar) {}
            })
            addView(it,-1,dp(48))
        }
    }
}
