package com.zn.libcommont.widget

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.sin
import kotlin.random.Random


class HourglassCountdownView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {


    enum class State {
        IDLE,
        RUNNING,
        PAUSED,
        FINISHED
    }


    private var state = State.IDLE


    private var totalSeconds = 0

    private var remainSeconds = 0


    private var animator: ValueAnimator? = null


    private val glassPath = Path()

    private val sandPath = Path()

    private val highlightPath = Path()


    private val glassPaint =
        Paint(Paint.ANTI_ALIAS_FLAG)


    private val framePaint =
        Paint(Paint.ANTI_ALIAS_FLAG)


    private val sandPaint =
        Paint(Paint.ANTI_ALIAS_FLAG)


    private val particlePaint =
        Paint(Paint.ANTI_ALIAS_FLAG)



    private val textPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {

            textAlign = Paint.Align.CENTER

            typeface =
                Typeface.DEFAULT_BOLD

            color =
                Color.DKGRAY

            textSize =
                dp(22f)
        }



    private val particles =
        mutableListOf<Particle>()


    private var shineOffset = 0f



    var title: String = ""


    var sandColor =
        Color.rgb(
            255,
            193,
            7
        )


    var frameColor =
        Color.rgb(
            90,
            90,
            90
        )



    init {

        particlePaint.color =
            sandColor


        createParticles()

    }



    private data class Particle(

        var x: Float,

        var y: Float,

        var speed: Float,

        var radius: Float

    )



    fun start(
        seconds: Int
    ) {

        totalSeconds =
            seconds

        remainSeconds =
            seconds


        animator?.cancel()


        animator =
            ValueAnimator.ofInt(
                seconds,
                0
            ).apply {


                duration =
                    seconds * 1000L


                interpolator =
                    LinearInterpolator()


                addUpdateListener {

                    remainSeconds =
                        it.animatedValue as Int


                    updateParticles()

                    shineOffset += 0.02f


                    invalidate()

                }



                addListener(

                    object :
                        AnimatorListenerAdapter() {


                        override fun onAnimationStart(
                            animation: Animator
                        ) {

                            state =
                                State.RUNNING
                        }



                        override fun onAnimationEnd(
                            animation: Animator
                        ) {

                            state =
                                State.FINISHED
                        }

                    }

                )


                start()

            }

    }



    fun pause() {

        animator?.pause()

        state =
            State.PAUSED
    }



    fun resume() {

        animator?.resume()

        state =
            State.RUNNING
    }



    fun reset() {

        animator?.cancel()

        remainSeconds =
            totalSeconds

        state =
            State.IDLE

        invalidate()
    }



    override fun onDraw(
        canvas: Canvas
    ) {

        super.onDraw(canvas)


        val cx =
            width / 2f


        val top =
            dp(20f)


        val bottom =
            height - dp(50f)


        val w =
            width * 0.55f



        drawShadow(
            canvas,
            cx,
            top,
            bottom,
            w
        )


        drawGlass(
            canvas,
            cx,
            top,
            bottom,
            w
        )


        drawSand(
            canvas,
            cx,
            top,
            bottom,
            w
        )


        drawParticles(canvas)


        drawTime(canvas)

    }



    /**
     * 阴影
     */
    private fun drawShadow(
        canvas: Canvas,
        cx: Float,
        top: Float,
        bottom: Float,
        w: Float
    ) {


        framePaint.apply {

            style =
                Paint.Style.STROKE

            strokeWidth =
                dp(10f)

            color =
                Color.argb(
                    35,
                    0,
                    0,
                    0
                )

        }


        canvas.drawRoundRect(

            RectF(
                cx - w / 2,
                top + dp(6f),
                cx + w / 2,
                bottom + dp(8f)
            ),

            dp(30f),
            dp(30f),

            framePaint
        )

    }



