package `in`.aksharanvay.tictactoe

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import `in`.aksharanvay.tictactoe.audio.FeedbackController
import `in`.aksharanvay.tictactoe.data.DeviceIdStore
import `in`.aksharanvay.tictactoe.data.LocalDataPolicy
import `in`.aksharanvay.tictactoe.data.ScoreRepository
import `in`.aksharanvay.tictactoe.data.SettingsRepository
import `in`.aksharanvay.tictactoe.data.SharedPreferencesStore
import `in`.aksharanvay.tictactoe.data.Storage
import `in`.aksharanvay.tictactoe.data.ThemeMode
import `in`.aksharanvay.tictactoe.game.GameMode
import `in`.aksharanvay.tictactoe.net.ContactApi
import `in`.aksharanvay.tictactoe.net.DeviceInfo
import `in`.aksharanvay.tictactoe.net.SecureTokenStore
import `in`.aksharanvay.tictactoe.net.TokenApi
import `in`.aksharanvay.tictactoe.net.TokenRegistrar
import `in`.aksharanvay.tictactoe.push.FirebasePush
import `in`.aksharanvay.tictactoe.push.PushPermission
import `in`.aksharanvay.tictactoe.push.PushTokenStore
import `in`.aksharanvay.tictactoe.ui.PlatformIntents
import `in`.aksharanvay.tictactoe.ui.XoloNavigator
import `in`.aksharanvay.tictactoe.ui.screen.AboutScreen
import `in`.aksharanvay.tictactoe.ui.screen.ContactScreen
import `in`.aksharanvay.tictactoe.ui.screen.GameScreen
import `in`.aksharanvay.tictactoe.ui.screen.HomeScreen
import `in`.aksharanvay.tictactoe.ui.screen.SettingsScreen
import `in`.aksharanvay.tictactoe.ui.screen.SplashScreen
import `in`.aksharanvay.tictactoe.ui.screen.XoloScreen
import `in`.aksharanvay.tictactoe.ui.view.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), XoloNavigator {

    private lateinit var viewModel: XoloViewModel
    private lateinit var feedback: FeedbackController
    private lateinit var host: FrameLayout
    private lateinit var pushStore: PushTokenStore
    private lateinit var notificationPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var tokenRegistrar: TokenRegistrar

    private var currentScreen: XoloScreen? = null
    private var screenKey: String = KEY_HOME
    private var wasStopped = false
    private var recreatingForTheme = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val settingsPreferences = applicationContext.getSharedPreferences(
            Storage.SETTINGS,
            MODE_PRIVATE
        )
        val settingsRepository = SettingsRepository(SharedPreferencesStore(settingsPreferences))
        val settings = settingsRepository.load()
        val dark = when (settings.theme) {
            ThemeMode.SYSTEM -> isSystemNight()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        setTheme(if (dark) R.style.Theme_Xolo_Dark else R.style.Theme_Xolo_Light)

        super.onCreate(savedInstanceState)

        val scoreRepository = ScoreRepository(
            SharedPreferencesStore(getSharedPreferences(Storage.SCORES, MODE_PRIVATE))
        )
        val deviceIdStore = DeviceIdStore(
            SharedPreferencesStore(getSharedPreferences(Storage.IDENTITY, MODE_PRIVATE))
        )
        val contactApi = ContactApi()
        viewModel = ViewModelProvider(
            this,
            XoloViewModel.Factory(
                settingsRepository,
                scoreRepository,
                contactApi,
                deviceIdStore
            )
        )[XoloViewModel::class.java]
        feedback = FeedbackController(this)

        pushStore = PushTokenStore(
            SharedPreferencesStore(getSharedPreferences(Storage.PUSH, MODE_PRIVATE))
        )
        notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            pushStore.savePermissionStatus(if (granted) PushPermission.GRANTED else PushPermission.DENIED)
            if (granted) FirebasePush.refreshTokenAsync(pushStore, applicationContext)
        }
        FirebasePush.ensureReady(applicationContext)
        if (PushPermission.needsRequest(this, pushStore)) {
            pushStore.markAsked()
            notificationPermissionLauncher.launch(PushPermission.POST_NOTIFICATIONS)
        }

        tokenRegistrar = TokenRegistrar(
            deviceIdStore = deviceIdStore,
            tokenApi = TokenApi(),
            tokenStore = SecureTokenStore(applicationContext),
            deviceInfo = DeviceInfo.fromAndroid(),
            pushSnapshot = { FirebasePush.snapshotBlocking(applicationContext, pushStore) }
        )
        tokenRegistrar.registerOnColdLaunch()

        setContentView(R.layout.activity_main)
        host = findViewById(R.id.screen_host)

        onBackPressedDispatcher.addCallback(this) {
            val screen = currentScreen
            if (screen != null && screen.onBackPressed()) return@addCallback
            if (screenKey == KEY_HOME || screen == null) {
                finish()
            } else {
                goHome()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        currentScreen?.render(state)
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        feedback.gameEvent(event, viewModel.uiState.value.settings)
                    }
                }
            }
        }

        if (savedInstanceState == null && !viewModel.splashShown) {
            showSplash()
        } else {
            restoreScreen(savedInstanceState?.getString(KEY_SCREEN) ?: KEY_HOME)
        }
    }

    override fun onStart() {
        super.onStart()
        if (wasStopped) {
            wasStopped = false
            tokenRegistrar.registerOnResume()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && !recreatingForTheme) {
            wasStopped = true
            tokenRegistrar.markBackgrounded()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_SCREEN, screenKey)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        feedback.release()
        super.onDestroy()
    }

    private fun isSystemNight(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private fun showSplash() {
        val splash = SplashScreen(this) {
            viewModel.markSplashShown()
            if (screenKey == KEY_SPLASH) showHome()
        }
        showImmediate(splash, KEY_SPLASH)
    }

    private fun restoreScreen(key: String) {
        when (key) {
            KEY_GAME_FRIEND -> {
                if (viewModel.uiState.value.game?.mode == GameMode.FRIEND) {
                    openGame(GameMode.FRIEND)
                } else {
                    showHome()
                }
            }
            KEY_GAME_COMPUTER -> openGame(GameMode.COMPUTER)
            KEY_SETTINGS -> goSettings()
            KEY_ABOUT -> goAbout()
            KEY_CONTACT -> goContact()
            KEY_SPLASH -> showSplash()
            else -> showHome()
        }
    }

    private fun showHome() {
        navigate(HomeScreen(this, this), KEY_HOME)
    }

    private fun openGame(mode: GameMode) {
        navigate(GameScreen(this, mode, viewModel, this), keyFor(mode))
    }

    private fun showImmediate(screen: XoloScreen, key: String) {
        host.removeAllViews()
        currentScreen = screen
        screenKey = key
        host.addView(
            screen,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        screen.onShown()
        screen.render(viewModel.uiState.value)
    }

    private fun navigate(screen: XoloScreen, key: String) {
        val old = currentScreen
        if (old != null) {
            old.onHidden()
            old.animate()
                .alpha(0f)
                .translationY(-dp(8f))
                .setDuration(150L)
                .withEndAction { host.removeView(old) }
                .start()
        }

        currentScreen = screen
        screenKey = key
        host.addView(
            screen,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        screen.alpha = 0f
        screen.translationY = dp(12f)
        screen.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(270L)
            .start()

        screen.onShown()
        screen.render(viewModel.uiState.value)
    }

    override fun goHome() {
        if (screenKey != KEY_HOME) showHome()
    }

    override fun goSettings() {
        navigate(SettingsScreen(this, viewModel, this), KEY_SETTINGS)
    }

    override fun goAbout() {
        navigate(AboutScreen(this, this), KEY_ABOUT)
    }

    override fun goContact() {
        viewModel.resetContact()
        navigate(ContactScreen(this, viewModel, this), KEY_CONTACT)
    }

    override fun rateApp() {
        PlatformIntents.rateApp(this)
    }

    override fun shareApp() {
        PlatformIntents.shareApp(this)
    }

    override fun openUrl(url: String) {
        PlatformIntents.openUrl(this, url)
    }

    override fun manageNotifications() {
        if (PushPermission.needsRequest(this, pushStore)) {
            pushStore.markAsked()
            notificationPermissionLauncher.launch(PushPermission.POST_NOTIFICATIONS)
        } else {
            PlatformIntents.openNotificationSettings(this)
        }
    }

    /**
     * Clears local settings, scores, authentication, encrypted credentials, and
     * caches, resets the launch guard, and restarts into a clean state.
     *
     * The device_id UUID (`Storage.IDENTITY`) and the FCM registration token
     * (`Storage.PUSH`) are explicitly preserved so the install keeps its identity
     * and notification registration across a local wipe.
     */
    override fun deleteLocalData() {
        TokenRegistrar.resetLaunchGuard()
        LocalDataPolicy.clearedPreferences.forEach { name ->
            getSharedPreferences(name, MODE_PRIVATE).edit().clear().commit()
        }
        SecureTokenStore(applicationContext).clear()
        cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        restartApp()
    }

    private fun restartApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finishAffinity()
    }

    override fun playFriend() {
        viewModel.startFriendGame()
        openGame(GameMode.FRIEND)
    }

    override fun playComputer() {
        viewModel.clearGame()
        openGame(GameMode.COMPUTER)
    }

    override fun tapFeedback() {
        feedback.tap(viewModel.uiState.value.settings)
    }

    override fun applyTheme() {
        recreatingForTheme = true
        recreate()
    }

    private fun keyFor(mode: GameMode): String = when (mode) {
        GameMode.FRIEND -> KEY_GAME_FRIEND
        GameMode.COMPUTER -> KEY_GAME_COMPUTER
    }

    private companion object {
        const val KEY_SCREEN = "xolo_screen"
        const val KEY_HOME = "home"
        const val KEY_SPLASH = "splash"
        const val KEY_GAME_FRIEND = "game_friend"
        const val KEY_GAME_COMPUTER = "game_computer"
        const val KEY_SETTINGS = "settings"
        const val KEY_ABOUT = "about"
        const val KEY_CONTACT = "contact"
    }
}
