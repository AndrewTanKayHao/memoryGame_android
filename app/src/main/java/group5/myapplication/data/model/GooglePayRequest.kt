package group5.myapplication.data.model

import com.google.android.gms.wallet.PaymentDataRequest
import org.json.JSONArray
import org.json.JSONObject

object GooglePayRequest {
    fun createPaymentRequest(): PaymentDataRequest {
        val json = JSONObject().apply {
            put("apiVersion", 2)
            put("apiVersionMinor", 0)

            put("allowedPaymentMethods", JSONArray().put(
                JSONObject().apply {
                    put("type", "CARD")
                    put("parameters", JSONObject().apply {
                        put("allowedAuthMethods", JSONArray().put("PAN_ONLY").put("CRYPTOGRAM_3DS"))
                        put("allowedCardNetworks", JSONArray().put("VISA").put("MASTERCARD"))
                    })

                    put("tokenizationSpecification", JSONObject().apply {
                        put("type", "PAYMENT_GATEWAY")
                        put("parameters", JSONObject().apply {
                            put("gateway", "example")
                            put("gatewayMerchantId", "exampleGatewayMerchantId")
                        })
                    })
                }
            ))

            put("transactionInfo", JSONObject().apply {
                put("totalPriceStatus", "FINAL")
                put("totalPrice", "100.00")
                put("currencyCode", "SGD")
                put("countryCode", "SG")
            })

            put("merchantInfo", JSONObject().apply {
                put("merchantName", "Become VIP Member")
            })
        }

        return PaymentDataRequest.fromJson(json.toString())
            ?: throw IllegalStateException("Invalid PaymentDataRequest")
    }
}