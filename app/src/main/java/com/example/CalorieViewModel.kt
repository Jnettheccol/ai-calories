package com.example

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.CalorieLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class CalorieViewModel(private val db: AppDatabase) : ViewModel() {
    val logs = db.calorieLogDao().getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addLog(calories: Int, foodName: String) {
        viewModelScope.launch {
            db.calorieLogDao().insert(CalorieLog(calories = calories, foodName = foodName))
        }
    }

    suspend fun analyzeFood(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val base64Data = android.util.Base64.encodeToString(outputStream.toByteArray(), android.util.Base64.NO_WRAP)
        
        val request = com.example.api.GenerateContentRequest(
            contents = listOf(com.example.api.Content(
                parts = listOf(
                    com.example.api.Part(text = "Estimate the calories and macros in this food photo. Return in format: FoodName, Calories, Protein, Carbs, Fat. Example: Apple, 95, 0.5g, 25g, 0.3g"),
                    com.example.api.Part(inlineData = com.example.api.InlineData(mimeType = "image/jpeg", data = base64Data))
                )
            ))
        )
        
        return try {
            val response = com.example.api.RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Unknown"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as? android.app.Application)?.let { 
                    AppDatabase.getDatabase(it) 
                } ?: throw IllegalStateException("Application not found")
                CalorieViewModel(db)
            }
        }
    }
}
