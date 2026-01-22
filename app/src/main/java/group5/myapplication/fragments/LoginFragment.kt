package group5.myapplication.fragments

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import group5.myapplication.Constants
import group5.myapplication.api.ApiClient.authApi
import group5.myapplication.R
import group5.myapplication.fragments.FetchFragment
import group5.myapplication.data.model.LoginRequest
import group5.myapplication.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)

        binding.apply {
            loginButton.setOnClickListener {
                usernameInput.error = null
                passwordInput.error = null

                val username = usernameInput.text.toString().trim()
                val password = passwordInput.text.toString().trim()

                if (username.isEmpty()) {
                    usernameInput.error = "Username is required"
                    return@setOnClickListener
                }

                if (password.isEmpty()) {
                    passwordInput.error = "Password is required"
                    return@setOnClickListener
                }

                Thread {
                    try {
                        val call = authApi.login(LoginRequest(username, password))
                        val response = call.execute()

                        activity?.runOnUiThread {
                            if (response.isSuccessful) {
                                val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE)

                                prefs.edit()
                                    .putBoolean(Constants.IS_LOGGED_IN_KEY, true)
                                    .putInt(Constants.USER_ID_KEY, response.body()!!.userId)
                                    .putString(Constants.USERNAME_KEY, response.body()!!.username)
                                    .putBoolean(Constants.IS_PAID_USER_KEY, response.body()!!.isPaidUser)
                                    .apply()

                                root.findNavController().navigate(R.id.action_loginFragment_to_homeFragment, null,
                                    //Removes LoginFragment from the back stack, prevents user from going back to login screen after login
                                    androidx.navigation.NavOptions.Builder()
                                        .setPopUpTo(R.id.loginFragment, true)
                                        .build())

                            } else {
                                Toast.makeText(context, "Invalid Username or Password", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        activity?.runOnUiThread {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }.start()
            }

            registerButton.setOnClickListener {
                root.findNavController()
                    .navigate(R.id.action_loginFragment_to_registerFragment)
            }

        }
        return binding.root
    }
}


