package com.ksheerasagara.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.ksheerasagara.app.data.local.entities.Cow
import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import com.ksheerasagara.app.data.local.entities.ExpenseEntry
import com.ksheerasagara.app.data.local.entities.IncomeEntry
import com.ksheerasagara.app.data.models.toRupees
import com.ksheerasagara.app.ui.components.AddIcon
import com.ksheerasagara.app.ui.components.CowIcon
import com.ksheerasagara.app.ui.components.DeleteIcon
import com.ksheerasagara.app.ui.components.ExpenseIcon
import com.ksheerasagara.app.ui.components.FormField
import com.ksheerasagara.app.ui.components.ImagePickerBox
import com.ksheerasagara.app.ui.components.IncomeIcon
import com.ksheerasagara.app.ui.components.MilkIcon
import com.ksheerasagara.app.ui.components.MoneyCard
import com.ksheerasagara.app.ui.components.SectionTitle
import com.ksheerasagara.app.ui.components.StatCard
import com.ksheerasagara.app.ui.navigation.Routes
import com.ksheerasagara.app.ui.theme.Info
import com.ksheerasagara.app.ui.theme.Loss
import com.ksheerasagara.app.ui.theme.Primary
import com.ksheerasagara.app.ui.theme.Profit
import com.ksheerasagara.app.utils.formatDate
import com.ksheerasagara.app.utils.todayMillis
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(done: () -> Unit) {
    LaunchedEffect(Unit) { delay(1200); done() }
    Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(CowIcon, contentDescription = null, tint = Primary, modifier = Modifier.size(72.dp))
            Text("Ksheera-Sagara", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Smart Dairy Management")
        }
    }
}

@Composable
fun OnboardingScreen(done: () -> Unit) {
    val slides = listOf(
        "Welcome to Ksheera-Sagara" to "Track your dairy profit like never before",
        "Track Daily Milk Income" to "Record milk production, Fat/SNF and earnings",
        "Manage All Expenses" to "Track fodder, medical, labor and electricity costs",
        "Get Profit Insights" to "See real profit per liter and cow-wise performance"
    )
    var page by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { OutlinedButton(done) { Text("Skip") } }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Icon(if (page == 2) ExpenseIcon else if (page == 3) Icons.Default.Analytics else MilkIcon, null, tint = Primary, modifier = Modifier.size(96.dp))
            Text(slides[page].first, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(slides[page].second, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(slides.size) { Box(Modifier.size(if (it == page) 28.dp else 8.dp, 8.dp).background(if (it == page) Primary else Color.LightGray, RoundedCornerShape(8.dp))) } }
        }
        Button(onClick = { if (page == slides.lastIndex) done() else page++ }, modifier = Modifier.fillMaxWidth()) { Text(if (page == slides.lastIndex) "Get Started" else "Next") }
    }
}

@Composable
fun HomeScreen(nav: NavController, vm: FarmViewModel) {
    val data by vm.dashboard.collectAsState()
    Scaffold(bottomBar = { BottomNav(nav, Routes.Home) }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Good Morning, Farmer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text(formatDate(todayMillis())) }
                    IconButton({ nav.navigate(Routes.Settings) }) { Icon(Icons.Default.Settings, "Settings") }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Active Cows", "${data.activeCows}", CowIcon, Primary, Modifier.weight(1f))
                    StatCard("Liters Today", "%.1f L".format(data.todayMilk), MilkIcon, Info, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Total Income", data.summary.income.toRupees(), IncomeIcon, Profit, Modifier.weight(1f))
                    StatCard("Total Expense", data.summary.expense.toRupees(), ExpenseIcon, Loss, Modifier.weight(1f))
                }
            }
            item { MoneyCard("This Month's Profit/Loss", data.summary.profit, "Profit/Liter: ${data.summary.profitPerLiter.toRupees()}/L", data.summary.profit >= 0) }
            item { HealthCard(data.summary.profit, data.summary.income) }
            item { QuickActions(nav) }
            item { SectionTitle("Recent Transactions") }
            items(data.recentIncomes) { TransactionRow("Milk sale", formatDate(it.date), it.totalAmount, true) }
            items(data.recentExpenses) { TransactionRow(it.description, formatDate(it.date), it.amount, false) }
        }
    }
}

