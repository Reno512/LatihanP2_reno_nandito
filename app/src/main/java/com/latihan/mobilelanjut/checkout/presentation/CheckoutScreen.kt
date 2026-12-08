package com.latihan.mobilelanjut.checkout.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latihan.mobilelanjut.R
import com.latihan.mobilelanjut.checkout.data.OrderRepositoryImpl
import com.latihan.mobilelanjut.checkout.domain.OrderItem
import com.latihan.mobilelanjut.checkout.domain.ProcessCheckoutUseCase

@Composable
fun CheckoutScreen() {
    val accent = Color(0xFF0F766E)
    val useCase = remember { ProcessCheckoutUseCase(OrderRepositoryImpl()) }
    val items = remember {
        listOf(
            OrderItem("1", "Mechanical Keyboard", 350_000L, 1),
            OrderItem("2", "Mouse Wireless", 125_000L, 1),
            OrderItem("3", "USB-C Hub 6-in-1", 150_000L, 2)
        )
    }
    var promoInput by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf(useCase(items, null)) }
    var promoStatus by remember { mutableStateOf("Masukkan kode promo RENO20 untuk diskon 20%.") }
    var isPromoValid by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = accent)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(
                    text = stringResource(R.string.student_identity),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Simulasi Checkout Terstruktur",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
            }
        }

        items.forEach { item ->
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.name} (x${item.qty})",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Rp ${item.price * item.qty}",
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        OutlinedTextField(
            value = promoInput,
            onValueChange = { promoInput = it },
            label = { Text("Kode Promo (coba: RENO20)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Text(
            text = promoStatus,
            fontSize = 12.sp,
            color = when (isPromoValid) {
                true -> Color(0xFF0F766E)
                false -> Color(0xFFDC2626)
                null -> Color(0xFF64748B)
            }
        )

        Button(
            onClick = {
                summary = useCase(items, promoInput)
                if (promoInput.isBlank()) {
                    isPromoValid = null
                    promoStatus = "Belum ada kode promo yang dimasukkan."
                } else if (summary.discount > 0L) {
                    isPromoValid = true
                    promoStatus = "Kode promo valid! Diskon 20% berhasil diterapkan."
                } else {
                    isPromoValid = false
                    promoStatus = "Kode promo tidak berlaku. Coba gunakan: RENO20"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hitung Total Pembayaran")
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text("Subtotal: Rp ${summary.subtotal}")
                Text("Diskon  : -Rp ${summary.discount}", color = Color(0xFF0F766E))
                Text(
                    text = "Total   : Rp ${summary.totalPayable}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
