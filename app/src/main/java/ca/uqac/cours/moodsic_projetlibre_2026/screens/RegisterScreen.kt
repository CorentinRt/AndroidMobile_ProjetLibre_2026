package ca.uqac.cours.moodsic_projetlibre_2026.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.utilities.CustomAppButton
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.RegisterViewModel

@Composable
fun RegisterScreen(registerViewModel : RegisterViewModel , onGoToHome: () -> Unit){
    val context = LocalContext.current

    RegisterScreenContent(
        modifier = Modifier,
        email = registerViewModel.email,
        mdp = registerViewModel.mdp,
        isLoading = registerViewModel.isLoading,
        onTextFieldEmailChange = {
            registerViewModel.email = it
        },
        onTextFieldMdpChange = {
            registerViewModel.mdp = it
        },
        onClickSignUp = {
            registerViewModel.signUp(
                registerViewModel.email ,
                registerViewModel.mdp ,
                onGoToHome
            )
        },
        onClickSignIn = {
            registerViewModel.signIn(
                registerViewModel.email ,
                registerViewModel.mdp ,
                onGoToHome)
        },
        onClickSignWithGoogle = {
            registerViewModel.signInWithGoogle(context, onGoToHome)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenLoadingPreview(){
    RegisterScreenContent(
        isLoading = true
    )
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenContent(
    modifier: Modifier = Modifier,
    email: String = "email",
    mdp: String = "mdp",
    isLoading: Boolean = false,
    onTextFieldEmailChange: (String) -> Unit = {},
    onTextFieldMdpChange: (String) -> Unit = {},
    onClickSignUp: () -> Unit = {},
    onClickSignIn: () -> Unit = {},
    onClickSignWithGoogle: () -> Unit = {}
){
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(250.dp),
                strokeWidth = 4.dp
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxSize() , horizontalAlignment = Alignment.CenterHorizontally){
        Spacer(modifier = Modifier.height(50.dp))

        Icon(
            painter = painterResource(R.drawable.moodsic_logo),
            contentDescription = "Logo MoodSic",
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text("email")
        OutlinedTextField(
            value = email,
            onValueChange = onTextFieldEmailChange,
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(stringResource(R.string.password))
        OutlinedTextField(
            value = mdp,
            onValueChange = onTextFieldMdpChange,
            label = {Text(stringResource(R.string.password)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomAppButton(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                onClick = onClickSignUp
            ) {
                Text(stringResource(R.string.SignUp))

            }

            CustomAppButton(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                onClick = onClickSignIn
            ) {
                Text(stringResource(R.string.SignIn))
            }
        }

        Spacer(Modifier.height(12.dp))
        Image(
            painter = painterResource(R.drawable.google_button),
            contentDescription = "Se connecter avec Google",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 86.dp)
                .clickable { onClickSignWithGoogle() }
        )
        /*
        CustomAppButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 64.dp),
            onClick = onClickSignWithGoogle
        ) {
            }

         */
    }
}