package com.example.saraai.commands

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import com.example.saraai.accessibility.SaraAccessibilityService
import java.util.Locale

class CommandRouter(private val context: Context) {

    private val commonAppsMap = mapOf(
        "youtube" to listOf("com.google.android.youtube"),
        "chrome" to listOf("com.android.chrome", "org.chromium.chrome"),
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "camera" to listOf("com.android.camera", "com.google.android.GoogleCamera"),
        "settings" to listOf("com.android.settings"),
        "maps" to listOf("com.google.android.apps.maps"),
        "gmail" to listOf("com.google.android.gm"),
        "calculator" to listOf("com.google.android.calculator", "com.android.calculator2"),
        "gallery" to listOf("com.google.android.apps.photos", "com.sec.android.gallery3d"),
        "photos" to listOf("com.google.android.apps.photos"),
        "instagram" to listOf("com.instagram.android"),
        "spotify" to listOf("com.spotify.music"),
        "clock" to listOf("com.google.android.deskclock", "com.sec.android.app.clockpackage"),
        "phone" to listOf("com.google.android.dialer", "com.android.dialer"),
        "messages" to listOf("com.google.android.apps.messaging", "com.android.mms")
    )

    fun executeCommand(request: CommandRequest): CommandResult {
        return try {
            when (request.type) {
                CommandType.OPEN_APP -> handleOpenApp(request.appName ?: "")
                CommandType.WEB_SEARCH -> handleWebSearch(request.query ?: "")
                CommandType.YOUTUBE_SEARCH -> handleYouTubeSearch(request.query ?: "")
                CommandType.GO_HOME -> handleGoHome()
                CommandType.GO_BACK -> handleGoBack()
                CommandType.OPEN_RECENTS -> handleOpenRecents()
                CommandType.OPEN_SETTINGS -> handleOpenSettings()
                CommandType.WIFI_SETTINGS -> handleWifiSettings()
                CommandType.BLUETOOTH_SETTINGS -> handleBluetoothSettings()
                CommandType.VOLUME_CONTROL -> handleVolumeControl(request.value)
                CommandType.CALL_CONTACT -> handleCallContact(request.contactName ?: "")
                CommandType.SEND_MESSAGE -> handleSendMessage(request.contactName, request.messageText)
                CommandType.GENERAL_AI -> CommandResult(
                    type = CommandType.GENERAL_AI,
                    spokenResponse = request.spokenAnswer ?: "I'm SARA, how can I assist you?",
                    success = true
                )
            }
        } catch (e: Exception) {
            CommandResult(
                type = request.type,
                spokenResponse = "I encountered an issue executing that command.",
                success = false,
                details = e.localizedMessage
            )
        }
    }

    private fun handleOpenApp(appName: String): CommandResult {
        if (appName.isBlank()) {
            return CommandResult(CommandType.OPEN_APP, "Which app would you like me to open?", false)
        }

        val cleanName = appName.lowercase(Locale.ROOT).trim()

        // 1. Check known app mappings
        commonAppsMap[cleanName]?.let { packageList ->
            for (pkg in packageList) {
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    val reply = if (cleanName.contains("youtube")) "Opening YouTube."
                    else if (cleanName.contains("chrome")) "Opening Chrome."
                    else "Opening $appName."
                    return CommandResult(CommandType.OPEN_APP, reply, true)
                }
            }
        }

