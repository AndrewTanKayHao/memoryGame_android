package group5.myapplication.api

import group5.myapplication.data.model.Score
import retrofit2.http.GET
import retrofit2.Call

interface LeaderboardApi {
    @GET("api/leaderboard")
    fun getLeaderboard(): Call<List<Score>>
}