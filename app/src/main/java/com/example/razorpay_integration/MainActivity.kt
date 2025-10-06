package com.example.razorpay_integration

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONException
import org.json.JSONObject


class MainActivity : ComponentActivity(), PaymentResultListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NumberInputScreen { amount ->
                startRazorpayPayment(amount)
            }
        }
    }

    private fun startRazorpayPayment(amountInput: String) {
        // round off the amount
        val amount = try {
            (amountInput.toFloat() * 100).toInt()
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val checkout = Checkout()
        checkout.setKeyID("rzp_test_YfbKZRLoUSaHto") // Replace with your key
        checkout.setImage(R.drawable.ic_launcher_background)

        val jsonObject = JSONObject()
        try {
            jsonObject.put("name", "Secure Payment")
            jsonObject.put("description", "Test Payment")
            jsonObject.put("theme.color", "")
            jsonObject.put("currency", "INR")
            jsonObject.put("amount", amount)
            jsonObject.put("prefill.contact", "9789620280")
            jsonObject.put("prefill.email", "jaynee0202@gmail.com")

            checkout.open(this, jsonObject)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    override fun onPaymentSuccess(s: String) {
        Toast.makeText(this, "Payment is successful : $s", Toast.LENGTH_SHORT).show()
    }

    override fun onPaymentError(i: Int, s: String) {
        Toast.makeText(this, "Payment Failed due to error : $s", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun NumberInputScreen(onPayClick: (String) -> Unit) {
    var inputValue by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = inputValue,
            onValueChange = { newValue ->
                if (newValue.all { it.isDigit() }) {
                    inputValue = newValue
                }
            },
            label = { Text("Enter number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // CTA Button
        Box(
            modifier = Modifier
                .wrapContentWidth()
                .background(Color.Blue, shape = RoundedCornerShape(8.dp))
                .clickable {
                    if (inputValue.isNotBlank()) {
                        onPayClick(inputValue)
                    }
                }
        ) {
            Text(
                text = "Pay Now",
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)
            )
        }
    }
}