@Composable
fun HealthCard(profit: Double, income: Double) {
    val margin = if (income > 0) profit / income else 0.0
    val color = if (profit < 0) Loss else if (margin < .2) Color(0xFFFF9800) else Profit
    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.CheckCircle, null, tint = color)
            Column { Text("Financial Health", fontWeight = FontWeight.Bold); Text(if (profit < 0) "Loss alert: expenses exceed income." else if (margin < .2) "Small profit: watch costs closely." else "Good: healthy monthly profit.") }
        }
    }
}

@Composable
fun QuickActions(nav: NavController) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Button({ nav.navigate(Routes.AddIncome) }) { Icon(AddIcon, null); Text(" Income") } }
        item { Button({ nav.navigate(Routes.AddExpense) }) { Icon(AddIcon, null); Text(" Expense") } }
        item { Button({ nav.navigate(Routes.AddCow) }) { Icon(AddIcon, null); Text(" Cow") } }
        item { OutlinedButton({ nav.navigate(Routes.Reports) }) { Text("Reports") } }
    }
}

@Composable
fun CowsScreen(nav: NavController, vm: FarmViewModel) {
    val cows by vm.cows.collectAsState()
    Scaffold(bottomBar = { BottomNav(nav, Routes.Cows) }, floatingActionButton = { FloatingActionButton({ nav.navigate(Routes.AddCow) }) { Icon(AddIcon, "Add cow") } }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Header("My Cows", "${cows.count { it.isActive }} Active Cows", nav) }
            items(cows) { cow ->
                ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate("${Routes.CowDetails}/${cow.cowId}") }, shape = RoundedCornerShape(8.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (cow.photoPath != null) Image(rememberAsyncImagePainter(cow.photoPath), null, Modifier.size(56.dp)) else Icon(CowIcon, null, tint = Primary, modifier = Modifier.size(48.dp))
                        Column(Modifier.weight(1f)) { Text(cow.cowName, fontWeight = FontWeight.Bold); Text("${cow.cowTag} • ${cow.breed}"); Text(if (cow.isActive) "Active" else "Inactive") }
                        IconButton({ vm.markCowInactive(cow) }) { Icon(Icons.Default.CheckCircle, "Mark inactive") }
                        IconButton({ vm.deleteCow(cow) }) { Icon(DeleteIcon, "Delete cow") }
                    }
                }
            }
            if (cows.isEmpty()) item { EmptyState("No cows added yet", "Add Your First Cow") { nav.navigate(Routes.AddCow) } }
        }
    }
}

@Composable
fun AddCowScreen(nav: NavController, vm: FarmViewModel) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }; var tag by remember { mutableStateOf("") }; var breed by remember { mutableStateOf("Jersey") }
    var cost by remember { mutableStateOf("") }; var notes by remember { mutableStateOf("") }; var photo by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photo = vm.compressImage(context, it, "cow") } }
    FormScaffold("Add Cow", nav) {
        FormField(name, "Cow Name *") { name = it }
        FormField(tag, "Cow Tag/Number *") { tag = it }
        FormField(breed, "Breed") { breed = it }
        FormField(cost, "Purchase Cost ₹") { cost = it.filterNum() }
        FormField(notes, "Additional Notes") { notes = it }
        ImagePickerBox(photo, "Cow photo from gallery, compressed in app storage", { picker.launch("image/*") }, { photo = null })
        Button(enabled = name.isNotBlank() && tag.isNotBlank(), onClick = {
            vm.saveCow(Cow(cowName = name, cowTag = tag, breed = breed, dateOfBirth = todayMillis(), purchaseDate = todayMillis(), purchaseCost = cost.toDoubleOrNull() ?: 0.0, photoPath = photo, notes = notes))
            nav.popBackStack()
        }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
    }
}

