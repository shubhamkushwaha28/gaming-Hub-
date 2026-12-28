package com.luxuryhub.manager

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.luxuryhub.manager.data.*
import com.luxuryhub.manager.utils.ExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private val NavyPrimary = Color(0xFF1B2A59)
private val NavyDark = Color(0xFF121C3D)
private val GoldAccent = Color(0xFFC8A151)
private val CreamBg = Color(0xFFF7F4EE)
private val CardWhite = Color(0xFFFFFFFF)
private val GreenOk = Color(0xFF1F7A4C)
private val WhatsAppGreen = Color(0xFF25D366)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val session = SessionManager(this)
        val store = LocalStore(this)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = NavyPrimary,
                    secondary = GoldAccent,
                    background = CreamBg,
                    surface = CardWhite
                )
            ) {
                var loggedIn by remember { mutableStateOf(session.isLoggedIn()) }
                var screen by remember { mutableStateOf("HOME") }

                if (!loggedIn) {
                    LoginScreen(session, store) { loggedIn = true }
                } else {
                    when (screen) {
                        "HOME" -> HomeScreen(
                            session = session,
                            store = store,
                            onNavigate = { screen = it },
                            onLogout = {
                                session.logout()
                                loggedIn = false
                                screen = "HOME"
                            }
                        )
                        "PURCHASE" -> PurchaseScreen(store) { screen = "HOME" }
                        "SELL" -> SellScreen(store) { screen = "HOME" }
                        "BUYERS" -> FrequentBuyersScreen(store) { screen = "HOME" }
                        "MANAGE" -> ManageScreen(store) { screen = "HOME" }
                        "BRAND" -> BrandScreen(store) { screen = "HOME" }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(session: SessionManager, store: LocalStore, onSuccess: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavyDark))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.shop_logo),
                    contentDescription = "Shop Logo",
                    modifier = Modifier.size(96.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(12.dp))
                Text(store.getShopName(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Text(store.getShopType(), style = MaterialTheme.typography.bodyMedium, color = GoldAccent, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (err.isNotEmpty()) {
                    Text(err, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        if (session.login(user.trim(), pass.trim())) onSuccess()
                        else err = "Invalid credentials"
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Login", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(session: SessionManager, store: LocalStore, onNavigate: (String) -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val articles = store.getArticles()
    val sales = store.getSales()
    val buyers = store.getFrequentBuyers()
    val totalSales = sales.sumOf { (it.sellingAmount - it.discount).coerceAtLeast(0.0) }
    val totalProfit = sales.sumOf { it.profitOrLoss }

    Scaffold(
        containerColor = CreamBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = GoldAccent
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.shop_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.size(36.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(store.getShopName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${session.getUsername().uppercase()}", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate("BRAND") }) {
                        Icon(Icons.Default.Store, contentDescription = "Shop Settings")
                    }
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = GoldAccent)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // KPI Summary Card
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiBox("Stock Items", "${articles.size}", NavyPrimary, Modifier.weight(1f))
                KpiBox("Total Sales", "${ShopConfig.CURRENCY}${"%.0f".format(totalSales)}", GoldAccent, Modifier.weight(1f))
                KpiBox("Profit/Loss", "${ShopConfig.CURRENCY}${"%.0f".format(totalProfit)}", if (totalProfit >= 0) GreenOk else Color.Red, Modifier.weight(1f))
            }

            MenuCard("1. Purchase (Add Stock)", "Log jewellery & cosmetics stock", Icons.Default.AddShoppingCart, NavyPrimary) { onNavigate("PURCHASE") }
            MenuCard("2. Sell & Generate Bill", "Create PDF bill & share on WhatsApp", Icons.Default.PointOfSale, GoldAccent) { onNavigate("SELL") }
            MenuCard("3. Frequent Buyers", "${buyers.size} tracked repeat & top buyers", Icons.Default.Groups, Color(0xFF3E4E88)) { onNavigate("BUYERS") }
            MenuCard("4. Export Report (.csv)", "Download & share stock/sales Excel", Icons.Default.FileDownload, GreenOk) {
                ExportUtils.exportCsv(context, store.getShopName(), articles, sales)
            }
            if (session.isAdmin()) {
                MenuCard("5. Manage Articles (Admin)", "Edit, delete single or delete all items", Icons.Default.AdminPanelSettings, Color(0xFF7B2D26)) { onNavigate("MANAGE") }
            }
        }
    }
}

@Composable
fun KpiBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardWhite), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
fun MenuCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconBg: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconBg)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun PurchaseScreen(store: LocalStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var num by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Jewellery") }
    var purity by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today) }
    var amt by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }

    Column(modifier = Modifier.fillMaxSize().background(CreamBg).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Add Purchase / Stock", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
        OutlinedTextField(num, { num = it }, label = { Text("Article Number") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(name, { name = it }, label = { Text("Article Name") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = category == "Jewellery", onClick = { category = "Jewellery" }, label = { Text("Jewellery") })
            FilterChip(selected = category == "Cosmetics", onClick = { category = "Cosmetics" }, label = { Text("Cosmetics") })
        }
        OutlinedTextField(purity, { purity = it }, label = { Text("Purity / Weight (e.g. 22K / 10g)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(date, { date = it }, label = { Text("Purchased Date") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(amt, { amt = it }, label = { Text("Purchased Amount (${ShopConfig.CURRENCY})") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(qty, { qty = it }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(from, { from = it }, label = { Text("Purchased From (Supplier)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                onClick = {
                    if (num.isBlank() || name.isBlank()) {
                        Toast.makeText(context, "Enter Article Number and Name", Toast.LENGTH_SHORT).show()
                    } else {
                        store.saveArticle(
                            Article(
                                articleNumber = num.trim(),
                                articleName = name.trim(),
                                category = category,
                                purityOrWeight = purity.trim(),
                                purchasedDate = date,
                                purchasedAmount = amt.toDoubleOrNull() ?: 0.0,
                                purchasedFrom = from.trim(),
                                quantity = qty.toIntOrNull() ?: 1
                            )
                        )
                        Toast.makeText(context, "Saved to Stock", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                }
            ) { Text("Save Stock") }
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
    }
}

@Composable
fun SellScreen(store: LocalStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var num by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf(0.0) }
    var price by remember { mutableStateOf("") }
    var disc by remember { mutableStateOf("0") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var cName by remember { mutableStateOf("") }
    var cPhone by remember { mutableStateOf("") }
    var cAddr by remember { mutableStateOf("") }
    var lastPdfFile by remember { mutableStateOf<File?>(null) }
    var lastSale by remember { mutableStateOf<Sale?>(null) }

    val pl = ((price.toDoubleOrNull() ?: 0.0) - (disc.toDoubleOrNull() ?: 0.0)) - cost

    Column(modifier = Modifier.fillMaxSize().background(CreamBg).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sell Article & Billing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(num, { num = it }, label = { Text("Article Number") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Button(colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary), onClick = {
                val found = store.getArticles().firstOrNull { it.articleNumber.equals(num.trim(), true) }
                if (found != null) { name = found.articleName; cost = found.purchasedAmount }
                else Toast.makeText(context, "Article not found", Toast.LENGTH_SHORT).show()
            }) { Text("Find") }
        }
        OutlinedTextField(name, { name = it }, label = { Text("Article Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(price, { price = it }, label = { Text("Selling Amount (${ShopConfig.CURRENCY})") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(disc, { disc = it }, label = { Text("Discount (${ShopConfig.CURRENCY})") }, modifier = Modifier.fillMaxWidth())

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Cash", "UPI", "Card").forEach { mode ->
                FilterChip(selected = paymentMode == mode, onClick = { paymentMode = mode }, label = { Text(mode) })
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = if (pl >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (pl >= 0) "Profit: ${ShopConfig.CURRENCY}${"%.2f".format(pl)}" else "Loss: ${ShopConfig.CURRENCY}${"%.2f".format(pl)}",
                color = if (pl >= 0) GreenOk else Color.Red,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
            )
        }

        OutlinedTextField(cName, { cName = it }, label = { Text("Customer Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(cPhone, { cPhone = it }, label = { Text("Customer Number (WhatsApp)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(cAddr, { cAddr = it }, label = { Text("Customer Address") }, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(6.dp))

        // TWO SEPARATE ACTIONS: 1) Generate Bill PDF  2) WhatsApp Icon Share
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(14.dp),
                onClick = {
                    val sale = Sale(
                        articleNumber = num.trim(),
                        articleName = name.trim().ifBlank { num.trim() },
                        purchaseAmount = cost,
                        sellingAmount = price.toDoubleOrNull() ?: 0.0,
                        discount = disc.toDoubleOrNull() ?: 0.0,
                        profitOrLoss = pl,
                        paymentMode = paymentMode,
                        customerName = cName.trim(),
                        customerNumber = cPhone.trim(),
                        customerAddress = cAddr.trim(),
                        saleDate = today
                    )
                    store.saveSale(sale)
                    val pdfFile = ExportUtils.generateBillPdf(context, store.getShopName(), store.getShopType(), store.getShopAddress(), store.getShopPhone(), sale)
                    lastSale = sale
                    lastPdfFile = pdfFile
                    ExportUtils.openPdfPreview(context, pdfFile)
                }
            ) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Generate Bill")
            }

            IconButton(
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(WhatsAppGreen),
                onClick = {
                    val sale = lastSale ?: Sale(
                        articleNumber = num.trim(),
                        articleName = name.trim().ifBlank { num.trim() },
                        purchaseAmount = cost,
                        sellingAmount = price.toDoubleOrNull() ?: 0.0,
                        discount = disc.toDoubleOrNull() ?: 0.0,
                        profitOrLoss = pl,
                        paymentMode = paymentMode,
                        customerName = cName.trim(),
                        customerNumber = cPhone.trim(),
                        customerAddress = cAddr.trim(),
                        saleDate = today
                    )
                    val file = lastPdfFile ?: ExportUtils.generateBillPdf(context, store.getShopName(), store.getShopType(), store.getShopAddress(), store.getShopPhone(), sale)
                    lastSale = sale
                    lastPdfFile = file
                    ExportUtils.shareBillOnWhatsApp(context, file, store.getShopName(), sale)
                }
            ) {
                Icon(Icons.Default.Chat, contentDescription = "Share PDF on WhatsApp", tint = Color.White)
            }
        }
        Text("Tap 'Generate Bill' to save & view PDF. Tap the green WhatsApp icon to share the PDF bill with a greeting message.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Home") }
    }
}

@Composable
fun FrequentBuyersScreen(store: LocalStore, onBack: () -> Unit) {
    val buyers = store.getFrequentBuyers()
    Column(modifier = Modifier.fillMaxSize().background(CreamBg).padding(16.dp)) {
        Text("Frequent Buyers & Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
        Spacer(Modifier.height(10.dp))
        if (buyers.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                Text("No buyer records yet. Complete a sale to start tracking frequent buyers.", modifier = Modifier.padding(16.dp), color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(buyers) { b ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardWhite), elevation = CardDefaults.cardElevation(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(GoldAccent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                Text(b.customerName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = NavyPrimary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.customerName, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                if (b.customerNumber.isNotBlank()) Text("Phone: ${b.customerNumber}", style = MaterialTheme.typography.bodySmall)
                                if (b.customerAddress.isNotBlank()) Text("Address: ${b.customerAddress}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${b.totalPurchases} visits", fontWeight = FontWeight.Bold, color = GoldAccent)
                                Text("${ShopConfig.CURRENCY}${"%.0f".format(b.totalSpent)}", style = MaterialTheme.typography.bodySmall, color = GreenOk)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Home") }
    }
}

@Composable
fun ManageScreen(store: LocalStore, onBack: () -> Unit) {
    var items by remember { mutableStateOf(store.getArticles()) }
    var editingItem by remember { mutableStateOf<Article?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(CreamBg).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Manage Articles (Admin)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
                onClick = { confirmDeleteAll = true }
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Delete All")
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { a ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardWhite), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${a.articleNumber} - ${a.articleName}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                            Text("${a.category} ${a.purityOrWeight} | Cost: ${ShopConfig.CURRENCY}${a.purchasedAmount} | Qty: ${a.quantity}", style = MaterialTheme.typography.bodySmall)
                            Text("From: ${a.purchasedFrom} (${a.purchasedDate})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        IconButton(onClick = { editingItem = a }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Article", tint = NavyPrimary)
                        }
                        IconButton(onClick = {
                            store.deleteArticle(a.articleNumber)
                            items = store.getArticles()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Article", tint = Color.Red)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Home") }
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Delete All Articles?") },
            text = { Text("This will permanently remove all stocked articles.") },
            confirmButton = {
                Button(colors = ButtonDefaults.buttonColors(containerColor = Color.Red), onClick = {
                    store.deleteAllArticles()
                    items = store.getArticles()
                    confirmDeleteAll = false
                }) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel") }
            }
        )
    }

    editingItem?.let { current ->
        var name by remember { mutableStateOf(current.articleName) }
        var amt by remember { mutableStateOf(current.purchasedAmount.toString()) }
        var qty by remember { mutableStateOf(current.quantity.toString()) }
        var from by remember { mutableStateOf(current.purchasedFrom) }
        var purity by remember { mutableStateOf(current.purityOrWeight) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit ${current.articleNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Article Name") })
                    OutlinedTextField(purity, { purity = it }, label = { Text("Purity / Weight") })
                    OutlinedTextField(amt, { amt = it }, label = { Text("Purchased Amount") })
                    OutlinedTextField(qty, { qty = it }, label = { Text("Quantity") })
                    OutlinedTextField(from, { from = it }, label = { Text("Supplier") })
                }
            },
            confirmButton = {
                Button(colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary), onClick = {
                    store.saveArticle(
                        current.copy(
                            articleName = name.trim(),
                            purityOrWeight = purity.trim(),
                            purchasedAmount = amt.toDoubleOrNull() ?: current.purchasedAmount,
                            quantity = qty.toIntOrNull() ?: current.quantity,
                            purchasedFrom = from.trim()
                        )
                    )
                    items = store.getArticles()
                    editingItem = null
                }) { Text("Save Changes") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun BrandScreen(store: LocalStore, onBack: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(store.getShopName()) }
    var type by remember { mutableStateOf(store.getShopType()) }
    var addr by remember { mutableStateOf(store.getShopAddress()) }
    var phone by remember { mutableStateOf(store.getShopPhone()) }

    Column(modifier = Modifier.fillMaxSize().background(CreamBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Shop Branding", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
        Image(
            painter = painterResource(id = R.drawable.shop_logo),
            contentDescription = "Shop Logo",
            modifier = Modifier.size(84.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        OutlinedTextField(name, { name = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(type, { type = it }, label = { Text("Shop Type") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(addr, { addr = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary), onClick = {
                store.saveShopBranding(name.trim(), type.trim(), addr.trim(), phone.trim())
                Toast.makeText(context, "Branding Updated", Toast.LENGTH_SHORT).show()
                onBack()
            }) { Text("Save") }
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
    }
}
