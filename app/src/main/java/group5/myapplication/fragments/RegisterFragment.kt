package group5.myapplication.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.findNavController
import group5.myapplication.R
import group5.myapplication.api.ApiClient.authApi
import group5.myapplication.data.model.RegisterRequest

class RegisterFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_register, container, false)

        val etUsername = view.findViewById<EditText>(R.id.et_username)
        val etPassword = view.findViewById<EditText>(R.id.et_password)
        val etConfirmPassword = view.findViewById<EditText>(R.id.et_confirm_password)
        val btnRegister = view.findViewById<Button>(R.id.btn_register)
        val tvLogin = view.findViewById<TextView>(R.id.tv_login)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            when {
                username.isBlank() -> {
                    showToast("Username is Required")
                }

                password.length < 6 -> {
                    showToast("Password must be at least 6 characters")
                }

                password != confirmPassword -> {
                    showToast("Passwords does not match")
                }

                else -> {
                    registerUser(username, password)
                }
            }
        }
        tvLogin.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        return view
    }

    private fun registerUser(username: String, password: String){

        Thread{
            try{
                val call = authApi.register(RegisterRequest(username, password))
                val response = call.execute()

                activity?.runOnUiThread {
                    if (!isAdded || view == null) return@runOnUiThread

                    if (response.isSuccessful){
                        Toast.makeText(context,
                            "Register successful. Please login",
                            Toast.LENGTH_SHORT
                        ).show()
                        //Go back to login Fragment
                        view?.findNavController()?.popBackStack()
                    } else {
                        when (response.code()){
                            409 -> Toast.makeText(
                                context, "User Exists",
                                Toast.LENGTH_SHORT
                            ).show()
                            else -> Toast.makeText(
                                context, "Registration Failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: Exception){
                activity?.runOnUiThread {
                    Toast.makeText(
                        context,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }.start()
    }
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

}
