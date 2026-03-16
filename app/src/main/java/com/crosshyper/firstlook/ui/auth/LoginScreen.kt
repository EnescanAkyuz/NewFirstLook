package com.crosshyper.firstlook.ui.auth

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.crosshyper.firstlook.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch

private const val LOGIN_SCREEN_TAG = "LoginScreen"

private fun googleSignInErrorMessage(error: Throwable): String {
    return when (error) {
        is androidx.credentials.exceptions.GetCredentialCancellationException -> "Google girisi iptal edildi."
        is NoCredentialException -> "Google hesabi bulunamadi veya OAuth/SHA ayari eksik. Cihaza Google hesabi ekleyip tekrar deneyin."
        is androidx.credentials.exceptions.GetCredentialProviderConfigurationException -> "Google giris saglayicisi kullanilamiyor. Google Play Services guncel mi kontrol et."
        else -> "Google girisi basarisiz oldu. Firebase OAuth ayarlarini kontrol et."
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is LoginViewModel.UiEvent.Success -> onLoginSuccess()
                is LoginViewModel.UiEvent.Error -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Login", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Welcome back",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                "Enter your details to access your account",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            AuthTextField(
                value = viewModel.email,
                onValueChange = { viewModel.email = it },
                label = "Email",
                placeholder = "example@email.com",
                leadingIcon = Icons.Default.Mail,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Password",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { /* Handle Forgot Password */ }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                AuthTextField(
                    value = viewModel.password,
                    onValueChange = { viewModel.password = it },
                    label = "", // Already handled above
                    placeholder = "Enter your password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onPasswordToggle = { passwordVisible = !passwordVisible }
                )
            }

            Button(
                onClick = { viewModel.onLoginClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 32.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !viewModel.isLoading,
                contentPadding = PaddingValues(0.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Login", fontWeight = FontWeight.Bold)
                }
            }

            SocialAuthButtons(
                onGoogleClick = {
                    scope.launch {
                        val signInWithGoogleOption =
                            GetSignInWithGoogleOption.Builder(
                                context.getString(R.string.default_web_client_id)
                            ).build()

                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(signInWithGoogleOption)
                            .setPreferImmediatelyAvailableCredentials(false)
                            .build()

                        try {
                            val result = credentialManager.getCredential(
                                request = request,
                                context = context
                            )
                            val credential = result.credential
                            if (
                                credential is CustomCredential &&
                                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                            ) {
                                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                viewModel.onGoogleSignIn(googleCredential.idToken)
                            } else {
                                snackbarHostState.showSnackbar("Google kimlik dogrulama yaniti alinamadi.")
                            }
                        } catch (e: NoCredentialException) {
                            Log.e(LOGIN_SCREEN_TAG, "Google credential bulunamadi. package=${context.packageName}", e)
                            snackbarHostState.showSnackbar(googleSignInErrorMessage(e))
                        } catch (e: GetCredentialException) {
                            Log.e(LOGIN_SCREEN_TAG, "CredentialManager Google girisi basarisiz", e)
                            snackbarHostState.showSnackbar(googleSignInErrorMessage(e))
                        } catch (e: GoogleIdTokenParsingException) {
                            Log.e(LOGIN_SCREEN_TAG, "Google ID token parse edilemedi", e)
                            snackbarHostState.showSnackbar("Google kimlik verisi okunamadi.")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Don't have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Sign Up",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRegisterClick() }
                )
            }
        }
    }
}

@Composable
fun SocialAuthButtons(onGoogleClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 16.dp)) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text("Or continue with", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 16.dp), color = Color.Gray)
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        SocialButton(
            text = "Google",
            iconUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuClDAwuR7HlQzBQyZu7XWDh-7KoOGVz0l0IkKdcPEVhx4HxSNP2fLGks8nRtirvQ8717wbpaqeeCFhAU1EHD5SrDhIAf_Psf3RLfG3cqU8QBhoFGcc4zFzGugiHc8tucfUXZXY07auBJC-UHhouYUmQJLu0Qqt6W4rBMxxW69siSjEpVaQxov9V5CIFIEtltTH0UMUDDXr7c0LCzGFKF2FN5ElNVyHEo80KUn5L0VoPIcy6XWIqD2GftSAW1xTmeA01vgtXOvDJe-z2",
            onClick = onGoogleClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
