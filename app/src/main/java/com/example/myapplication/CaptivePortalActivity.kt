import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat

class CaptivePortalActivity : AppCompatActivity() {
    private var webView: WebView? = null
    private var loginSuccessful = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_captive_portal)

        webView = findViewById<WebView>(R.id.webView)
        webView.getSettings().javaScriptEnabled = true

        // WebViewClient with auto-login and redirect detection
        webView.setWebViewClient(object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap) {
                // Check for redirect (Assuming successful login redirects to another page)
                if (url.startsWith("https://www.example.com")) {  // Change this URL to your portal's redirect URL
                    loginSuccessful = true
                    showLoginSuccess()
                    finish() // Close CaptivePortalActivity
                }
                super.onPageStarted(view, url, favicon)
            }

            override fun onPageFinished(view: WebView, url: String) {
                val sharedPreferences = getSharedPreferences("NetworkLogin", MODE_PRIVATE)
                val username = sharedPreferences.getString("username", "")
                val password = sharedPreferences.getString("password", "")

                val jsCode = "javascript:(function() {" +
                        "var usernameField = document.querySelector('input[name=\"username\"]');" +
                        "var passwordField = document.querySelector('input[name=\"password\"]');" +
                        "var connectButton = document.querySelector('input[type=\"submit\"]');" +
                        "if (usernameField) usernameField.value = '" + username + "';" +
                        "if (passwordField) passwordField.value = '" + password + "';" +
                        "if (connectButton) connectButton.click();" +
                        "})()"
                view.evaluateJavascript(jsCode, null)

                // If login failed (Assuming unsuccessful login stays on the same page)
                if (!loginSuccessful && url == "http://172.16.2.1:1000/") {  // Change to your login page URL
                    showLoginFailed()
                }

                super.onPageFinished(view, url)
            }
        })

        webView.loadUrl("http://172.16.2.1:1000/") // Change to your login page URL
    }

    private fun showLoginSuccess() {
        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
        showNotification("Login Successful", "You are now connected to the network.")
    }

    private fun showLoginFailed() {
        Toast.makeText(this, "Login Failed! Try Again.", Toast.LENGTH_SHORT).show()
        showNotification("Login Failed", "Authentication failed. Please check your credentials.")
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "captive_portal_notifications"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Captive Portal Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val builder: NotificationCompat.Builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification) // Ensure you have this icon in res/drawable
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)

        notificationManager.notify(1, builder.build())
    }
}