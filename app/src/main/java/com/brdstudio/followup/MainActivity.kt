package com.brdstudio.followup

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.ui.AccountScreen
import com.brdstudio.followup.ui.BackupScreen
import com.brdstudio.followup.ui.CustomerDetailScreen
import com.brdstudio.followup.ui.CustomersScreen
import com.brdstudio.followup.ui.DashboardScreen
import com.brdstudio.followup.ui.EditCustomerScreen
import com.brdstudio.followup.ui.EditInquiryScreen
import com.brdstudio.followup.ui.FollowUpTheme
import com.brdstudio.followup.ui.InquiryScreen
import com.brdstudio.followup.ui.LockScreen
import com.brdstudio.followup.ui.AccentContainer
import com.brdstudio.followup.ui.Muted
import com.brdstudio.followup.ui.NavColor
import com.brdstudio.followup.ui.Teal
import com.brdstudio.followup.util.Auth
import com.brdstudio.followup.util.Backup
import com.brdstudio.followup.util.Reminder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = Repo.get(this)
        setContent {
            FollowUpTheme(repo.data.settings.theme) {
                AppRoot(repo, this)
            }
        }
    }
}

private const val DASH = "dash"
private const val CUSTOMERS = "customers"
private const val ACCOUNT = "account"
private const val BACKUP = "backup"
private const val INQUIRY = "inquiry"

@Composable
private fun AppRoot(repo: Repo, activity: FragmentActivity) {
    val settings = repo.data.settings

    var appUnlocked by remember { mutableStateOf(false) }
    var accountUnlocked by remember { mutableStateOf(false) }
    var leftAt by remember { mutableLongStateOf(0L) }

    val canLock = Auth.canLock(activity)
    val appGateOn = settings.lockWholeApp && canLock
    val accountGateOn = settings.lockAccount && canLock

    // Re-lock after the app has been away longer than the auto-lock time.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, settings.autoLockMinutes) {
        val obs = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> leftAt = System.currentTimeMillis()
                Lifecycle.Event.ON_START -> {
                    val away = System.currentTimeMillis() - leftAt
                    if (leftAt > 0L && away > settings.autoLockMinutes * 60_000L) {
                        appUnlocked = false
                        accountUnlocked = false
                    }
                }
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    // Automatic backup, when a backup file has been chosen on the Backup page.
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val st = repo.data.settings
        val aDay = 24 * 60 * 60 * 1000L
        if (st.backupOnOpen && st.backupUri.isNotBlank() &&
            System.currentTimeMillis() - st.lastBackup > aDay
        ) {
            runBackup(context, repo)
        }
    }
    LaunchedEffect(repo.revision) {
        val st = repo.data.settings
        if (repo.revision > 0 && st.backupAfterChange && st.backupUri.isNotBlank()) {
            delay(2_000)
            runBackup(context, repo)
        }
    }

    if (appGateOn && !appUnlocked) {
        LockScreen(
            title = "Follow UP is locked",
            message = "Verify it is you to open the app.",
            activity = activity,
            onUnlocked = { appUnlocked = true },
            onBack = null
        )
        return
    }

    val nav = rememberNavController()

    // Make sure tomorrow's reminder is set, and open the Inquiry tab when a reminder was tapped.
    LaunchedEffect(Unit) {
        Reminder.schedule(context, repo.data.settings)
        if (activity.intent?.getStringExtra(Reminder.EXTRA_OPEN) == Reminder.OPEN_INQUIRY) {
            activity.intent.removeExtra(Reminder.EXTRA_OPEN)
            nav.navigate(INQUIRY)
        }
    }

    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = route == DASH || route == CUSTOMERS || route == INQUIRY || route == ACCOUNT || route == BACKUP

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = NavColor) {
                    BarItem(Icons.Default.Home, "Home", route == DASH) {
                        nav.navigate(DASH) { popUpTo(DASH) { inclusive = true } }
                    }
                    BarItem(Icons.Default.People, "Customers", route == CUSTOMERS) {
                        nav.navigate(CUSTOMERS) { launchSingleTop = true }
                    }
                    BarItem(Icons.Default.ContactPhone, "Inquiry", route == INQUIRY) {
                        nav.navigate(INQUIRY) { launchSingleTop = true }
                    }
                    BarItem(Icons.Default.Lock, "My Account", route == ACCOUNT) {
                        nav.navigate(ACCOUNT) { launchSingleTop = true }
                    }
                    BarItem(Icons.Default.CloudUpload, "Backup", route == BACKUP) {
                        nav.navigate(BACKUP) { launchSingleTop = true }
                    }
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = DASH,
            modifier = Modifier.padding(inner)
        ) {
            composable(DASH) {
                DashboardScreen(
                    repo = repo,
                    onOpenCustomer = { id -> nav.navigate("detail/$id") },
                    onSeeAll = { nav.navigate(CUSTOMERS) },
                    onAdd = { nav.navigate("edit/new") }
                )
            }
            composable(CUSTOMERS) {
                CustomersScreen(
                    repo = repo,
                    onOpenCustomer = { id -> nav.navigate("detail/$id") },
                    onAdd = { nav.navigate("edit/new") }
                )
            }
            composable("detail/{id}") { backStack ->
                val id = backStack.arguments?.getString("id").orEmpty()
                CustomerDetailScreen(
                    repo = repo,
                    customerId = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate("edit/$id") }
                )
            }
            composable("edit/{id}") { backStack ->
                val id = backStack.arguments?.getString("id").orEmpty()
                EditCustomerScreen(
                    repo = repo,
                    customerId = if (id == "new") null else id,
                    onDone = { nav.popBackStack() }
                )
            }
            composable(INQUIRY) {
                InquiryScreen(
                    repo = repo,
                    onOpen = { id -> nav.navigate("inquiryedit/$id") },
                    onAdd = { nav.navigate("inquiryedit/new") }
                )
            }
            composable("inquiryedit/{id}") { backStack ->
                val id = backStack.arguments?.getString("id").orEmpty()
                EditInquiryScreen(
                    repo = repo,
                    inquiryId = if (id == "new") null else id,
                    onDone = { nav.popBackStack() }
                )
            }
            composable(ACCOUNT) {
                if (accountGateOn && !accountUnlocked) {
                    LockScreen(
                        title = "My Account is locked",
                        message = "Payments and income are private. Verify it is you to open this page.",
                        activity = activity,
                        onUnlocked = { accountUnlocked = true },
                        onBack = { nav.navigate(DASH) { popUpTo(DASH) { inclusive = true } } }
                    )
                } else {
                    AccountScreen(
                        repo = repo,
                        activity = activity,
                        onLockNow = { accountUnlocked = false },
                        onOpenCustomer = { id -> nav.navigate("detail/$id") }
                    )
                }
            }
            composable(BACKUP) {
                BackupScreen(repo = repo, activity = activity)
            }
        }
    }
}

/** Writes the current data to the backup file that was chosen on the Backup page. */
private suspend fun runBackup(context: Context, repo: Repo) {
    val st = repo.data.settings
    if (st.backupUri.isBlank()) return
    val snapshot = repo.data
    val ok = withContext(Dispatchers.IO) {
        Backup.write(context, Uri.parse(st.backupUri), repo.exportJson(snapshot))
    }
    if (ok) repo.markBackedUp(st.backupUri, st.backupName, System.currentTimeMillis())
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 11.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Teal,
            selectedTextColor = Teal,
            unselectedIconColor = Muted,
            unselectedTextColor = Muted,
            indicatorColor = AccentContainer
        )
    )
}
