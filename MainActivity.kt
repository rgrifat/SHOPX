package com.shopx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Ink = Color(0xFF17211D)
private val Green = Color(0xFF146B4A)
private val Mint = Color(0xFFEAF5EF)
private val Muted = Color(0xFF718078)
private val Orange = Color(0xFFFFA45B)

data class Product(
    val id: Int, val name: String, val category: String,
    val price: Int, val oldPrice: Int?, val emoji: String,
    val description: String
)

private val products = listOf(
    Product(1, "Everyday Sneakers", "Fashion", 1890, 2290, "👟", "Comfortable everyday shoes with a clean, versatile look."),
    Product(2, "Wireless Headphones", "Electronics", 2490, null, "🎧", "Wireless audio for music, calls and everyday listening."),
    Product(3, "Classic Backpack", "Fashion", 1290, 1590, "🎒", "A practical backpack for work, study and travel."),
    Product(4, "Smart Watch", "Electronics", 3290, 3790, "⌚", "A modern watch-style wearable for daily routines."),
    Product(5, "Skincare Set", "Beauty", 990, null, "🧴", "A simple skincare set for your daily routine."),
    Product(6, "Ceramic Mug", "Home", 390, null, "☕", "A minimal ceramic mug for coffee and tea."),
    Product(7, "Cotton T-Shirt", "Fashion", 650, 790, "👕", "Soft cotton tee with a comfortable everyday fit."),
    Product(8, "Desk Lamp", "Home", 1150, null, "💡", "A compact lamp for a calm, focused workspace.")
)

private fun taka(amount: Int): String =
    "৳" + NumberFormat.getNumberInstance(Locale.US).format(amount)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShopxApp() }
    }
}

