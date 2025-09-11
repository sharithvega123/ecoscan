package com.ideatech.ecoscan.data

import android.content.Context
import android.content.SharedPreferences
import com.ideatech.ecoscan.data.UserData

class SessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "EcoScanPrefs",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_POINTS = "user_points"
        private const val KEY_USER_SEX = "user_sex"
        private const val KEY_USER_GRADE = "user_grade"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        
        // Claves para los puntajes detallados
        private const val KEY_PUNTOS_APROVECHABLES = "puntos_aprovechables"
        private const val KEY_PUNTOS_NO_APROVECHABLES = "puntos_no_aprovechables"
        private const val KEY_PUNTOS_PAPEL = "puntos_papel"
    }
    
    fun saveAuthSession(token: String, user: UserData) {
        val editor = sharedPreferences.edit()
        editor.putString(KEY_AUTH_TOKEN, token)
        editor.putString(KEY_USER_ID, user.id)
        editor.putString(KEY_USER_NAME, user.name)
        editor.putString(KEY_USER_EMAIL, user.email)
        editor.putInt(KEY_USER_POINTS, user.points)
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.apply()
    }
    
    fun getAuthToken(): String? {
        return sharedPreferences.getString(KEY_AUTH_TOKEN, null)
    }
    
    fun getUserData(): UserData? {
        val isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return null
        
        val id = sharedPreferences.getString(KEY_USER_ID, null)
        val name = sharedPreferences.getString(KEY_USER_NAME, null)
        val email = sharedPreferences.getString(KEY_USER_EMAIL, null)
        val points = sharedPreferences.getInt(KEY_USER_POINTS, 0)
        
        return if (id != null && name != null && email != null) {
            UserData(id, name, email, points)
        } else null
    }

    fun isLoggedIn(): Boolean {
        return getUserData() != null
    }
    
    fun clearSession() {
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }
    
    fun updateUserPoints(points: Int) {
        val editor = sharedPreferences.edit()
        editor.putInt(KEY_USER_POINTS, points)
        editor.apply()
    }

    fun saveExtraUserInfo(sex: String, grade: String) {
        val editor = sharedPreferences.edit()
        editor.putString(KEY_USER_SEX, sex)
        editor.putString(KEY_USER_GRADE, grade)
        editor.apply()
    }

    fun getUserSex(): String? = sharedPreferences.getString(KEY_USER_SEX, null)
    fun getUserGrade(): String? = sharedPreferences.getString(KEY_USER_GRADE, null)
    
    // Métodos para manejar los puntajes detallados
    fun saveUserPoints(puntos: PuntosData) {
        val editor = sharedPreferences.edit()
        editor.putInt(KEY_PUNTOS_APROVECHABLES, puntos.aprovechables)
        editor.putInt(KEY_PUNTOS_NO_APROVECHABLES, puntos.noAprovechables)
        editor.putInt(KEY_PUNTOS_PAPEL, puntos.papel)
        editor.apply()
    }
    
    fun getUserPoints(): PuntosData {
        return PuntosData(
            aprovechables = sharedPreferences.getInt(KEY_PUNTOS_APROVECHABLES, 0),
            noAprovechables = sharedPreferences.getInt(KEY_PUNTOS_NO_APROVECHABLES, 0),
            papel = sharedPreferences.getInt(KEY_PUNTOS_PAPEL, 0)
        )
    }
    
    fun getAccessToken(): String? {
        return getAuthToken()
    }
    
    fun hasUserPoints(): Boolean {
        val puntos = getUserPoints()
        return puntos.aprovechables > 0 || puntos.noAprovechables > 0 || puntos.papel > 0
    }
}
