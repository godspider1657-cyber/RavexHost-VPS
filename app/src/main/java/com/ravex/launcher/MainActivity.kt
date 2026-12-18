package com.ravex.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 24)
    private val panel = Color.rgb(18, 27, 44)
    private val panel2 = Color.rgb(25, 37, 58)
    private val blue = Color.rgb(57, 148, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 174, 195)
    private lateinit var body: LinearLayout
    private lateinit var status: TextView
    private var selectedVersion = "1.21.4"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(14))
        }
        header.addView(label("RAVEX  /  ANDROID", 12f, blue, true))
        header.addView(label("Launcher", 28f, white, true))
        outer.addView(header)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(4), dp(18), dp(12))
        }
        outer.addView(ScrollView(this).apply { addView(body) },
            LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(8), dp(6), dp(8))
            setBackgroundColor(Color.rgb(13, 20, 34))
        }
        listOf("Home", "Versions", "Mods", "Settings").forEach { item ->
            val b = Button(this).apply {
                text = item
                textSize = 11f
                isAllCaps = false
                setTextColor(white)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { showPage(item) }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        outer.addView(nav)
        setContentView(outer)
        showPage("Home")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(s: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = s; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = GradientDrawable().apply {
            setColor(panel); cornerRadius = dp(16).toFloat()
        }
    }
    private fun addGap(h: Int = 12) {
        body.addView(Space(this), LinearLayout.LayoutParams(1, dp(h)))
    }
    private fun heading(s: String) {
        body.addView(label(s.uppercase(), 12f, muted, true))
        addGap(8)
    }
    private fun action(s: String, onClick: () -> Unit) {
        val b = Button(this).apply {
            text = s; isAllCaps = false; textSize = 14f; setTextColor(white)
            background = GradientDrawable().apply {
                setColor(blue); cornerRadius = dp(12).toFloat()
            }
            setOnClickListener { onClick() }
        }
        body.addView(b, LinearLayout.LayoutParams(-1, dp(50)))
    }
    private fun note(s: String) {
        body.addView(label(s, 12f, muted).apply { setPadding(0, dp(8), 0, dp(4)) })
    }
    private fun showPage(page: String) {
        body.removeAllViews()
        when (page) {
            "Home" -> home()
            "Versions" -> versions()
            "Mods" -> mods()
            else -> settings()
        }
    }
    private fun home() {
        body.addView(card().apply {
            addView(label("WELCOME TO RAVEX", 12f, blue, true))
            addView(label("Your next world starts here.", 21f, white, true).apply {
                setPadding(0, dp(10), 0, dp(8))
            })
            addView(label("A custom Android launcher interface for Minecraft Java Edition.", 13f, muted))
        })
        addGap(16)
        heading("Selected game version")
        body.addView(card().apply {
            addView(label("Minecraft Java", 15f, white, true))
            addView(label(selectedVersion, 23f, blue, true).apply { setPadding(0, dp(8), 0, dp(4)) })
            addView(label("Change this in the Versions tab.", 12f, muted))
        })
        addGap(16)
        action("PLAY  •  ENGINE NOT CONNECTED") {
            status.text = "Launcher engine is not connected yet. No game has been started."
            Toast.makeText(this, "Minecraft engine is not connected yet", Toast.LENGTH_LONG).show()
        }
        addGap(10)
        status = label("Prototype build 0.2.0 — interface preview.", 12f, muted)
        body.addView(status)
        addGap(18)
        heading("Launcher modules")
        listOf("Microsoft account integration — pending",
            "Java runtime and game engine — pending",
            "Mod loader integration — pending",
            "Game file management — pending").forEach { s ->
            body.addView(card().apply { addView(label(s, 13f, white)) })
            addGap(8)
        }
    }
    private fun versions() {
        heading("Minecraft versions")
        note("Choose a version for the launcher interface.")
        listOf("1.21.4", "1.21.1", "1.20.4", "1.20.1", "1.19.4").forEach { v ->
            val row = card()
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.addView(label("Minecraft $v", 15f, white, true),
                LinearLayout.LayoutParams(0, -2, 1f))
            val b = Button(this).apply {
                text = if (selectedVersion == v) "Selected" else "Select"
                isAllCaps = false
                setTextColor(white)
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue))
                setOnClickListener {
                    selectedVersion = v
                    showPage("Versions")
                    Toast.makeText(this@MainActivity, "$v selected", Toast.LENGTH_SHORT).show()
                }
            }
            row.addView(b)
            body.addView(row); addGap(8)
        }
        note("This selector currently stores a local UI choice only. It does not download game files.")
    }
    private fun mods() {
        heading("Mods and mod loaders")
        body.addView(card().apply {
            addView(label("Mod management", 18f, white, true))
            addView(label("This section is prepared for future Fabric and Forge support.", 13f, muted)
                .apply { setPadding(0, dp(8), 0, 0) })
        })
        addGap(12)
        listOf("Fabric", "Forge", "Resource packs", "Shader packs").forEach { item ->
            body.addView(card().apply {
                addView(label(item, 15f, white, true))
                addView(label("Integration not yet available", 12f, muted).apply {
                    setPadding(0, dp(5), 0, 0)
                })
            })
            addGap(8)
        }
    }
    private fun settings() {
        heading("Launcher settings")
        body.addView(card().apply {
            addView(label("Ravex Launcher", 18f, white, true))
            addView(label("Version 0.2.0 • Android", 13f, muted).apply {
                setPadding(0, dp(6), 0, 0)
            })
        })
        addGap(12)
        listOf("Account: Not signed in", "Java runtime: Not configured",
            "Game directory: Not configured", "Memory allocation: Not available yet").forEach { item ->
            body.addView(card().apply { addView(label(item, 14f, white)) })
            addGap(8)
        }
        note("Account sign-in and runtime settings will be added with the launcher engine.")
    }
}
