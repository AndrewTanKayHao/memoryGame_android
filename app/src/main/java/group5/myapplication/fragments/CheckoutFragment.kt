package group5.myapplication.fragments

import android.app.Activity
import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.PaymentsClient
import com.google.android.gms.wallet.Wallet
import com.google.android.gms.wallet.WalletConstants
import group5.myapplication.Constants
import group5.myapplication.R
import group5.myapplication.api.ApiClient.upgradeApi
import group5.myapplication.data.model.GooglePayRequest
import group5.myapplication.databinding.FragmentCheckoutBinding
import retrofit2.Call

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding?= null
    private val binding get() = _binding
    private lateinit var paymentsClient: PaymentsClient

    private val paymentLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    result.data?.let {
                        val paymentData = PaymentData.getFromIntent(it)
                        Log.d("GooglePay", "SUCCESS = ${paymentData?.toJson()}")
                        val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE)
                        val username = prefs.getString(Constants.USERNAME_KEY, null).toString()
                        val call = upgradeApi.upgradeUser(username)
                        call.enqueue(object : retrofit2.Callback<Void> {
                            override fun onResponse(call: Call<Void>, response: retrofit2.Response<Void>) {
                                Log.d("UpgradeUser", "API call success, HTTP code: ${response.code()}")

                                val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE).edit()
                                prefs.putBoolean(Constants.IS_PAID_USER_KEY, true)
                                prefs.apply()

                                view?.findNavController()
                                    ?.navigate(R.id.action_checkoutFragment_to_homeFragment)
                            }

                            override fun onFailure(call: Call<Void>, t: Throwable) {
                                Log.e("UpgradeUser", "API call failed: ${t.message}")
                            }
                        })
                    }
                }

                Activity.RESULT_CANCELED -> {
                    Log.d("GooglePay", "User cancelled")
                }

                else -> {
                    Log.e("GooglePay", "Payment failed")
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding!!.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setPaymentsClient()
        binding!!.googlePayButton.setOnClickListener {
            startGooglePay()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setPaymentsClient(){
        paymentsClient = Wallet.getPaymentsClient(
            requireContext(),
            Wallet.WalletOptions.Builder()
                .setEnvironment(WalletConstants.ENVIRONMENT_TEST)
                .build()
        )
    }

    private fun startGooglePay() {
        val request = GooglePayRequest.createPaymentRequest()

        paymentsClient.loadPaymentData(request)
            .addOnFailureListener { exception ->
                if (exception is ResolvableApiException) {
                    paymentLauncher.launch(
                        IntentSenderRequest.Builder(exception.resolution).build()
                    )
                }
            }
    }

}