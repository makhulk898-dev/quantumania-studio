package com.example.data

import com.example.data.ProjectType
import com.example.data.QuantumProject

object PlatformExporter {
    const val BOSS_NAME = "M Asif"
    const val BOSS_EMAIL = "makhulk898@gmail.com"

    fun fileNameFor(project: QuantumProject, target: TargetPlatform): String {
        val safeBase = project.name.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "quantumania_app" }
            .take(40)
        return when (target) {
            TargetPlatform.ANDROID -> "${safeBase}_android.kt"
            TargetPlatform.WINDOWS -> "${safeBase}_windows.py"
            TargetPlatform.LINUX -> "${safeBase}_linux.py"
            TargetPlatform.MACOS -> "${safeBase}_macos.py"
            TargetPlatform.WEB -> "${safeBase}_web.html"
            TargetPlatform.CROSS_PLATFORM -> "${safeBase}_all_platforms.txt"
        }
    }

    fun mimeTypeFor(target: TargetPlatform): String = when (target) {
        TargetPlatform.WEB -> "text/html"
        TargetPlatform.WINDOWS,
        TargetPlatform.LINUX,
        TargetPlatform.MACOS -> "text/x-python"
        else -> "text/plain"
    }

    fun generateScaffold(project: QuantumProject, target: TargetPlatform): String {
        return when (target) {
            TargetPlatform.ANDROID -> generateAndroidCompose(project)
            TargetPlatform.WINDOWS,
            TargetPlatform.LINUX,
            TargetPlatform.MACOS -> generateDesktopPython(project, target)
            TargetPlatform.WEB -> generateWebHtml(project)
            TargetPlatform.CROSS_PLATFORM -> generateCrossPlatformBundle(project)
        }
    }

    private fun generateAndroidCompose(p: QuantumProject): String = buildString {
        appendLine("// Quantumania Export — Android (Jetpack Compose)")
        appendLine("// Created with Boss $BOSS_NAME ($BOSS_EMAIL)")
        appendLine("package com.quantumania.exported")
        appendLine("")
        appendLine("import androidx.compose.foundation.layout.*")
        appendLine("import androidx.compose.material3.*")
        appendLine("import androidx.compose.runtime.*")
        appendLine("import androidx.compose.ui.Modifier")
        appendLine("import androidx.compose.ui.unit.dp")
        appendLine("")
        appendLine("@Composable")
        appendLine("fun ExportedAppScreen() {")
        appendLine("    var counter by remember { mutableIntStateOf(0) }")
        appendLine("    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {")
        appendLine("        Text(\"${p.name.replace("\"", "'")}\", style = MaterialTheme.typography.headlineMedium)")
        appendLine("        Text(\"Type: ${p.typeEnum.label} • Engine: ${p.dimensionEnum.badge} • Gravity: ${p.gravity}\")")
        if (p.widgets.isNotEmpty()) {
            p.widgets.forEach { w ->
                when (w.typeEnum) {
                    WidgetType.BUTTON -> appendLine("        Button(onClick = { counter++ }) { Text(\"${w.label.replace("\"", "'")}\") }")
                    WidgetType.COUNTER -> appendLine("        Text(\"${w.label.replace("\"", "'")}: \$counter\")")
                    else -> appendLine("        Text(\"${w.label.replace("\"", "'")}\")")
                }
            }
        } else {
            appendLine("        Text(\"Scene Nodes: ${p.nodes.size} • Logic Rules: ${p.rules.size}\")")
        }
        appendLine("    }")
        appendLine("}")
    }

    private fun generateDesktopPython(p: QuantumProject, target: TargetPlatform): String = buildString {
        appendLine("# Quantumania Export — ${target.label} Desktop App")
        appendLine("# Runs natively on Windows PC, Linux, and macOS (Python 3 + Tkinter)")
        appendLine("# Created with Boss $BOSS_NAME ($BOSS_EMAIL)")
        appendLine("import tkinter as tk")
        appendLine("")
        appendLine("APP_NAME = \"${p.name.replace("\"", "'")}\"")
        appendLine("BG_COLOR = \"${p.bgColorHex}\"")
        appendLine("ACCENT = \"${p.accentColorHex}\"")
        appendLine("ENGINE = \"${p.dimensionEnum.badge}\"")
        appendLine("TYPE = \"${p.typeEnum.name}\"")
        appendLine("")
        appendLine("root = tk.Tk()")
        appendLine("root.title(f\"{APP_NAME} — Quantumania ({ENGINE})\")")
        appendLine("root.geometry(\"900x600\")")
        appendLine("root.configure(bg=BG_COLOR)")
        appendLine("")
        appendLine("counter = tk.IntVar(value=0)")
        appendLine("tk.Label(root, text=APP_NAME, fg=\"#F1F5FF\", bg=BG_COLOR, font=(\"Arial\", 22, \"bold\")).pack(pady=14)")
        if (p.typeEnum == ProjectType.GAME) {
            appendLine("canvas = tk.Canvas(root, width=760, height=400, bg=BG_COLOR, highlightthickness=1, highlightbackground=ACCENT)")
            appendLine("canvas.pack(pady=10)")
            p.nodes.take(12).forEach { n ->
                val cx = (380 + n.x * 48).toInt()
                val cy = (200 - n.y * 42).toInt()
                val hw = (n.scaleX * 22).toInt().coerceAtLeast(10)
                val hh = (n.scaleY * 22).toInt().coerceAtLeast(10)
                appendLine("canvas.create_rectangle(${cx - hw}, ${cy - hh}, ${cx + hw}, ${cy + hh}, fill=\"${n.colorHex}\", outline=\"white\")")
            }
        } else {
            p.widgets.take(10).forEach { w ->
                when (w.typeEnum) {
                    WidgetType.BUTTON -> appendLine("tk.Button(root, text=\"${w.label.replace("\"", "'")}\", bg=ACCENT, command=lambda: counter.set(counter.get()+1)).pack(pady=6)")
                    WidgetType.COUNTER -> appendLine("tk.Label(root, textvariable=counter, fg=ACCENT, bg=BG_COLOR, font=(\"Arial\", 26, \"bold\")).pack(pady=6)")
                    else -> appendLine("tk.Label(root, text=\"${w.label.replace("\"", "'")}\", fg=\"#9FB0D0\", bg=BG_COLOR).pack(pady=4)")
                }
            }
        }
        appendLine("root.mainloop()")
    }

    private fun generateWebHtml(p: QuantumProject): String = buildString {
        appendLine("<!DOCTYPE html>")
        appendLine("<!-- Quantumania Export — Web / HTML5 (${p.dimensionEnum.badge} ${p.typeEnum.label}) -->")
        appendLine("<!-- Creator: Boss $BOSS_NAME | Contact: $BOSS_EMAIL -->")
        appendLine("<html lang=\"en\"><head><meta charset=\"utf-8\"><title>${p.name}</title>")
        appendLine("<style>body{margin:0;background:${p.bgColorHex};color:#F1F5FF;font-family:sans-serif;text-align:center;padding:24px;}button{background:${p.accentColorHex};border:none;padding:12px 22px;border-radius:10px;font-weight:bold;cursor:pointer;margin:6px;}</style>")
        appendLine("</head><body>")
        appendLine("<h1>${p.name}</h1>")
        appendLine("<p>${p.dimensionEnum.badge} ${p.typeEnum.label} • Gravity: ${p.gravity} • Nodes: ${p.nodes.size} • Widgets: ${p.widgets.size}</p>")
        if (p.typeEnum == ProjectType.GAME) {
            appendLine("<canvas id=\"cv\" width=\"720\" height=\"420\" style=\"border:1px solid ${p.accentColorHex};border-radius:12px\"></canvas>")
            appendLine("<script>const c=document.getElementById('cv').getContext('2d');")
            p.nodes.take(15).forEach { n ->
                val cx = (360 + n.x * 46).toInt()
                val cy = (210 - n.y * 40).toInt()
                val w = (n.scaleX * 40).toInt().coerceAtLeast(14)
                val h = (n.scaleY * 40).toInt().coerceAtLeast(14)
                appendLine("c.fillStyle='${n.colorHex}';c.fillRect(${cx - w / 2},${cy - h / 2},$w,$h);")
            }
            appendLine("</script>")
        } else {
            appendLine("<h2 id=\"cnt\">0</h2>")
            appendLine("<button onclick=\"document.getElementById('cnt').innerText++\">Increment +1</button>")
        }
        appendLine("</body></html>")
    }

    private fun generateCrossPlatformBundle(p: QuantumProject): String = buildString {
        appendLine("QUANTUMANIA MULTI-PLATFORM BUILD MANIFEST")
        appendLine("Studio Boss: $BOSS_NAME ($BOSS_EMAIL)")
        appendLine("Project: ${p.name} (${p.dimensionEnum.badge} ${p.typeEnum.label})")
        appendLine("Targets: Android • Windows PC • Linux • macOS • Web")
        appendLine("Nodes: ${p.nodes.size} | UI Widgets: ${p.widgets.size} | Logic Rules: ${p.rules.size}")
        appendLine("")
        appendLine("=== 1. WEB / HTML5 (Works on PC, Linux, macOS, Mobile) ===")
        appendLine(generateWebHtml(p))
        appendLine("")
        appendLine("=== 2. DESKTOP PYTHON (Windows PC / Linux / macOS) ===")
        appendLine(generateDesktopPython(p, TargetPlatform.LINUX))
    }
}