@Composable
fun CowDetailsScreen(nav: NavController, vm: FarmViewModel, id: Long) {
    val cows by vm.cows.collectAsState(); val profits by vm.cowProfits.collectAsState()
    val cow = cows.firstOrNull { it.cowId == id }; val profit = profits.firstOrNull { it.cowId == id }
    FormScaffold(cow?.cowName ?: "Cow Details", nav) {
        if (cow == null) Text("Cow not found") else {
            if (cow.photoPath != null) Image(rememberAsyncImagePainter(cow.photoPath), null, Modifier.fillMaxWidth().height(180.dp))
            Text("${cow.cowTag} • ${cow.breed}", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Milk", "%.1f L".format(profit?.totalLiters ?: 0.0), MilkIcon, Info, Modifier.weight(1f))
                StatCard("Profit", (profit?.netProfit ?: 0.0).toRupees(), IncomeIcon, if ((profit?.netProfit ?: 0.0) >= 0) Profit else Loss, Modifier.weight(1f))
            }
            Button({ nav.navigate(Routes.AddIncome) }, Modifier.fillMaxWidth()) { Text("Add Income for Cow") }
            OutlinedButton({ nav.navigate(Routes.AddExpense) }, Modifier.fillMaxWidth()) { Text("Add Expense for Cow") }
            OutlinedButton({ vm.markCowInactive(cow); nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Mark Sold/Inactive") }
            OutlinedButton({ vm.deleteCow(cow); nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Delete") }
        }
    }
}

@Composable
fun AddIncomeScreen(nav: NavController, vm: FarmViewModel) {
    val context = LocalContext.current
    val cows by vm.activeCows.collectAsState()
    val settings by vm.settings.collectAsState()
    var cowId by remember { mutableStateOf<Long?>(null) }
    var mLiters by remember { mutableStateOf("") }; var mFat by remember { mutableStateOf("") }; var mSnf by remember { mutableStateOf("") }
    var eLiters by remember { mutableStateOf("") }; var eFat by remember { mutableStateOf("") }; var eSnf by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("42") }; var notes by remember { mutableStateOf("") }; var photo by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photo = vm.compressImage(context, it, "slip") } }
    
    LaunchedEffect(settings.milkPrice) {
        if (price == "42") price = settings.milkPrice.toString()
    }
    
    val liters = (mLiters.toDoubleOrNull() ?: 0.0) + (eLiters.toDoubleOrNull() ?: 0.0)
    val avgFat = weighted(mLiters, mFat, eLiters, eFat); val avgSnf = weighted(mLiters, mSnf, eLiters, eSnf); val amount = liters * (price.toDoubleOrNull() ?: 0.0)
    FormScaffold("Add Income Entry", nav) {
        CowSelector(cows, cowId) { cowId = it }
        SectionTitle("Morning Milking")
        TripleFields(mLiters, { mLiters = it.filterNum() }, mFat, { mFat = it.filterNum() }, mSnf, { mSnf = it.filterNum() })
        SectionTitle("Evening Milking")
        TripleFields(eLiters, { eLiters = it.filterNum() }, eFat, { eFat = it.filterNum() }, eSnf, { eSnf = it.filterNum() })
        MoneyCard("Calculated Income", amount, "Total %.1f L • Fat %.1f%% • SNF %.1f%%".format(liters, avgFat, avgSnf), true)
        FormField(price, "Price per Liter ₹") { price = it.filterNum() }
        ImagePickerBox(photo, "Milk slip image from gallery, compressed and displayed", { picker.launch("image/*") }, { photo = null })
        FormField(notes, "Notes") { notes = it }
        Button(enabled = liters > 0, onClick = {
            vm.saveIncome(IncomeEntry(cowId = cowId, date = todayMillis(), liters = liters, fatPercentage = avgFat, snfPercentage = avgSnf, pricePerLiter = price.toDoubleOrNull() ?: 0.0, totalAmount = amount, morningLiters = mLiters.toDoubleOrNull() ?: 0.0, morningFat = mFat.toDoubleOrNull() ?: 0.0, morningSnf = mSnf.toDoubleOrNull() ?: 0.0, eveningLiters = eLiters.toDoubleOrNull() ?: 0.0, eveningFat = eFat.toDoubleOrNull() ?: 0.0, eveningSnf = eSnf.toDoubleOrNull() ?: 0.0, slipImagePath = photo, notes = notes))
            nav.popBackStack()
        }, modifier = Modifier.fillMaxWidth()) { Text("Save Entry") }
        OutlinedButton({ mLiters = ""; mFat = ""; mSnf = ""; eLiters = ""; eFat = ""; eSnf = ""; photo = null }, Modifier.fillMaxWidth()) { Text("Clear Form") }
    }
}

@Composable
fun AddExpenseScreen(nav: NavController, vm: FarmViewModel) {
    val context = LocalContext.current
    val cows by vm.activeCows.collectAsState()
    var category by remember { mutableStateOf(ExpenseCategory.FODDER) }; var cowId by remember { mutableStateOf<Long?>(null) }
    var amount by remember { mutableStateOf("") }; var desc by remember { mutableStateOf("") }; var qty by remember { mutableStateOf("") }; var unitPrice by remember { mutableStateOf("") }; var notes by remember { mutableStateOf("") }; var photo by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photo = vm.compressImage(context, it, "receipt") } }
    val calcAmount = amount.toDoubleOrNull() ?: ((qty.toDoubleOrNull() ?: 0.0) * (unitPrice.toDoubleOrNull() ?: 0.0))
    FormScaffold("Add Expense", nav) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(ExpenseCategory.entries) { FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it.name.lowercase().replaceFirstChar { c -> c.titlecase() }) }) } }
        CowSelector(cows, cowId, includeGeneral = true) { cowId = it }
        FormField(amount, "Amount ₹ *") { amount = it.filterNum() }
        FormField(desc, "Description *") { desc = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField(qty, "Quantity", Modifier.weight(1f)) { qty = it.filterNum() }
            FormField(unitPrice, "Unit Price", Modifier.weight(1f)) { unitPrice = it.filterNum() }
        }
        MoneyCard("Total Expense", calcAmount, category.name, false)
        ImagePickerBox(photo, "Receipt/bill image from gallery, compressed and displayed", { picker.launch("image/*") }, { photo = null })
        FormField(notes, "Notes") { notes = it }
        Button(enabled = calcAmount > 0 && desc.isNotBlank(), onClick = {
            vm.saveExpense(ExpenseEntry(cowId = cowId, date = todayMillis(), category = category, amount = calcAmount, description = desc, quantity = qty.toDoubleOrNull() ?: 0.0, unitPrice = unitPrice.toDoubleOrNull() ?: 0.0, receiptImagePath = photo, notes = notes))
            nav.popBackStack()
        }, modifier = Modifier.fillMaxWidth()) { Text("Save Expense") }
    }
}

