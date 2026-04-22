package mofo.com.pestscout.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.local.SessionExpiredEvent
import mofo.com.pestscout.data.local.TokenManager
import mofo.com.pestscout.ui.common.theme.PestScoutTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var tokenManager: TokenManager
    @Inject lateinit var sessionExpiredEvent: SessionExpiredEvent

    private var hadAuthenticatedSession = false
    private val inactivityHandler = Handler(Looper.getMainLooper())
    private val inactivityTimeoutMs = 10L * 60 * 1000

    private val logoutRunnable = Runnable {
        tokenManager.clearSession()
        restartToLogin()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hadAuthenticatedSession = tokenManager.isLoggedIn()
        enableEdgeToEdge()
        observeSessionExpiry()

        setContent {
            PestScoutTheme {
                PestScoutNavHost()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (tokenManager.isLoggedIn()) {
            hadAuthenticatedSession = true
            resetInactivityTimer()
        } else {
            inactivityHandler.removeCallbacks(logoutRunnable)
            if (hadAuthenticatedSession) {
                restartToLogin()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        inactivityHandler.removeCallbacks(logoutRunnable)
    }

    override fun onDestroy() {
        inactivityHandler.removeCallbacks(logoutRunnable)
        super.onDestroy()
    }

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN) {
            resetInactivityTimer()
        }
        return super.dispatchTouchEvent(event)
    }

    private fun observeSessionExpiry() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionExpiredEvent.expired.collect {
                    restartToLogin()
                }
            }
        }
    }

    private fun resetInactivityTimer() {
        inactivityHandler.removeCallbacks(logoutRunnable)
        if (tokenManager.isLoggedIn()) {
            hadAuthenticatedSession = true
            inactivityHandler.postDelayed(logoutRunnable, inactivityTimeoutMs)
        }
    }

    private fun restartToLogin() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
