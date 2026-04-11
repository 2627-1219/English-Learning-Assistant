package com.sanlitech.miprimerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class ConversationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.conversationContainer, ConversationFragment())
                .commit()
        }
    }
}