@Composable
fun ShopxApp() {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var cart by remember { mutableStateOf(mapOf<Int, Int>()) }
    var selected by remember { mutableStateOf<Product?>(null) }
    var checkoutOpen by remember { mutableStateOf(false) }
    var payment by remember { mutableStateOf("bKash") }
    var orderMessage by remember { mutableStateOf<String?>(null) }

    val cartCount = cart.values.sum()
    val total = products.sumOf { p -> p.price * (cart[p.id] ?: 0) }
    val visibleProducts = products.filter {
        (category == "All" || it.category == category) &&
        (it.name.contains(query, true) || it.category.contains(query, true))
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Color.White, background = Color(0xFFF7F9F7),
            surface = Color.White, onSurface = Ink, secondary = Orange
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFF7F9F7),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Categories", "Cart", "Profile").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Text(when (item) { "Home" -> "⌂"; "Categories" -> "▦"; "Cart" -> "🛒"; else -> "●" }, fontSize = 19.sp) },
                            label = { Text(if (item == "Cart" && cartCount > 0) "Cart ($cartCount)" else item) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    "Home", "Categories" -> {
                        Header(cartCount)
                        if (tab == "Home") {
                            Column(Modifier.padding(horizontal = 18.dp)) {
                                Text("Find your everyday\nfavorites.", fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Spacer(Modifier.height(14.dp))
                                SearchBox(query) { query = it }
                                Spacer(Modifier.height(16.dp))
                                PromoBanner()
                                Spacer(Modifier.height(18.dp))
                                CategoryChips(category) { category = it }
                                Spacer(Modifier.height(14.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Popular products", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                                    Text("${visibleProducts.size} items", color = Muted, fontSize = 12.sp)
                                }
                            }
                        } else {
                            Column(Modifier.padding(horizontal = 18.dp)) {
                                Text("Shop by category", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Spacer(Modifier.height(12.dp))
                                CategoryChips(category) { category = it }
                                Spacer(Modifier.height(12.dp))
                                SearchBox(query) { query = it }
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                        ProductGrid(visibleProducts, cart, onProduct = { selected = it }, onAdd = { p ->
                            cart = cart + (p.id to ((cart[p.id] ?: 0) + 1))
                        })
                    }
                    "Cart" -> CartScreen(
                        cart = cart, onChange = { id, qty ->
                            cart = if (qty <= 0) cart - id else cart + (id to qty)
                        }, onCheckout = { checkoutOpen = true }
                    )
                    else -> ProfileScreen()
                }
            }
        }

        selected?.let { product ->
            ProductDialog(product, onDismiss = { selected = null }, onAdd = {
                cart = cart + (product.id to ((cart[product.id] ?: 0) + 1))
                selected = null
                tab = "Cart"
            })
        }

        if (checkoutOpen) {
            CheckoutDialog(
                total = total,
                payment = payment,
                onPayment = { payment = it },
                onDismiss = { checkoutOpen = false },
                onConfirm = {
                    checkoutOpen = false
                    orderMessage = "Demo order placed! Connect a backend and merchant payment gateway before accepting real payments."
                    cart = emptyMap()
                }
            )
        }
        orderMessage?.let { message ->
            AlertDialog(
                onDismissRequest = { orderMessage = null },
                title = { Text("SHOPX order") },
                text = { Text(message) },
                confirmButton = { TextButton(onClick = { orderMessage = null }) { Text("OK") } }
            )
        }
    }
}

@Composable
private fun Header(cartCount: Int) {
    Row(
        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(Green, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text("S", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text("SHOPX", fontWeight = FontWeight.Black, fontSize = 19.sp, color = Ink, letterSpacing = 1.sp)
                Text("SHOP SMART. LIVE BETTER.", fontSize = 8.sp, color = Muted, letterSpacing = 1.sp)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("📍 Bangladesh", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(if (cartCount > 0) "$cartCount items in cart" else "Welcome to SHOPX", fontSize = 10.sp, color = Muted)
        }
    }
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search products...", color = Muted) },
        leadingIcon = { Text("⌕", fontSize = 24.sp, color = Green) },
        singleLine = true, shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green, unfocusedBorderColor = Color(0xFFE2E9E4),
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
        )
    )
}

@Composable
private fun PromoBanner() {
    Row(
        Modifier.fillMaxWidth().background(Green, RoundedCornerShape(20.dp)).padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("THE SHOPX EDIT", color = Color(0xFFBDE7D0), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(5.dp))
            Text("Good finds.\nGreat everyday prices.", color = Color.White, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Explore the latest collection  →", color = Color.White, fontSize = 11.sp)
        }
        Text("🛍️", fontSize = 49.sp)
    }
}

@Composable
private fun CategoryChips(selected: String, onSelect: (String) -> Unit) {
    val categories = listOf("All", "Fashion", "Electronics", "Beauty", "Home")
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories.size) { index ->
            val item = categories[index]
            FilterChip(
                selected = selected == item, onClick = { onSelect(item) },
                label = { Text(item) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Green, selectedLabelColor = Color.White,
                    containerColor = Color.White, labelColor = Muted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true, selected = selected == item,
                    borderColor = Color(0xFFE1E8E3), selectedBorderColor = Green
                )
            )
        }
    }
}

