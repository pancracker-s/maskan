package app.maskan.chat.webui

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.io.IOException
import java.net.ServerSocket

/**
 * Luna WebUI Service — embedded HTTP server that lets you control Luna
 * from any browser on the same network. Runs as a foreground service
 * so it stays alive while you're away from the app.
 */
class WebUiService : Service() {

    private var serverSocket: ServerSocket? = null
    private var serverThread: Thread? = null
    private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            startWebServer()
            startForeground(1, buildNotification("Luna WebUI", "Remote control server running"))
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopWebServer()
        super.onDestroy()
    }

    private fun startWebServer() {
        isRunning = true
        serverThread = thread(start = true) {
            try {
                serverSocket = ServerSocket(8080)
                while (isRunning && !serverSocket!!.isClosed) {
                    val socket = serverSocket!!.accept()
                    thread(start = true) {
                        handleConnection(socket)
                    }
                }
            } catch (e: IOException) {
                if (isRunning) e.printStackTrace()
            }
        }
    }

    private fun stopWebServer() {
        isRunning = false
        try { serverSocket?.close() } catch (_: Exception) {}
        serverThread?.interrupt()
    }

    private fun handleConnection(socket: java.net.Socket) {
        try {
            val input = socket.inputStream.bufferedReader()
            val output = socket.outputStream.printWriter()

            // Read the HTTP request line
            val requestLine = input.readLine() ?: return
            val parts = requestLine.split(" ")
            if (parts.size < 2) return

            val path = parts[1]

            // Build response
            val body = when (path) {
                "/" -> htmlIndex()
                "/status" -> statusJson()
                else -> notFoundHtml()
            }

            output.println("HTTP/1.1 200 OK")
            output.println("Content-Type: ${if (path == "/status") "application/json" else "text/html"}")
            output.println("Content-Length: ${body.byteCount()}")
            output.println("Connection: close")
            output.println()
            output.print(body)
            output.flush()

            socket.close()
        } catch (_: Exception) {
            try { socket.close() } catch (_: Exception) {}
        }
    }

    private fun htmlIndex(): String {
        return """
        <!DOCTYPE html>
        <html><head><title>Luna WebUI</title></head>
        <body style="font-family:sans-serif;background:#1a0a2e;color:#e8d5f7;padding:2rem">
        <h1>🌛 Luna WebUI</h1>
        <p>Control Luna from any browser on this network.</p>
        <p><strong>Status:</strong> <span id="status">Checking…</span></p>
        <button onclick="checkStatus()">Refresh Status</button>
        <script>
        async function checkStatus() {
          try {
            const r = await fetch('/status')
            const d = await r.json()
            document.getElementById('status').textContent = JSON.stringify(d)
          } catch (e) {
            document.getElementById('status').textContent = 'Offline'
          }
        }
        checkStatus()
        </script>
        </body></html>
        """.trimIndent()
    }

    private fun statusJson(): String {
        return "{"status":"online","app":"Luna","version":"3.0.0-luna"}"
    }

    private fun notFoundHtml(): String {
        return "<html><body><h1>404 Not Found</h1></body></html>"
    }

    private fun buildNotification(title: String, text: String): androidx.core.app.Notification {
        val channelId = "luna_webui_channel"
        val manager = NotificationManagerCompat.from(this)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                android.app.NotificationChannel(channelId, "Luna WebUI", android.app.NotificationManager.IMPORTANCE_LOW)
            )
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
    }
}
