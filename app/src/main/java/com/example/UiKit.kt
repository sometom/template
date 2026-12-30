package com.example

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Lightweight native View factory helpers built strictly on android.* framework APIs.
 */
internal object UiKit {

  fun dp(context: Context, value: Int): Int {
    return TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      context.resources.displayMetrics,
    ).toInt()
  }

  fun dpFloat(context: Context, value: Float): Float {
    return TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value,
      context.resources.displayMetrics,
    )
  }

  fun color(context: Context, colorResId: Int): Int = context.getColor(colorResId)

  fun roundedRect(
    context: Context,
    fillColor: Int,
    radiusDp: Float,
    strokeColor: Int? = null,
    strokeWidthDp: Int = 1,
  ): GradientDrawable {
    return GradientDrawable().apply {
      shape = GradientDrawable.RECTANGLE
      cornerRadius = dpFloat(context, radiusDp)
      setColor(fillColor)
      if (strokeColor != null) {
        setStroke(dp(context, strokeWidthDp), strokeColor)
      }
    }
  }

  fun rippleBackground(
    context: Context,
    fillColor: Int,
    rippleColor: Int,
    radiusDp: Float,
    strokeColor: Int? = null,
    strokeWidthDp: Int = 1,
  ): RippleDrawable {
    val content = roundedRect(context, fillColor, radiusDp, strokeColor, strokeWidthDp)
    val mask = roundedRect(context, 0xFFFFFFFF.toInt(), radiusDp)
    return RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask)
  }

  fun verticalContainer(context: Context): LinearLayout {
    return LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
    }
  }

  fun horizontalContainer(context: Context, gravity: Int = Gravity.CENTER_VERTICAL): LinearLayout {
    return LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      this.gravity = gravity
    }
  }

  fun label(
    context: Context,
    text: CharSequence,
    sizeSp: Float,
    textColor: Int,
    bold: Boolean = false,
    letterSpacingEm: Float = 0f,
    tabularNums: Boolean = false,
  ): TextView {
    return TextView(context).apply {
      this.text = text
      setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
      setTextColor(textColor)
      typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.BOLD) else Typeface.SANS_SERIF
      letterSpacing = letterSpacingEm
      if (tabularNums) {
        fontFeatureSettings = "tnum"
      }
      includeFontPadding = false
    }
  }

  fun card(context: Context, paddingDp: Int = 16, radiusDp: Float = 18f): LinearLayout {
    return verticalContainer(context).apply {
      background = roundedRect(
        context = context,
        fillColor = color(context, R.color.app_surface),
        radiusDp = radiusDp,
        strokeColor = color(context, R.color.app_border),
      )
      val p = dp(context, paddingDp)
      setPadding(p, p, p, p)
    }
  }

  fun actionButton(
    context: Context,
    text: CharSequence,
    fillColor: Int,
    textColor: Int,
    rippleColor: Int,
    strokeColor: Int? = null,
    contentDescriptionText: CharSequence,
    onClick: () -> Unit,
  ): Button {
    return Button(context).apply {
      this.text = text
      isAllCaps = false
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
      setTextColor(textColor)
      typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
      minHeight = dp(context, 48)
      minimumHeight = dp(context, 48)
      minWidth = dp(context, 48)
      minimumWidth = dp(context, 48)
      val padH = dp(context, 16)
      val padV = dp(context, 12)
      setPadding(padH, padV, padH, padV)
      background = rippleBackground(context, fillColor, rippleColor, 14f, strokeColor)
      stateListAnimator = null
      contentDescription = contentDescriptionText
      setOnClickListener { onClick() }
    }
  }

  fun hairlineDivider(context: Context): View {
    return View(context).apply {
      setBackgroundColor(color(context, R.color.app_border))
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        dp(context, 1).coerceAtLeast(1),
      )
    }
  }
}
