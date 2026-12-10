package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.HomeScreenViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.UserInfoViewModel
import coil.compose.AsyncImage

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UserInfosScreen(
    modifier: Modifier = Modifier,
    vm : UserInfoViewModel ,
    userPhotoUri: Uri? = null
){
    Box{
        UserInfosContent(
            modifier = modifier,
            vm = vm
        )
        if (vm.isModifyingPseudo){
            EditPseudoDialog(vm = vm,
                onDismiss = {vm.isModifyingPseudo = false} ,
                onConfirm = {typed -> vm.OnConfirm(typed)})
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun UserInfosScreenPreview(){
    ScaffoldApp(){
            innerPadding ->
        UserInfosContent(modifier = Modifier.padding(innerPadding))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun UserInfosContent(
    modifier: Modifier = Modifier,
    vm : UserInfoViewModel = UserInfoViewModel()
){

    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxSize()
    ) {
        UserMainBanner(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.5f),
            userName = vm.user?.pseudo ?: "pseudo",
            userPhotoUri = vm.userPhotoUri,
            vm = vm

        )

        UserStats(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            moodCreatedCount = vm.user?.nb_created_mood,
            accountCreatedDate = vm.formatDate(vm.user?.created_at)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UserMainBanner(
    modifier: Modifier = Modifier,
    userName: String = "UserName",
    userPhotoUri: Uri? = null,
    vm : UserInfoViewModel = UserInfoViewModel()
){
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                vm.selectedImageUri = uri
                vm.ModifyPdp(context)
            }
        }    )

    Card(
        modifier = modifier
            .padding(horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ){
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.9f)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                val modifierImage: Modifier = Modifier
                    .weight(4f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                Box(
                    modifier = Modifier
                        .weight(4f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val modifierImage = Modifier
                        .fillMaxHeight()                                   // hauteur = celle de la Box (donc du weight)
                        .aspectRatio(1f, matchHeightConstraintsFirst = true) // largeur = hauteur
                        .clip(CircleShape)

                    if (userPhotoUri != null) {
                        AsyncImage(
                            model = userPhotoUri,
                            contentDescription = "User Photo Profile",
                            modifier = modifierImage,
                            contentScale = ContentScale.Crop,
                            onError = { Log.e("Coil", "Erreur chargement image", it.result.throwable) }
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_background),
                            contentDescription = "User Photo Profile",
                            modifier = modifierImage,
                            contentScale = ContentScale.Crop
                        )
                    }

                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-30).dp, y = (-6).dp)
                            .size(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier image", modifier = Modifier.size(24.dp))
                    }
                }


                Spacer(Modifier.weight(0.1f))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ){
                    Row(){
                        Text(
                            text = userName,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(10f.dp))
                        Button(
                            onClick = {vm.isModifyingPseudo = true }
                        ){
                            Icon(imageVector = Icons.Default.Edit,
                                contentDescription = "Modifier le pseudo"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserStats(
    modifier: Modifier = Modifier,
    moodCreatedCount: Long? = 0,
    accountCreatedDate: String? = "28/11/2038"
){
    LazyColumn(
        modifier = modifier.padding(top = 8.dp)
    ) {
        item {
            UserStatSingle(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(
                        start = 8.dp, end = 8.dp, bottom = 4.dp
                    ),
                stat = accountCreatedDate,
                statName = stringResource(
                    R.string.user_infos_screen_stats_account_creation
                )
            )

            UserStatSingle(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                stat = "" + moodCreatedCount,
                statName = stringResource(
                    R.string.user_infos_screen_stats_mood_count
                )
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 80)
@Composable
fun UserStatSingle(
    modifier: Modifier = Modifier,
    stat: String? = "0",
    statName: String = "Placeholder"
){
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text(
                text = statName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stat ?: "0",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}



@Composable
fun EditPseudoDialog(
    vm : UserInfoViewModel,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {

    AlertDialog(onDismissRequest = onDismiss, title = { Text("Modifier le pseudo") },
        text = {
            OutlinedTextField(
                value = vm.pseudoTyped,
                onValueChange = { vm.pseudoTyped = it },
                label = { Text("Pseudo") },
                singleLine = true
            ) },
        confirmButton = { TextButton(onClick = { onConfirm(vm.pseudoTyped.trim()) }, enabled = vm.pseudoTyped.isNotBlank()) { Text(stringResource(R.string.validate)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}