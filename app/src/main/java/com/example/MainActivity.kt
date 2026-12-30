package com.example

import android.app.Activity
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.UiKit.actionButton
import com.example.UiKit.card
import com.example.UiKit.color
import com.example.UiKit.dp
import com.example.UiKit.hairlineDivider
import com.example.UiKit.horizontalContainer
import com.example.UiKit.label
import com.example.UiKit.roundedRect
import com.example.UiKit.verticalContainer

/**
 * Pure native Android Activity with zero Jetpack, Compose, or AndroidX dependencies.
 * Follows the system dark/light theme, runs completely offline, and keeps state strictly in RAM.
 */
class MainActivity : Activity() {

  private lateinit var counterState: CounterState
  private lateinit var counterValueView: TextView
  private lateinit var decrementButton: Button
  private lateinit var resetButton: Button

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Restore counter strictly from RAM across configuration changes (no disk/Bundle writes).
    counterState = (lastNonConfigurationInstance as? CounterState) ?: CounterState()

    val runtimeInfo = readRuntimeInfo()
    configureEdgeToEdge(runtimeInfo.isDarkTheme)

    val rootView = buildContentView(runtimeInfo)
    setContentView(rootView)
    syncCounterUi(animate = false)
  }

  @Suppress("DEPRECATION")
  override fun onRetainNonConfigurationInstance(): Any {
    return counterState
  }

  private fun readRuntimeInfo(): AppRuntimeInfo {
    val packageInfo = readPackageInfo()
    val versionCode =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        packageInfo?.longVersionCode ?: BuildConfig.VERSION_CODE.toLong()
      } else {
        @Suppress("DEPRECATION")
        packageInfo?.versionCode?.toLong() ?: BuildConfig.VERSION_CODE.toLong()
      }
    val versionName = formatVersionName(packageInfo?.versionName ?: BuildConfig.VERSION_NAME, versionCode)
    val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    val isDarkTheme = nightModeFlags == Configuration.UI_MODE_NIGHT_YES

    return AppRuntimeInfo(
      versionName = versionName,
      versionCode = versionCode,
      applicationId = packageName,
      apiLevel = Build.VERSION.SDK_INT,
      androidRelease = Build.VERSION.RELEASE ?: "?",
      buildType = BuildConfig.BUILD_TYPE,
      isDarkTheme = isDarkTheme,
    )
  }

  private fun readPackageInfo(): PackageInfo? {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
      } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
      }
    } catch (_: PackageManager.NameNotFoundException) {
      null
    }
  }

  private fun configureEdgeToEdge(isDarkTheme: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        @Suppress("DEPRECATION")
        window.setDecorFitsSystemWindows(false)
      }
      window.decorView.post {
        val controller = window.insetsController ?: return@post
        val appearance =
          if (isDarkTheme) 0
          else WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        controller.setSystemBarsAppearance(
          appearance,
          WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
        )
      }
    } else {
      @Suppress("DEPRECATION")
      window.statusBarColor = Color.TRANSPARENT
      @Suppress("DEPRECATION")
      window.navigationBarColor = Color.TRANSPARENT
      @Suppress("DEPRECATION")
      var flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
      if (!isDarkTheme) {
        @Suppress("DEPRECATION")
        flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          @Suppress("DEPRECATION")
          flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
      }
      @Suppress("DEPRECATION")
      window.decorView.systemUiVisibility = flags
    }
  }

  private fun buildContentView(info: AppRuntimeInfo): View {
    val bgColor = color(this, R.color.app_bg)
    val scrollView = ScrollView(this).apply {
      setBackgroundColor(bgColor)
      isFillViewport = true
      clipToPadding = false
    }

    val outerWrapper = FrameLayout(this).apply {
      setBackgroundColor(bgColor)
    }

    val basePadH = dp(this, 20)
    val basePadTop = dp(this, 20)
    val basePadBottom = dp(this, 28)
    outerWrapper.setPadding(basePadH, basePadTop, basePadH, basePadBottom)

    scrollView.setOnApplyWindowInsetsListener { _, insets ->
      val leftInset: Int
      val topInset: Int
      val rightInset: Int
      val bottomInset: Int
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bars = insets.getInsets(
          WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
        )
        leftInset = bars.left
        topInset = bars.top
        rightInset = bars.right
        bottomInset = bars.bottom
      } else {
        @Suppress("DEPRECATION")
        leftInset = insets.systemWindowInsetLeft
        @Suppress("DEPRECATION")
        topInset = insets.systemWindowInsetTop
        @Suppress("DEPRECATION")
        rightInset = insets.systemWindowInsetRight
        @Suppress("DEPRECATION")
        bottomInset = insets.systemWindowInsetBottom
      }
      outerWrapper.setPadding(
        basePadH + leftInset,
        basePadTop + topInset,
        basePadH + rightInset,
        basePadBottom + bottomInset,
      )
      insets
    }

    val contentColumn = verticalContainer(this).apply {
      val maxWidthPx = dp(this@MainActivity, 600)
      layoutParams = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT,
        FrameLayout.LayoutParams.WRAP_CONTENT,
        Gravity.CENTER_HORIZONTAL,
      )
      addOnLayoutChangeListener { view, left, _, right, _, _, _, _, _ ->
        val width = right - left
        if (width > maxWidthPx) {
          val extra = (width - maxWidthPx) / 2
          view.setPadding(extra, 0, extra, 0)
        } else if (view.paddingLeft != 0 || view.paddingRight != 0) {
          view.setPadding(0, 0, 0, 0)
        }
      }
    }

    // 1. Header + Version Pill
    contentColumn.addView(buildHeader(info))
    contentColumn.addView(spacer(24))

    // 2. Template Guarantees (2x2 Grid)
    contentColumn.addView(sectionHeading(getString(R.string.section_status)))
    contentColumn.addView(spacer(10))
    contentColumn.addView(buildStatusGrid(info))
    contentColumn.addView(spacer(24))

    // 3. Interactive RAM-Only Counter Card
    contentColumn.addView(sectionHeading(getString(R.string.section_counter)))
    contentColumn.addView(spacer(10))
    contentColumn.addView(buildCounterCard())
    contentColumn.addView(spacer(24))

    // 4. App & Device Info Card
    contentColumn.addView(sectionHeading(getString(R.string.section_app_info)))
    contentColumn.addView(spacer(10))
    contentColumn.addView(buildAppInfoCard(info))
    contentColumn.addView(spacer(12))

    val note = label(
      context = this,
      text = getString(R.string.app_info_note),
      sizeSp = 12f,
      textColor = color(this, R.color.app_text_secondary),
    ).apply {
      setLineSpacing(dp(this@MainActivity, 2).toFloat(), 1.15f)
      gravity = Gravity.CENTER_HORIZONTAL
    }
    contentColumn.addView(note)

    outerWrapper.addView(contentColumn)
    scrollView.addView(outerWrapper)
    return scrollView
  }

  private fun buildHeader(info: AppRuntimeInfo): View {
    val row = horizontalContainer(this, Gravity.CENTER_VERTICAL).apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
    }

    val titleStack = verticalContainer(this).apply {
      layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }

    titleStack.addView(
      label(
        context = this,
        text = getString(R.string.app_name),
        sizeSp = 30f,
        textColor = color(this, R.color.app_text_primary),
        bold = true,
        letterSpacingEm = -0.02f,
      ),
    )
    titleStack.addView(spacer(4))
    titleStack.addView(
      label(
        context = this,
        text = getString(R.string.template_subtitle),
        sizeSp = 14f,
        textColor = color(this, R.color.app_text_secondary),
      ),
    )

    val versionPill = label(
      context = this,
      text = getString(R.string.version_pill_format, info.versionName, info.versionCode),
      sizeSp = 14f,
      textColor = color(this, R.color.app_accent_text),
      bold = true,
      tabularNums = true,
    ).apply {
      background = roundedRect(
        context = this@MainActivity,
        fillColor = color(this@MainActivity, R.color.app_accent_soft),
        radiusDp = 999f,
        strokeColor = color(this@MainActivity, R.color.app_accent),
      )
      setPadding(dp(this@MainActivity, 14), dp(this@MainActivity, 8), dp(this@MainActivity, 14), dp(this@MainActivity, 8))
      contentDescription = getString(R.string.cd_app_version, info.versionName, info.versionCode)
    }

    row.addView(titleStack)
    row.addView(versionPill)
    return row
  }

  private fun sectionHeading(title: String): TextView {
    return label(
      context = this,
      text = title.uppercase(),
      sizeSp = 11.5f,
      textColor = color(this, R.color.app_text_secondary),
      bold = true,
      letterSpacingEm = 0.08f,
    )
  }

  private fun buildStatusGrid(info: AppRuntimeInfo): View {
    val grid = verticalContainer(this)
    val gap = dp(this, 10)

    val themeValue =
      if (info.isDarkTheme) getString(R.string.theme_mode_dark)
      else getString(R.string.theme_mode_light)

    val firstRow = horizontalContainer(this, Gravity.TOP)
    firstRow.addView(
      statusTile(getString(R.string.status_offline_title), getString(R.string.status_offline_value)),
      weightedParams(marginEnd = gap / 2),
    )
    firstRow.addView(
      statusTile(getString(R.string.status_storage_title), getString(R.string.status_storage_value)),
      weightedParams(marginStart = gap / 2),
    )

    val secondRow = horizontalContainer(this, Gravity.TOP)
    secondRow.addView(
      statusTile(getString(R.string.status_deps_title), getString(R.string.status_deps_value)),
      weightedParams(marginEnd = gap / 2),
    )
    secondRow.addView(
      statusTile(getString(R.string.status_theme_title), themeValue),
      weightedParams(marginStart = gap / 2),
    )

    grid.addView(firstRow)
    grid.addView(spacer(10))
    grid.addView(secondRow)
    return grid
  }

  private fun statusTile(title: String, detail: String): View {
    return card(this, paddingDp = 14, radiusDp = 16f).apply {
      val headerRow = horizontalContainer(this@MainActivity, Gravity.CENTER_VERTICAL)
      val dot = View(this@MainActivity).apply {
        val size = dp(this@MainActivity, 8)
        layoutParams = LinearLayout.LayoutParams(size, size).apply {
          marginEnd = dp(this@MainActivity, 8)
        }
        background = roundedRect(this@MainActivity, color(this@MainActivity, R.color.app_accent), 999f)
      }
      headerRow.addView(dot)
      headerRow.addView(
        label(
          context = this@MainActivity,
          text = title,
          sizeSp = 15f,
          textColor = color(this@MainActivity, R.color.app_text_primary),
          bold = true,
        ),
      )

      addView(headerRow)
      addView(spacer(6))
      addView(
        label(
          context = this@MainActivity,
          text = detail,
          sizeSp = 12.5f,
          textColor = color(this@MainActivity, R.color.app_text_secondary),
        ),
      )
    }
  }

  private fun buildCounterCard(): View {
    val container = card(this, paddingDp = 20, radiusDp = 20f).apply {
      gravity = Gravity.CENTER_HORIZONTAL
    }

    counterValueView = label(
      context = this,
      text = "0",
      sizeSp = 60f,
      textColor = color(this, R.color.app_text_primary),
      bold = true,
      letterSpacingEm = -0.03f,
      tabularNums = true,
    ).apply {
      gravity = Gravity.CENTER
    }
    container.addView(counterValueView)
    container.addView(spacer(8))

    container.addView(
      label(
        context = this,
        text = getString(R.string.counter_hint),
        sizeSp = 13f,
        textColor = color(this, R.color.app_text_secondary),
      ).apply {
        gravity = Gravity.CENTER
        setLineSpacing(dp(this@MainActivity, 2).toFloat(), 1.15f)
      },
    )
    container.addView(spacer(20))

    val buttonsRow = horizontalContainer(this, Gravity.CENTER_VERTICAL).apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
    }

    decrementButton = actionButton(
      context = this,
      text = getString(R.string.action_decrement),
      fillColor = color(this, R.color.app_surface_elevated),
      textColor = color(this, R.color.app_text_primary),
      rippleColor = color(this, R.color.app_ripple),
      strokeColor = color(this, R.color.app_border),
      contentDescriptionText = getString(R.string.cd_decrement_counter),
    ) {
      counterState.decrement()
      syncCounterUi(animate = true)
    }

    val incrementButton = actionButton(
      context = this,
      text = getString(R.string.action_increment),
      fillColor = color(this, R.color.app_accent),
      textColor = color(this, R.color.app_on_accent),
      rippleColor = 0x33FFFFFF,
      contentDescriptionText = getString(R.string.cd_increment_counter),
    ) {
      counterState.increment()
      syncCounterUi(animate = true)
    }

    buttonsRow.addView(decrementButton, weightedParams(marginEnd = dp(this, 6)))
    buttonsRow.addView(incrementButton, weightedParams(marginStart = dp(this, 6)))
    container.addView(buttonsRow)

    container.addView(spacer(10))

    resetButton = actionButton(
      context = this,
      text = getString(R.string.action_reset),
      fillColor = Color.TRANSPARENT,
      textColor = color(this, R.color.app_text_secondary),
      rippleColor = color(this, R.color.app_ripple),
      contentDescriptionText = getString(R.string.cd_reset_counter),
    ) {
      counterState.reset()
      syncCounterUi(animate = true)
    }.apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
    }
    container.addView(resetButton)

    return container
  }

  private fun buildAppInfoCard(info: AppRuntimeInfo): View {
    val infoCard = card(this, paddingDp = 16, radiusDp = 18f)
    val rows = listOf(
      getString(R.string.label_version_name) to info.versionName,
      getString(R.string.label_version_code) to info.versionCode.toString(),
      getString(R.string.label_package) to info.applicationId,
      getString(R.string.label_android_api) to
        getString(R.string.api_level_format, info.apiLevel, info.androidRelease),
      getString(R.string.label_build_type) to info.buildType,
      getString(R.string.label_runtime) to getString(R.string.runtime_value),
    )

    rows.forEachIndexed { index, (key, value) ->
      infoCard.addView(infoRow(key, value))
      if (index < rows.lastIndex) {
        infoCard.addView(hairlineDivider(this))
      }
    }
    return infoCard
  }

  private fun infoRow(key: String, value: String): View {
    return horizontalContainer(this, Gravity.CENTER_VERTICAL).apply {
      setPadding(0, dp(this@MainActivity, 12), 0, dp(this@MainActivity, 12))
      addView(
        label(
          context = this@MainActivity,
          text = key,
          sizeSp = 13.5f,
          textColor = color(this@MainActivity, R.color.app_text_secondary),
        ),
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.44f),
      )
      addView(
        label(
          context = this@MainActivity,
          text = value,
          sizeSp = 13.5f,
          textColor = color(this@MainActivity, R.color.app_text_primary),
          bold = true,
          tabularNums = true,
        ).apply {
          gravity = Gravity.END
        },
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.56f),
      )
    }
  }

  private fun syncCounterUi(animate: Boolean) {
    val current = counterState.count
    counterValueView.text = current.toString()

    val canDecrease = current > 0
    decrementButton.isEnabled = canDecrease
    decrementButton.alpha = if (canDecrease) 1f else 0.4f

    resetButton.isEnabled = canDecrease
    resetButton.alpha = if (canDecrease) 1f else 0.4f

    if (animate) {
      counterValueView.animate().cancel()
      counterValueView.scaleX = 1.09f
      counterValueView.scaleY = 1.09f
      counterValueView.animate()
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(180L)
        .setInterpolator(OvershootInterpolator(1.6f))
        .start()
    }
  }

  private fun spacer(heightDp: Int): View {
    return View(this).apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        dp(this@MainActivity, heightDp),
      )
    }
  }

  private fun weightedParams(marginStart: Int = 0, marginEnd: Int = 0): LinearLayout.LayoutParams {
    return LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
      this.marginStart = marginStart
      this.marginEnd = marginEnd
    }
  }
}