@Composable
fun IncomeListScreen(nav: NavController, vm: FarmViewModel) {
    val incomes by vm.incomes.collectAsState()
    Scaffold(floatingActionButton = { FloatingActionButton({ nav.navigate(Routes.AddIncome) }) { Icon(AddIcon, null) } }, bottomBar = { BottomNav(nav, Routes.Income) }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Header("Income Entries", incomes.sumOf { it.totalAmount }.toRupees(), nav) }
            items(incomes) { ElevatedCard { Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("%.1f L • Fat %.1f%% • SNF %.1f%%".format(it.liters, it.fatPercentage, it.snfPercentage), fontWeight = FontWeight.Bold); Text(formatDate(it.date)); if (it.slipImagePath != null) Text("Image attached") }; Text(it.totalAmount.toRupees(), color = Profit); IconButton({ vm.deleteIncome(it) }) { Icon(DeleteIcon, null) } } } }
        }
    }
}

@Composable
fun ExpenseListScreen(nav: NavController, vm: FarmViewModel) {
    val expenses by vm.expenses.collectAsState()
    Scaffold(floatingActionButton = { FloatingActionButton({ nav.navigate(Routes.AddExpense) }) { Icon(AddIcon, null) } }, bottomBar = { BottomNav(nav, Routes.Expense) }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Header("Expense Entries", expenses.sumOf { it.amount }.toRupees(), nav) }
            items(expenses) { ElevatedCard { Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(it.description, fontWeight = FontWeight.Bold); Text("${it.category} • ${formatDate(it.date)}"); if (it.receiptImagePath != null) Text("Receipt attached") }; Text(it.amount.toRupees(), color = Loss); IconButton({ vm.deleteExpense(it) }) { Icon(DeleteIcon, null) } } } }
        }
    }
}

