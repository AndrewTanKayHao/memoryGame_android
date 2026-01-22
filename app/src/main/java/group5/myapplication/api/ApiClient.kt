package group5.myapplication.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:5297/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val timingApi: PlayActivityTimingApi = retrofit.create(PlayActivityTimingApi::class.java)

    val upgradeApi: UpgradeUserApi = retrofit.create(UpgradeUserApi::class.java)

    val leaderboardApi: LeaderboardApi = retrofit.create(LeaderboardApi::class.java)
}