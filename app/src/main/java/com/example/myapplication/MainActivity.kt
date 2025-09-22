package com.example.yourapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var saveCredentialsButton: Button
    private lateinit var clearCredentialsButton: Button
    private lateinit var loginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI elements
        usernameEditText = findViewById(R.id.usernameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        saveCredentialsButton = findViewById(R.id.saveCredentialsButton)
        clearCredentialsButton = findViewById(R.id.clearCredentialsButton)
        loginButton = findViewById(R.id.loginButton)

        // Load saved credentials
        loadCredentials()

        // Button Click Listeners
        saveCredentialsButton.setOnClickListener { saveCredentials() }
        clearCredentialsButton.setOnClickListener { clearCredentials() }
        loginButton.setOnClickListener { launchLoginPage() }

        // Create notification channel (required for Android 8+)
        createNotificationChannel()

        // Schedule periodic network checks using WorkManager
        val networkCheckRequest = PeriodicWorkRequest.Builder(
            NetworkCheckWorker::class.java, 15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueue(networkCheckRequest)
    }

    // ✅ Load saved credentials from SharedPreferences
    private fun loadCredentials() {
        val sharedPreferences = getSharedPreferences("NetworkLogin", MODE_PRIVATE)
        val username = sharedPreferences.getString("username", "")
        val password = sharedPreferences.getString("password", "")

        usernameEditText.setText(username)
        passwordEditText.setText(password)
    }

    // ✅ Save user credentials into SharedPreferences
    private fun saveCredentials() {
        val username = usernameEditText.text.toString()
        val password = passwordEditText.text.toString()

        val sharedPreferences = getSharedPreferences("NetworkLogin", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("username", username)
        editor.putString("password", password)
        editor.apply()

        Toast.makeText(this, "Credentials saved!", Toast.LENGTH_SHORT).show()
    }

    // ✅ Clear stored credentials from SharedPreferences
    private fun clearCredentials() {
        val sharedPreferences = getSharedPreferences("NetworkLogin", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()

        usernameEditText.setText("")
        passwordEditText.setText("")

        Toast.makeText(this, "Credentials cleared!", Toast.LENGTH_SHORT).show()
    }

    // ✅ Launch the captive portal login page
    private fun launchLoginPage() {
        val intent = Intent(this, CaptivePortalActivity::class.java)
        startActivity(intent)
    }

    // ✅ Create a notification channel (required for Android 8+)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "network_login_channel",
                "Network Login",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