@Composable
fun AnalyticsScreen(nav: NavController, vm: FarmViewModel) {
    val a by vm.analytics.collectAsState()
    Scaffold(bottomBar = { BottomNav(nav, Routes.Analytics) }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Header("Analytics & Reports", "This Month", nav) }
            item { SimpleLineChart(a.summary.income, a.summary.expense, a.summary.profit) }
            item { SectionTitle("Expense Breakdown") }
            item { PieChart(a.categoryTotals) }
            item { SectionTitle("Cow-wise Profitability") }
            items(a.cowProfits) { CowProfitRow(it.cowName, it.netProfit) }
            item { SectionTitle("Smart Suggestions") }
            items(a.suggestions) { ElevatedCard { Column(Modifier.padding(12.dp)) { Text(it.title, fontWeight = FontWeight.Bold); Text(it.description) } } }
        }
    }
}

@Composable
fun ReportsScreen(nav: NavController, vm: FarmViewModel) {
    val context = LocalContext.current
    var path by remember { mutableStateOf<String?>(null) }
    FormScaffold("Reports", nav) {
        listOf("Monthly Summary", "Annual Report", "Cow-wise Analysis", "Expense Analysis", "Profit Trends", "Custom Date Range").forEach {
            ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CalendarMonth, null, tint = Primary); Spacer(Modifier.width(12.dp)); Text(it, fontWeight = FontWeight.Bold) } }
        }
        Button({ vm.createReport(context) { path = it } }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Download, null); Text(" Generate Monthly PDF") }
        path?.let { Text("PDF generated: $it", color = Primary) }
    }
}

@Composable
fun SettingsScreen(nav: NavController, vm: FarmViewModel) {
    val settings by vm.settings.collectAsState()
    var farmName by remember { mutableStateOf(settings.farmName) }
    var ownerName by remember { mutableStateOf(settings.ownerName) }
    var phoneNumber by remember { mutableStateOf(settings.phoneNumber) }
    var milkPrice by remember { mutableStateOf(settings.milkPrice.toString()) }

    LaunchedEffect(settings) {
        farmName = settings.farmName
        ownerName = settings.ownerName
        phoneNumber = settings.phoneNumber
        milkPrice = settings.milkPrice.toString()
    }

    FormScaffold("Settings", nav) {
        SectionTitle("Farm Information")
        FormField(farmName, "Farm Name") { farmName = it }
        FormField(ownerName, "Owner Name") { ownerName = it }
        FormField(phoneNumber, "Phone Number") { phoneNumber = it.filter { c -> c.isDigit() || c == '+' } }

        SectionTitle("Milk Price Settings")
        FormField(milkPrice, "Default Milk Price ₹") { milkPrice = it.filter { c -> c.isDigit() || c == '.' } }

        Button(
            onClick = {
                vm.saveFarmName(farmName)
                vm.saveOwnerName(ownerName)
                vm.savePhoneNumber(phoneNumber)
                vm.saveMilkPrice(milkPrice.toDoubleOrNull() ?: 42.0)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save Settings") }
    }
}

@Composable
fun HelpScreen(nav: NavController) = FormScaffold("Help", nav) {
    Text("Quick Start Guide", fontWeight = FontWeight.Bold)
    Text("1. Add cows from My Cows.\n2. Record milk income every day.\n3. Log fodder, medical, labor and other expenses.\n4. Check Dashboard and Monthly Reports for profit/loss.")
    Text("Profit = Total Income - Total Expenses.", fontWeight = FontWeight.Bold)
}

@Composable
fun BottomNav(nav: NavController, current: String) {
    NavigationBar {
        listOf(Routes.Home to Icons.Default.Home, Routes.Income to IncomeIcon, Routes.Expense to ExpenseIcon, Routes.Analytics to Icons.Default.Analytics).forEach { (route, icon) ->
            NavigationBarItem(selected = current == route, onClick = { nav.navigate(route) }, icon = { Icon(icon, null) }, label = { Text(route.replaceFirstChar { it.titlecase() }) })
        }
    }
}

@Composable
fun Header(title: String, subtitle: String, nav: NavController) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") }
        Column { Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text(subtitle) }
    }
}

