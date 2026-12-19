private fun parseLine(line: String) {
    val clean = line.trim()
    if (clean.isEmpty()) return
    if (clean.startsWith("add device")) return
    if (clean.startsWith("name:")) return
    if (clean.contains("EV_SYN")) return

    InputState.lastRawEvent = clean

    val parts = clean.split(Regex("\\s+"))
    val typeIdx = parts.indexOfFirst { it == "EV_KEY" || it == "EV_REL" || it == "EV_ABS" }
    if (typeIdx < 0) return

    val type = parts[typeIdx]
    val code = parts.getOrNull(typeIdx + 1) ?: return
    val value = parts.getOrNull(typeIdx + 2) ?: return

    val isDown = value == "DOWN" || value == "1" || value == "00000001"

    if (type == "EV_KEY") {
        when (code) {
            "BTN_LEFT" -> onMouseLeft(isDown)
            "BTN_RIGHT" -> onMouseRight(isDown)
            "BTN_MIDDLE" -> onMouseMiddle(isDown)
            "BTN_SIDE" -> onMouseSide1(isDown)
            "BTN_EXTRA" -> onMouseSide2(isDown)
            "BTN_MOUSE" -> onMouseLeft(isDown)
            else -> if (code.startsWith("KEY_")) {
                val kc = InputState.kernelCodeToAndroidKey(code)
                if (kc != null) onKeyEvent(kc, isDown)
            }
        }
    } else if (type == "EV_REL") {
        if (code == "REL_WHEEL" || code == "REL_WHEEL_HI_RES") {
            when (value) {
                "1", "00000001", "120", "00000078" -> onScroll(true)
                "-1", "ffffffff", "-120", "ffffff88" -> onScroll(false)
            }
        }
    }
}