        // 2. Query all installed packages
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        for (appInfo in packages) {
            val label = pm.getApplicationLabel(appInfo).toString().lowercase(Locale.ROOT)
            if (label.contains(cleanName) || cleanName.contains(label)) {
                val launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    return CommandResult(CommandType.OPEN_APP, "Opening ${pm.getApplicationLabel(appInfo)}.", true)
                }
            }
        }

        // 3. Fallback if app not found
        return CommandResult(
            type = CommandType.OPEN_APP,
            spokenResponse = "I couldn't find $appName on your phone.",
            success = false
        )
    }

    private fun handleWebSearch(query: String): CommandResult {
        val q = query.ifBlank { "AI news" }
        val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, q)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(intent)
            CommandResult(CommandType.WEB_SEARCH, "Searching the web for $q.", true)
        } catch (e: Exception) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(q)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
            CommandResult(CommandType.WEB_SEARCH, "Searching the web for $q.", true)
        }
    }

    private fun handleYouTubeSearch(query: String): CommandResult {
        val q = query.ifBlank { "AI developments" }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(q)}")).apply {
            setPackage("com.google.android.youtube")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(intent)
            CommandResult(CommandType.YOUTUBE_SEARCH, "Searching YouTube for $q.", true)
        } catch (e: Exception) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(q)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            CommandResult(CommandType.YOUTUBE_SEARCH, "Searching YouTube for $q.", true)
        }
    }

    private fun handleGoHome(): CommandResult {
        val activeService = SaraAccessibilityService.instance
        if (activeService != null && activeService.performHome()) {
            return CommandResult(CommandType.GO_HOME, "Going to Home screen.", true)
        }

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return CommandResult(CommandType.GO_HOME, "Going Home.", true)
    }

    private fun handleGoBack(): CommandResult {
        val activeService = SaraAccessibilityService.instance
        if (activeService != null && activeService.performBack()) {
            return CommandResult(CommandType.GO_BACK, "Going back.", true)
        }
        return CommandResult(
            CommandType.GO_BACK,
            "To go back hands-free, please enable SARA AI in Accessibility Settings.",
            false
        )
    }

    private fun handleOpenRecents(): CommandResult {
        val activeService = SaraAccessibilityService.instance
        if (activeService != null && activeService.performRecents()) {
            return CommandResult(CommandType.OPEN_RECENTS, "Opening recent apps.", true)
        }
        return CommandResult(
            CommandType.OPEN_RECENTS,
            "To view recent apps hands-free, please enable SARA AI in Accessibility Settings.",
            false
        )
    }

    private fun handleOpenSettings(): CommandResult {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return CommandResult(CommandType.OPEN_SETTINGS, "Opening Android Settings.", true)
    }

    private fun handleWifiSettings(): CommandResult {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return CommandResult(CommandType.WIFI_SETTINGS, "Opening Wi-Fi settings.", true)
    }

    private fun handleBluetoothSettings(): CommandResult {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return CommandResult(CommandType.BLUETOOTH_SETTINGS, "Opening Bluetooth settings.", true)
    }

    private fun handleVolumeControl(value: Int?): CommandResult {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val targetPercentage = value ?: 50
        val newVol = (maxVol * (targetPercentage / 100.0)).toInt().coerceIn(0, maxVol)
        
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, AudioManager.FLAG_SHOW_UI)
        return CommandResult(CommandType.VOLUME_CONTROL, "Volume set to $targetPercentage percent.", true)
    }

    private fun handleCallContact(contactName: String): CommandResult {
        val intent = if (contactName.isNotBlank() && contactName.all { it.isDigit() || it == '+' || it == ' ' }) {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactName"))
        } else {
            Intent(Intent.ACTION_DIAL)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        val target = if (contactName.isNotBlank()) contactName else "dialer"
        return CommandResult(CommandType.CALL_CONTACT, "Opening phone dialer for $target.", true)
    }

    private fun handleSendMessage(contactName: String?, messageText: String?): CommandResult {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contactName ?: ""}")).apply {
            putExtra("sms_body", messageText ?: "")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return CommandResult(CommandType.SEND_MESSAGE, "Opening message composer.", true)
    }

    /**
     * Fast local rule-based intent parser supporting English, Hindi, and Hinglish.
     * Serves as immediate responsive parser or fallback when offline/no API key.
     */
    fun parseLocalCommand(text: String): CommandRequest {
        val raw = text.lowercase(Locale.ROOT).trim()
        val clean = raw.replace("hey sara", "")
            .replace("sara", "")
            .trim()

        // 1. App Launching (English/Hindi/Hinglish)
        if (clean.contains("open youtube") || clean.contains("youtube खोलो") || clean.contains("youtube open karo")) {
            return CommandRequest(type = CommandType.OPEN_APP, appName = "YouTube")
        }
        if (clean.contains("open chrome") || clean.contains("chrome खोलो") || clean.contains("chrome open karo")) {
            return CommandRequest(type = CommandType.OPEN_APP, appName = "Chrome")
        }
        if (clean.contains("open whatsapp") || clean.contains("whatsapp खोलो")) {
            return CommandRequest(type = CommandType.OPEN_APP, appName = "WhatsApp")
        }
        if (clean.contains("open camera") || clean.contains("camera खोलो")) {
            return CommandRequest(type = CommandType.OPEN_APP, appName = "Camera")
        }
        if (clean.startsWith("open ") || clean.endsWith(" खोलो") || clean.contains(" app open")) {
            val app = clean.replace("open ", "")
                .replace(" खोलो", "")
                .replace(" app", "")
                .trim()
            if (app.isNotBlank()) {
                return CommandRequest(type = CommandType.OPEN_APP, appName = app)
            }
        }

        // 2. YouTube Search
        if (clean.contains("search youtube for") || clean.contains("youtube search કરો") || clean.contains("youtube search करो") || clean.contains("youtube पर search करो")) {
            val query = clean.replace("search youtube for", "")
                .replace("youtube search કરો", "")
                .replace("youtube search करो", "")
                .replace("youtube पर search करो", "")
                .trim()
            return CommandRequest(type = CommandType.YOUTUBE_SEARCH, query = query)
        }

        // 3. Web Search
        if (clean.startsWith("search the web for") || clean.startsWith("search for") || clean.contains("google search") || clean.contains("khojo")) {
            val query = clean.replace("search the web for", "")
                .replace("search for", "")
                .replace("google search", "")
                .replace("khojo", "")
                .trim()
            return CommandRequest(type = CommandType.WEB_SEARCH, query = query)
        }

        // 4. Navigation
        if (clean.contains("go home") || clean.contains("home screen") || clean.contains("home screen पर जाओ")) {
            return CommandRequest(type = CommandType.GO_HOME)
        }
        if (clean.contains("go back") || clean.contains("back जाओ") || clean.contains("peeche karo")) {
            return CommandRequest(type = CommandType.GO_BACK)
        }
        if (clean.contains("show recent apps") || clean.contains("recent apps") || clean.contains("recents")) {
            return CommandRequest(type = CommandType.OPEN_RECENTS)
        }

        // 5. Settings / Connectivity
        if (clean.contains("wifi") || clean.contains("wi-fi")) {
            return CommandRequest(type = CommandType.WIFI_SETTINGS)
        }
        if (clean.contains("bluetooth") || clean.contains("ब्लूटूथ")) {
            return CommandRequest(type = CommandType.BLUETOOTH_SETTINGS)
        }
        if (clean.contains("settings") || clean.contains("सेटिंग्स")) {
            return CommandRequest(type = CommandType.OPEN_SETTINGS)
        }

        // 6. Volume Control
        if (clean.contains("volume") || clean.contains("आवाज़")) {
            val digits = clean.filter { it.isDigit() }
            val volVal = digits.toIntOrNull() ?: 50
            return CommandRequest(type = CommandType.VOLUME_CONTROL, value = volVal)
        }

        // 7. Time / Weather / Jokes
        if (clean.contains("what time") || clean.contains("समय") || clean.contains("kitne baje")) {
            val currentTime = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())
            return CommandRequest(type = CommandType.GENERAL_AI, spokenAnswer = "The current time is $currentTime.")
        }
        if (clean.contains("weather") || clean.contains("मौसम")) {
            return CommandRequest(type = CommandType.WEB_SEARCH, query = "current weather report")
        }
        if (clean.contains("joke") || clean.contains("चुटकुला")) {
            val jokes = listOf(
                "Why don't scientists trust atoms? Because they make up everything!",
                "What do you call a fake noodle? An impasta!",
                "एक आलसी लड़के ने भगवान से कहा: प्रभु, कुछ ऐसा कर दो कि सब घर वाले मेरी बात सुनें! भगवान बोले: बेटा, तुम SARA AI बन जाओ!"
            )
            return CommandRequest(type = CommandType.GENERAL_AI, spokenAnswer = jokes.random())
        }

        // Default to General AI
        return CommandRequest(type = CommandType.GENERAL_AI)
    }
}
