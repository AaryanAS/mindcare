package com.example.mindcare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar

class EmergencyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
            setContentView(R.layout.activity_emergency)

            val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
            if (toolbar != null) {
                toolbar.setNavigationOnClickListener { finish() }
            }

            // Handle system bars padding
            val root = findViewById<View>(R.id.main) ?: findViewById<View>(android.R.id.content)
            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
                insets
            }

            // Professional Helplines
            findViewById<View>(R.id.btnCallHelpline1)?.setOnClickListener {
                makeCall(getString(R.string.helpline_number_1))
            }

            findViewById<View>(R.id.btnCallHelpline2)?.setOnClickListener {
                val number = getString(R.string.helpline_number_2)
                if (number.contains("741741")) { // Crisis Text Line logic
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("smsto:$number")
                    }
                    startActivity(intent)
                } else {
                    makeCall(number)
                }
            }

            // Primary Emergency Call Card
            findViewById<View>(R.id.btnCallEmergencyContact)?.setOnClickListener {
                makeCall("911")
            }

        } catch (e: Exception) {
            Log.e("EmergencyActivity", "Crash in onCreate", e)
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show()
        }
    }

    private fun makeCall(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("EmergencyActivity", "Error starting dialer", e)
            Toast.makeText(this, "Unable to make call", Toast.LENGTH_SHORT).show()
        }
    }
}
