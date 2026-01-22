package group5.myapplication.api
import group5.myapplication.data.model.Score
import group5.myapplication.data.model.UserTimingDto
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PlayActivityTimingApi {

    /* POST timing value into dotNet server UserTimings table*/
    @POST("api/timings/result")
    fun addTiming(@Body timing: UserTimingDto) : Call<Unit>

    /* GET timings list from dotNet server UserTimings table*/
    @GET("api/timings/user/{userId}")
    fun getBestUserTimings(@Path("userId") userId: Int) : Call<List<Score>>
}