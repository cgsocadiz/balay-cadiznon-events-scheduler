package com.cgso.balaycadiznoneventsscheduler

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cgso.balaycadiznoneventsscheduler.data.repository.AuthSessionState
import com.cgso.balaycadiznoneventsscheduler.ui.auth.AccessRestrictedScreen
import com.cgso.balaycadiznoneventsscheduler.ui.auth.AuthViewModel
import com.cgso.balaycadiznoneventsscheduler.ui.auth.FirebaseSetupPendingScreen
import com.cgso.balaycadiznoneventsscheduler.ui.auth.GoogleSignInHelper
import com.cgso.balaycadiznoneventsscheduler.ui.auth.GoogleSignInResult
import com.cgso.balaycadiznoneventsscheduler.ui.auth.LoginScreen
import com.cgso.balaycadiznoneventsscheduler.ui.navigation.MainAppScaffold
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleViewModel
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as BalayCadiznonApp).container

        setContent {
            BalayCadiznonEventsSchedulerTheme {
                BalayCadiznonRoot(container = container)
            }
        }
    }
}

@Composable
private fun BalayCadiznonRoot(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(container.authRepository)
    )
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    when (val session = authUiState.sessionState) {
        AuthSessionState.FirebaseNotConfigured -> {
            FirebaseSetupPendingScreen()
        }

        AuthSessionState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(strokeWidth = 2.5.dp)
            }
        }

        AuthSessionState.Unauthenticated -> {
            LoginScreen(
                email = authUiState.email,
                password = authUiState.password,
                isSubmitting = authUiState.isSubmitting,
                errorMessage = authUiState.errorMessage,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onSignIn = authViewModel::signIn,
                onGoogleSignIn = {
                    coroutineScope.launch {
                        when (val result = GoogleSignInHelper.requestGoogleIdToken(context)) {
                            is GoogleSignInResult.Success -> authViewModel.signInWithGoogleIdToken(result.idToken)
                            GoogleSignInResult.Cancelled -> Unit
                            is GoogleSignInResult.Failure -> authViewModel.onGoogleSignInError(result.message)
                        }
                    }
                }
            )
        }

        is AuthSessionState.UnauthorizedMember -> {
            AccessRestrictedScreen(
                email = session.email,
                onSignOut = authViewModel::signOut
            )
        }

        is AuthSessionState.Authenticated -> {
            val scheduleViewModel: ScheduleViewModel = viewModel(
                factory = ScheduleViewModel.Factory(
                    eventRepository = container.eventRepository,
                    venueRepository = container.venueRepository,
                    appUpdateRepository = container.appUpdateRepository
                )
            )
            MainAppScaffold(
                currentMember = session.member,
                officeMembers = authUiState.officeMembers,
                scheduleViewModel = scheduleViewModel,
                onSignOut = authViewModel::signOut
            )
        }
    }
}
