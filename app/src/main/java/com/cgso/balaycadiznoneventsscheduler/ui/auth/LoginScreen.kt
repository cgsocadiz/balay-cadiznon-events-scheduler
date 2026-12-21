package com.cgso.balaycadiznoneventsscheduler.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.CgsoLogoBadge
import com.cgso.balaycadiznoneventsscheduler.ui.components.ThemeToggleButton
import com.cgso.balaycadiznoneventsscheduler.ui.components.SaaSCard
import com.cgso.balaycadiznoneventsscheduler.ui.theme.BalayCadiznonEventsSchedulerTheme
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale

@Composable
fun LoginScreen(
    email: String,
    password: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val uiScale = LocalUiScale.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = uiScale.dp(20.dp), vertical = uiScale.dp(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = uiScale.dp(440.dp))
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CgsoLogoBadge(
                size = 104.dp,
                cornerRadius = 20.dp,
                innerPadding = 8.dp
            )

            Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

            Text(
                text = "Balay Cadiznon",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
            Text(
                text = "CGSO Events Scheduler & Payment Tracker",
                style = MaterialTheme.typography.bodyMedium,
                color = LocalStatusColors.current.mutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(uiScale.dp(24.dp)))

            SaaSCard(contentPadding = 20) {
                Text(
                    text = "Office Sign In",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
                Text(
                    text = "Sign in with your authorized CGSO office credentials.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalStatusColors.current.mutedText
                )

                Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Office Email") },
                    placeholder = { Text("staff@cadizcity.gov.ph") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(
                                text = if (passwordVisible) "Hide" else "Show",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSignIn() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(uiScale.dp(12.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(uiScale.dp(18.dp)))

                Button(
                    onClick = onSignIn,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(uiScale.dp(48.dp))
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(uiScale.iconDp(20.dp)),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = LocalStatusColors.current.cardBorder
                    )
                    Text(
                        text = "or",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalStatusColors.current.mutedText,
                        modifier = Modifier.padding(horizontal = uiScale.dp(12.dp))
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = LocalStatusColors.current.cardBorder
                    )
                }

                Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))

                OutlinedButton(
                    onClick = onGoogleSignIn,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(uiScale.dp(48.dp))
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(uiScale.dp(22.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "G",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(uiScale.dp(10.dp)))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))
            Text(
                text = "Restricted to authorized CGSO office staff (10-seat office portal).",
                style = MaterialTheme.typography.bodySmall,
                color = LocalStatusColors.current.mutedText,
                textAlign = TextAlign.Center
            )
        }

        // Drawn last so it stays on top of the scrollable form and always receives taps
        ThemeToggleButton(
            size = 40.dp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
fun AccessRestrictedScreen(
    email: String,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(uiScale.dp(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        SaaSCard(
            modifier = Modifier.widthIn(max = uiScale.dp(440.dp)),
            contentPadding = 24
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(uiScale.dp(52.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = AppIcons.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(uiScale.iconDp(26.dp))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(uiScale.dp(16.dp)))
                Text(
                    text = "Access Restricted",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                Text(
                    text = "The account \"$email\" is not listed as an active CGSO office member in Balay Cadiznon Events Scheduler. Please contact your CGSO administrator to activate your account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalStatusColors.current.mutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(uiScale.dp(20.dp)))
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = uiScale.dp(44.dp))
                ) {
                    Text("Sign Out")
                }
            }
        }
    }
}

@Composable
fun FirebaseSetupPendingScreen(
    modifier: Modifier = Modifier
) {
    val uiScale = LocalUiScale.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(uiScale.dp(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        SaaSCard(
            modifier = Modifier.widthIn(max = uiScale.dp(480.dp)),
            contentPadding = 24
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CgsoLogoBadge(
                    size = 88.dp,
                    cornerRadius = 18.dp,
                    innerPadding = 6.dp
                )
                Spacer(modifier = Modifier.height(uiScale.dp(14.dp)))
                Text(
                    text = "Firebase Setup Required",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(uiScale.dp(8.dp)))
                Text(
                    text = "Add app/google-services.json from your Firebase project (package: com.cgso.balaycadiznoneventsscheduler) and rebuild to enable CGSO sign-in and Cloud Firestore sync.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalStatusColors.current.mutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(uiScale.dp(12.dp)))
                Text(
                    text = "firestore.rules & firebase.json are already configured in the project root.",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    BalayCadiznonEventsSchedulerTheme {
        LoginScreen(
            email = "cgso.manager@cadizcity.gov.ph",
            password = "password",
            isSubmitting = false,
            errorMessage = null,
            onEmailChange = {},
            onPasswordChange = {},
            onSignIn = {},
            onGoogleSignIn = {}
        )
    }
}
