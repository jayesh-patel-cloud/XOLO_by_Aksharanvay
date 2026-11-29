package `in`.aksharanvay.tictactoe.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.min

/**
 * A small mint medallion whose check mark draws itself when [play] is called.
 * Decorative only: the surrounding success card carries the accessible text.
 */
class SuccessCheckView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val palette = XoloPalette.from(context)
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val checkPath = Path()
    private val measured = PathMeasure()
    private val drawn = Path()

    private var progress = 0f
    private var animator: ValueAnimator? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun play() {
        animator?.cancel()
        progress = 0f
        invalidate()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 520L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - context.dp(2f)
        if (radius <= 0f) return

        haloPaint.color = withAlpha(palette.mint, 26)
        canvas.drawCircle(cx, cy, radius * (0.72f + 0.28f * progress), haloPaint)

        ringPaint.strokeWidth = context.dp(1.5f)
        ringPaint.color = withAlpha(palette.mint, 96)
        canvas.drawCircle(cx, cy, radius, ringPaint)

        checkPath.reset()
        checkPath.moveTo(cx - radius * 0.36f, cy + radius * 0.02f)
        checkPath.lineTo(cx - radius * 0.10f, cy + radius * 0.27f)
        checkPath.lineTo(cx + radius * 0.38f, cy - radius * 0.26f)
        measured.setPath(checkPath, false)

        drawn.reset()
        measured.getSegment(0f, measured.length * progress, drawn, true)
        checkPaint.color = palette.mintDeep
        checkPaint.strokeWidth = (radius * 0.16f).coerceAtLeast(context.dp(2f))
        canvas.drawPath(drawn, checkPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }
}
