package group5.myapplication.api

import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Call

interface UpgradeUserApi {
    @POST("api/user/upgrade")
    fun upgradeUser(@Query("userName") userName: String): Call<Void>

}