@Composable
private fun ProductGrid(
    items: List<Product>, cart: Map<Int, Int>,
    onProduct: (Product) -> Unit, onAdd: (Product) -> Unit
) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No products found.", color = Muted) }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { product ->
                ProductCard(product, cart[product.id] ?: 0, onProduct, onAdd)
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, quantity: Int, onProduct: (Product) -> Unit, onAdd: (Product) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onProduct(product) },
        shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(11.dp)) {
            Box(Modifier.fillMaxWidth().height(112.dp).background(Mint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(product.emoji, fontSize = 52.sp)
                if (product.oldPrice != null) {
                    Box(Modifier.align(Alignment.TopStart).padding(7.dp).background(Color(0xFFFFE9D8), RoundedCornerShape(7.dp)).padding(horizontal = 7.dp, vertical = 4.dp)) {
                        Text("SALE", fontSize = 8.sp, color = Color(0xFF9A4D1D), fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(product.name, fontWeight = FontWeight.SemiBold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            Text(product.category, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(taka(product.price), color = Green, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.width(5.dp))
                product.oldPrice?.let { Text(taka(it), color = Muted, fontSize = 9.sp) }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onAdd(product) }, modifier = Modifier.fillMaxWidth().height(36.dp),
                contentPadding = PaddingValues(0.dp), shape = RoundedCornerShape(10.dp)
            ) { Text(if (quantity > 0) "Add more ($quantity)" else "＋ Add to cart", fontSize = 11.sp) }
        }
    }
}

@Composable
private fun ProductDialog(product: Product, onDismiss: () -> Unit, onAdd: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${product.emoji}  ${product.name}", color = Ink) },
        text = {
            Column {
                Text(product.description, color = Muted)
                Spacer(Modifier.height(10.dp))
                Text(taka(product.price), color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Category: ${product.category}", color = Muted, fontSize = 12.sp)
            }
        },
        confirmButton = { Button(onClick = onAdd) { Text("Add to cart") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        containerColor = Color.White
    )
}

@Composable
private fun CartScreen(cart: Map<Int, Int>, onChange: (Int, Int) -> Unit, onCheckout: () -> Unit) {
    val selectedProducts = products.filter { (cart[it.id] ?: 0) > 0 }
    val total = selectedProducts.sumOf { it.price * (cart[it.id] ?: 0) }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Your cart", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("${cart.values.sum()} items", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        if (selectedProducts.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 54.sp)
                    Text("Your cart is empty", fontWeight = FontWeight.Bold, color = Ink)
                    Text("Add something you love from SHOPX.", color = Muted, fontSize = 12.sp)
                }
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(selectedProducts.size) { index ->
                    val p = selectedProducts[index]
                    val qty = cart[p.id] ?: 0
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(54.dp).background(Mint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(p.emoji, fontSize = 27.sp) }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 13.sp)
                                Text(taka(p.price), color = Green, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onChange(p.id, qty - 1) }) { Text("−") }
                                Text("$qty", fontWeight = FontWeight.Bold)
                                TextButton(onClick = { onChange(p.id, qty + 1) }) { Text("+") }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal", color = Muted)
                Text(taka(total), fontWeight = FontWeight.Bold, color = Ink)
            }
            Text("Delivery fee will be confirmed at checkout.", fontSize = 10.sp, color = Muted)
            Spacer(Modifier.height(10.dp))
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Continue to checkout  ·  ${taka(total)}")
            }
        }
    }
}

@Composable
private fun CheckoutDialog(
    total: Int, payment: String, onPayment: (String) -> Unit,
    onDismiss: () -> Unit, onConfirm: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Checkout", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Delivery details", color = Muted, fontSize = 12.sp)
                OutlinedTextField(name, { name = it }, label = { Text("Full name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Delivery address") }, minLines = 2)
                Text("Payment method", fontWeight = FontWeight.SemiBold, color = Ink)
                listOf("bKash", "Nagad").forEach { method ->
                    Row(Modifier.fillMaxWidth().clickable { onPayment(method) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = payment == method, onClick = { onPayment(method) })
                        Text(method, color = Ink)
                    }
                }
                Text("Order total: ${taka(total)}", color = Green, fontWeight = FontWeight.Bold)
                Text("Demo checkout only. No real payment is collected.", color = Color(0xFF9B5B22), fontSize = 10.sp)
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = name.isNotBlank() && phone.length >= 10 && address.isNotBlank()) { Text("Place demo order") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        containerColor = Color.White
    )
}

@Composable
private fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("My account", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(70.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) { Text("👤", fontSize = 34.sp) }
        Spacer(Modifier.height(10.dp))
        Text("Welcome to SHOPX", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
        Text("Sign-in and account services can be connected to your backend.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        listOf("My orders", "Saved addresses", "Wishlist", "Help & support", "About SHOPX").forEach {
            Card(Modifier.fillMaxWidth().padding(bottom = 9.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(it, color = Ink, fontWeight = FontWeight.Medium)
                    Text("›", color = Green, fontSize = 20.sp)
                }
            }
        }
    }
}