@Composable
fun FormScaffold(title: String, nav: NavController, content: @Composable ColumnScope.() -> Unit) {
    Scaffold { pad -> Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Header(title, "", nav); content() } }
}

@Composable
fun CowSelector(cows: List<Cow>, selected: Long?, includeGeneral: Boolean = false, onSelect: (Long?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (includeGeneral) item { FilterChip(selected == null, { onSelect(null) }, label = { Text("General Farm") }) }
        items(cows) { FilterChip(selected == it.cowId, { onSelect(it.cowId) }, label = { Text(it.cowName) }) }
    }
}

@Composable
fun TripleFields(liters: String, onLiters: (String) -> Unit, fat: String, onFat: (String) -> Unit, snf: String, onSnf: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FormField(liters, "Liters", Modifier.weight(1f), onLiters)
        FormField(fat, "Fat %", Modifier.weight(1f), onFat)
        FormField(snf, "SNF %", Modifier.weight(1f), onSnf)
    }
}

@Composable
fun TransactionRow(text: String, date: String, amount: Double, positive: Boolean) {
    ElevatedCard { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Column { Text(text, fontWeight = FontWeight.Bold); Text(date) }; Text((if (positive) "+" else "-") + amount.toRupees(), color = if (positive) Profit else Loss) } }
}

@Composable
fun EmptyState(title: String, action: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) { Icon(CowIcon, null, tint = Primary, modifier = Modifier.size(64.dp)); Text(title); Button(onClick) { Text(action) } }
}

@Composable
fun SimpleLineChart(income: Double, expense: Double, profit: Double) {
    ElevatedCard(Modifier.fillMaxWidth().height(180.dp), shape = RoundedCornerShape(8.dp)) {
        Canvas(Modifier.fillMaxSize().padding(16.dp)) {
            val max = maxOf(income, expense, kotlin.math.abs(profit), 1.0).toFloat()
            fun y(v: Double) = size.height - ((v.toFloat().coerceAtLeast(0f) / max) * size.height)
            drawLine(Profit, Offset(0f, y(income)), Offset(size.width * .9f, y(income * .75)), strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(Loss, Offset(0f, y(expense)), Offset(size.width * .9f, y(expense * .85)), strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(Info, Offset(0f, y(profit)), Offset(size.width * .9f, y(profit * 1.1)), strokeWidth = 8f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun PieChart(values: Map<ExpenseCategory, Double>) {
    val total = values.values.sum().coerceAtLeast(1.0)
    ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(120.dp)) {
                var start = -90f
                val colors = listOf(Primary, Loss, Info, Color(0xFFFF9800), Color.Gray, Color.Magenta)
                values.values.forEachIndexed { index, value ->
                    val sweep = (value / total * 360).toFloat()
                    drawArc(colors[index % colors.size], start, sweep, false, size = Size(size.width, size.height), style = Stroke(34f))
                    start += sweep
                }
            }
            Column(Modifier.padding(start = 18.dp)) { values.forEach { Text("${it.key}: ${it.value.toRupees()}") } }
        }
    }
}

@Composable
fun CowProfitRow(name: String, profit: Double) {
    val color = if (profit >= 0) Profit else Loss
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(name, fontWeight = FontWeight.Bold); Text(profit.toRupees(), color = color) }
        Box(Modifier.fillMaxWidth().height(8.dp).background(Color.LightGray, RoundedCornerShape(8.dp))) {
            Box(Modifier.fillMaxWidth((kotlin.math.abs(profit) / 10000.0).coerceIn(.08, 1.0).toFloat()).height(8.dp).background(color, RoundedCornerShape(8.dp)))
        }
    }
}

fun String.filterNum(): String = filter { it.isDigit() || it == '.' }
fun weighted(l1: String, v1: String, l2: String, v2: String): Double {
    val a = l1.toDoubleOrNull() ?: 0.0; val b = l2.toDoubleOrNull() ?: 0.0
    val av = v1.toDoubleOrNull() ?: 0.0; val bv = v2.toDoubleOrNull() ?: 0.0
    return if (a + b > 0) ((a * av) + (b * bv)) / (a + b) else 0.0
}
