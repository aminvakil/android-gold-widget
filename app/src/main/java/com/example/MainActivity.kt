package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.*
import com.example.util.GoldFormatter
import com.example.viewmodel.GoldViewModel
import com.example.viewmodel.UiState

class MainActivity : ComponentActivity() {
    private val viewModel: GoldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    GoldAppScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldAppScreen(
    viewModel: GoldViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // Notification Permission Handling
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "اعلانات با موفقیت فعال شد", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "در صورت عدم صدور مجوز، هشدارهای تغییر قیمت ارسال نخواهند شد", Toast.LENGTH_LONG).show()
        }
    }

    // Gradient background containing subtle luxurious golden ambient glows
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040404),
                        Color(0xFF0D0D11),
                        Color(0xFF131318)
                    )
                )
            )
            .drawBehind {
                // Background ambient soft gold circle top-right
                drawCircle(
                    color = Color(0x06E5B539),
                    radius = 350.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width * 1.1f, size.height * 0.1f)
                )
                // Background ambient soft gold circle bottom-left
                drawCircle(
                    color = Color(0x04E1B33B),
                    radius = 450.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width * -0.2f, size.height * 0.8f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.loadData() },
                    modifier = Modifier
                        .background(Color(0xFF1C1C22), CircleShape)
                        .testTag("refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Price",
                        tint = GoldPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "قیمت لحظه‌ای طلا",
                        color = GoldPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = "بروزرسانی مستقیم از بازار تهران",
                        color = OnDarkSurface,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right
                    )
                }
            }

            // Main State Container
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = GoldPrimary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "در حال دریافت اطلاعات بازار...",
                                color = OnDarkSurface,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                            .border(1.dp, Color(0xFF8C3425), RoundedCornerShape(16.dp))
                            .background(Color(0xFF1E1413), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = Color(0xFFE55D44),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = state.message,
                                color = Color(0xFFF78A78),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadData() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("تلاش مجدد", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    // Real-time Giant Gold Display Card
                    LuxuryPriceCard(
                        priceInRials = state.priceInRials,
                        timestamp = state.timestamp,
                        onRefresh = { viewModel.loadData() }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Quick equivalents section (derived weights)
                    EquivalentSection(basePrice = state.priceInRials)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Sudden Change Alerts Configuring Section
                    ConfigureAlertsSection(
                        state = state,
                        hasPermission = hasNotificationPermission,
                        onRequestPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onToggleAlerts = { enabled -> viewModel.setAlertsEnabled(enabled) },
                        onSelectPercent = { percent -> viewModel.setAlertPercent(percent) },
                        onSavePriceThresholds = { above, below ->
                            viewModel.setPriceAboveLimit(above)
                            viewModel.setPriceBelowLimit(below)
                            Toast.makeText(context, "محدوده‌های قیمت با موفقیت ثبت شدند", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Information guide on Widget creation
            WidgetGuideCard()

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun LuxuryPriceCard(
    priceInRials: Long,
    timestamp: String,
    onRefresh: () -> Unit
) {
    val parsedTime = GoldFormatter.parseAndFormatTimestamp(timestamp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1C1C22),
                        Color(0xFF121215)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(GoldPrimary, Color(0x33E5B539))),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live blinking status tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .background(Color(0xFF131317), CircleShape)
                    .border(0.5.dp, Color(0x33FFFFFF), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color(0xFF4CAF50), CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "نرخ پایه بازار تهران (زنده)",
                    color = OnDarkSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Tomans display
            Text(
                text = GoldFormatter.formatOnlyNumber(priceInRials / 10),
                color = GoldAccent,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
            Text(
                text = "تومان (هر گرم طلای ۱۸ عیار)",
                color = OnDarkBg,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Rials details
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .background(Color(0x2A000000), RoundedCornerShape(12.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = GoldFormatter.formatRials(priceInRials),
                    color = OnDarkSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "نرخ معادل ریالی",
                    color = OnDarkSurface,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Last updated details
            Divider(color = Color(0xFF26262D), thickness = 0.5.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = OnDarkSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "آخرین زمان بروزرسانی: $parsedTime",
                    color = OnDarkSurface,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun EquivalentSection(basePrice: Long) {
    val mithqalPrice = basePrice * 4.3318 // 1 Mithqal (Carat 18 = 17.6) equivalent factor roughly
    val goldCoinPrice = basePrice * 8.13 // rough premium factor

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "محاسبات و نرخ‌های معادل",
            color = GoldPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.End)
                .padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mithqal Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(0.5.dp, Color(0xFF2B2B33), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131317))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "مظنه طلا (مثقال)", color = OnDarkSurface, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = GoldFormatter.formatOnlyNumber((mithqalPrice / 10).toLong()),
                        color = GoldLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "تومان", color = OnDarkSurface, fontSize = 9.sp)
                }
            }

            // Standard Weight Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(0.5.dp, Color(0xFF2B2B33), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131317))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "حباب تقریبی سکه", color = OnDarkSurface, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = GoldFormatter.formatOnlyNumber((goldCoinPrice / 10).toLong()),
                        color = GoldLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "تومان دفتری", color = OnDarkSurface, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun ConfigureAlertsSection(
    state: UiState.Success,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onToggleAlerts: (Boolean) -> Unit,
    onSelectPercent: (Float) -> Unit,
    onSavePriceThresholds: (Long, Long) -> Unit
) {
    var txtAboveLimit by remember { mutableStateOf(if (state.priceAbove > 0) (state.priceAbove / 10).toString() else "") }
    var txtBelowLimit by remember { mutableStateOf(if (state.priceBelow > 0) (state.priceBelow / 10).toString() else "") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131317))
            .border(0.5.dp, Color(0xFF2B2B33), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            // Header Alerts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = state.alertsEnabled,
                    onCheckedChange = onToggleAlerts,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = GoldPrimary,
                        uncheckedTrackColor = Color(0xFF2A2A33)
                    ),
                    modifier = Modifier.testTag("alert_toggle")
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "تنظیم هشدارهای لحظه‌ای",
                        color = GoldPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Alerts",
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Check Permission Notice Badge
            if (!hasPermission) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x33FFC107))
                        .clickable { onRequestPermission() }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Allow",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "نیاز به صدور مجوز اعلانات گوشی است (کلیک کنید)",
                        color = Color(0xFFFFD54F),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Active/Inactive visibility
            AnimatedVisibility(visible = state.alertsEnabled) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "۱. حساسیت اعلام تغییر ناگهانی قیمت طلا:",
                        color = OnDarkBg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Percentage Chips selections
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val percentages = listOf(0.5f, 1.0f, 2.0f, 5.0f)
                        percentages.forEach { pct ->
                            val isSelected = pct == state.alertPercent
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GoldPrimary else Color(0xFF1E1E24))
                                    .clickable { onSelectPercent(pct) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = com.example.util.GoldFormatter.toPersianDigits("$pct %"),
                                    color = if (isSelected) Color.Black else OnDarkBg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "۲. هشدار محدوده عبور قیمت (به تومان):",
                        color = OnDarkBg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Above price input
                    OutlinedTextField(
                        value = txtAboveLimit,
                        onValueChange = { txtAboveLimit = it },
                        label = { Text("هنگامی که قیمت بالاتر رفت از:", color = OnDarkSurface) },
                        placeholder = { Text("مثلا ۱۸,۵۰۰,۰۰۰", color = Color.Gray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = Color(0xFF2C2C35),
                            focusedLabelColor = GoldPrimary,
                            focusedTextColor = OnDarkBg,
                            unfocusedTextColor = OnDarkBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )

                    // Below price input
                    OutlinedTextField(
                        value = txtBelowLimit,
                        onValueChange = { txtBelowLimit = it },
                        label = { Text("هنگامی که قیمت پایین‌تر آمد از:", color = OnDarkSurface) },
                        placeholder = { Text("مثلا ۱۷,۹۰۰,۰۰۰", color = Color.Gray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = Color(0xFF2C2C35),
                            focusedLabelColor = GoldPrimary,
                            focusedTextColor = OnDarkBg,
                            unfocusedTextColor = OnDarkBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    // Save ranges button
                    Button(
                        onClick = {
                            val valAbove = txtAboveLimit.toLongOrNull()?.let { it * 10 } ?: 0L
                            val valBelow = txtBelowLimit.toLongOrNull()?.let { it * 10 } ?: 0L
                            onSavePriceThresholds(valAbove, valBelow)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ذخیره محدوده هشدارها",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetGuideCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131317))
            .border(0.5.dp, Color(0xFF2B2B33), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "آموزش نصب ویجت رو گوشی",
                    color = GoldPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Guide",
                    tint = GoldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "۱. روی فضای خالی صفحه اصلی مانیتور گوشی خود کلیک طولانی کنید.\n" +
                        "۲. از منوی باز شده گزینه Widgets (ابزارک‌ها) را انتخاب کنید.\n" +
                        "۳. برنامه «قیمت لحظه‌ای طلا» را جستجو و ویجت آن را روی دسکتاپ بکشید.\n" +
                        "۴. این ویجت هر ۲۰ الی ۳۰ دقیقه به صورت خودکار قیمت‌ها را رصد می‌کند؛ همچنین با کلیک بر روی دکمه چرخشی ویجت نیز در هر زمان می‌توانید آن را دستی بروزرسانی کنید.",
                color = OnDarkSurface,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Right
            )
        }
    }
}
