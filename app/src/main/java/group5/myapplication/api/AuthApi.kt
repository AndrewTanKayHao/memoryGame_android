package group5.myapplication.api

import group5.myapplication.data.model.LoginRequest
import group5.myapplication.data.model.LoginResponse
import group5.myapplication.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("api/auth/register")
    fun register(@Body request: RegisterRequest): Call<Void>
}