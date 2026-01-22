package group5.myapplication.data.model

data class LoginResponse(
    val isPaidUser: Boolean,
    val username: String,
    val userId: Int
)