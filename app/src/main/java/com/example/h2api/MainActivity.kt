package com.example.h2api

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.h2api.databinding.ActivityMainBinding
import com.example.h2api.databinding.ItemChatMessageBinding
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    // Using companion object for constants to follow Kotlin naming conventions
    companion object {
        private const val BASE_URL = "https://api.openai.com/"
    }
    
    private val apiService: AiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AiApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener {
            val question = binding.etQuestion.text.toString().trim()
            if (question.isNotEmpty()) {
                sendQuestion(question)
            } else {
                binding.etQuestion.error = "Please enter a question"
            }
        }
    }

    private fun sendQuestion(question: String) {
        addMessageToChat("User", question)
        binding.etQuestion.text.clear()
        setLoading(true)

        lifecycleScope.launch {
            try {
                // The API key is safely pulled from local.properties via BuildConfig
                val apiKey = "Bearer ${BuildConfig.AI_API_KEY}"
                
                val request = ChatRequest(
                    messages = listOf(ChatMessage(role = "user", content = question))
                )

                val response = apiService.getCompletion(apiKey, request)

                if (response.isSuccessful) {
                    val aiResponse = response.body()?.choices?.firstOrNull()?.message?.content
                    if (aiResponse != null) {
                        addMessageToChat("AI", aiResponse)
                    } else {
                        showError("Empty response from AI")
                    }
                } else {
                    showError("Error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                showError("Network Error: ${e.message}")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun addMessageToChat(role: String, content: String) {
        val itemBinding = ItemChatMessageBinding.inflate(LayoutInflater.from(this), binding.chatContainer, false)
        itemBinding.tvRole.text = role
        itemBinding.tvContent.text = content
        
        if (role == "User") {
            itemBinding.tvContent.setBackgroundResource(android.R.color.holo_blue_light)
        } else {
            itemBinding.tvContent.setBackgroundResource(android.R.color.darker_gray)
        }

        binding.chatContainer.addView(itemBinding.root)
        
        binding.chatScrollView.post {
            binding.chatScrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSend.isEnabled = !isLoading
        binding.etQuestion.isEnabled = !isLoading
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