    /**
     * 玻璃
     */
    private fun drawGlass(
        canvas: Canvas,
        cx: Float,
        top: Float,
        bottom: Float,
        w: Float
    ) {


        glassPath.reset()


        glassPath.moveTo(
            cx - w / 2,
            top
        )


        glassPath.cubicTo(
            cx - w / 3,
            top,
            cx - w / 6,
            height.toFloat() / 2,
            cx - w / 8,
            height.toFloat() / 2
        )


        glassPath.cubicTo(
            cx - w / 6,
            height.toFloat() / 2,
            cx - w / 3,
            bottom,
            cx - w / 2,
            bottom
        )


        glassPath.lineTo(
            cx + w / 2,
            bottom
        )


        glassPath.cubicTo(
            cx + w / 3,
            bottom,
            cx + w / 6,
            height.toFloat() / 2,
            cx + w / 8,
            height.toFloat() / 2
        )


        glassPath.cubicTo(
            cx + w / 6,
            height.toFloat() / 2,
            cx + w / 3,
            top,
            cx + w / 2,
            top
        )


        glassPath.close()



        glassPaint.shader =
            LinearGradient(

                0f,
                top,
                width.toFloat(),
                bottom,

                Color.argb(
                    80,
                    255,
                    255,
                    255
                ),

                Color.argb(
                    15,
                    255,
                    255,
                    255
                ),

                Shader.TileMode.CLAMP
            )


        canvas.drawPath(
            glassPath,
            glassPaint
        )



        framePaint.apply {

            shader = null

            style =
                Paint.Style.STROKE

            strokeWidth =
                dp(3f)

            color =
                frameColor

        }


        canvas.drawPath(
            glassPath,
            framePaint
        )



        // 高光

        highlightPath.reset()

        highlightPath.moveTo(
            cx - w / 3,
            top + dp(20f)
        )

        highlightPath.lineTo(
            cx - w / 6,
            height / 2f
        )


        framePaint.color =
            Color.argb(
                120,
                255,
                255,
                255
            )

        framePaint.strokeWidth =
            dp(3f)


        canvas.drawPath(
            highlightPath,
            framePaint
        )

    }



    /**
     * 沙子
     */
    private fun drawSand(
        canvas: Canvas,
        cx: Float,
        top: Float,
        bottom: Float,
        w: Float
    ) {


        val percent =
            remainSeconds.toFloat()/ totalSeconds.coerceAtLeast(1)



        sandPaint.shader =
            LinearGradient(

                0f,
                top,
                0f,
                bottom,

                Color.rgb(
                    255,
                    225,
                    120
                ),

                sandColor,

                Shader.TileMode.CLAMP
            )



        // 上半沙

        val topHeight =
            (height / 2f - top)* percent


        canvas.drawRect(

            RectF(
                cx - w / 2 + 10,
                top + 10,
                cx + w / 2 - 10,
                top + 10 + topHeight
            ),

            sandPaint
        )



        // 下方沙堆

        val bottomHeight =
            (height / 2f)* (1 - percent)



        sandPath.reset()


        val left =
            cx - w / 3


        val right =
            cx + w / 3


        val base =
            bottom - 10



        sandPath.moveTo(
            left,
            base
        )


        for(i in 0..20){

            val x =
                left +
                        (right-left)*i/20


            val y =
                base -
                        bottomHeight +
                        sin(i*0.5)*3


            sandPath.lineTo(
                x,
                y.toFloat()
            )
        }


        sandPath.close()


        canvas.drawPath(
            sandPath,
            sandPaint
        )



        // 流沙

        canvas.drawRoundRect(

            RectF(
                cx - 2,
                height/2f-25,
                cx + 2,
                height/2f+15
            ),

            3f,
            3f,
            sandPaint
        )

    }




    private fun createParticles(){

        repeat(18){

            particles.add(

                Particle(
                    width/2f,
                    height/2f,
                    Random.nextFloat()*2+1,
                    Random.nextFloat()*2+1
                )

            )
        }

    }



    private fun updateParticles(){

        particles.forEach {


            it.y += it.speed


            if(it.y >
                height/2f+20
            ){

                it.y =
                    height/2f-20


                it.x =
                    width/2f+
                            Random.nextFloat()*8-4
            }

        }

    }



    private fun drawParticles(
        canvas: Canvas
    ){

        particles.forEach {


            canvas.drawCircle(
                it.x,
                it.y,
                it.radius,
                particlePaint
            )

        }
    }



    private fun drawTime(
        canvas: Canvas
    ){

        val text =
            String.format(
                "%02d:%02d",
                remainSeconds/60,
                remainSeconds%60
            )


        canvas.drawText(
            text,
            width/2f,
            height-dp(15f),
            textPaint
        )


        if(title.isNotEmpty()){

            textPaint.textSize =
                dp(12f)


            canvas.drawText(
                title,
                width/2f,
                height+dp(5f),
                textPaint
            )

            textPaint.textSize =
                dp(22f)
        }

    }



    private fun dp(
        value: Float
    ): Float {

        return value *
                resources.displayMetrics.density
    }

}