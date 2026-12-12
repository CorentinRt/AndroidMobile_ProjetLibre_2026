package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareMusicPlayerViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.SeeMoodVm
import coil.compose.AsyncImage

@Composable
fun SeeMoodScreen(
    modifier: Modifier = Modifier,
    artistName: String = "None Name",
    title: String = "None Track",
    previewUrl: String? = null,
    track_id: Long? = null,
    albumCover: String = "",
    photoString: String? = null,
    userPhotoString: String? = null,
    newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel,
    userid : String = "",
    vm : SeeMoodVm
) {
    LaunchedEffect(track_id) {
        newShareMusicPlayerViewModel.fetchUrlAndLoadAndPlay(track_id)
    }
    LaunchedEffect(Unit) {
        vm.userId = userid
        vm.getUser()
    }


    SeeMoodContent(
        modifier = modifier,
        isPlaying = newShareMusicPlayerViewModel.isPlaying,
        artistName = artistName,
        title = title,
        albumCover = albumCover,
        photoString = photoString,
        userPhotoString = userPhotoString,
        onTogglePlayTrack = {
            if (!previewUrl.isNullOrBlank()) {
                if (newShareMusicPlayerViewModel.isPlaying) {
                    newShareMusicPlayerViewModel.pause()
                } else {
                    newShareMusicPlayerViewModel.play()
                }
            }
        },
        isFetchingTrack = newShareMusicPlayerViewModel.isFetchingTrack,
        vm = vm
    )
}

@Preview(showBackground = true)
@Composable
fun SeeMoodScreenPreview() {
    ScaffoldApp() { innerPadding ->
        SeeMoodContent(
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SeeMoodContent(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    onTogglePlayTrack: () -> Unit = {},
    artistName: String = "None Name",
    title: String = "None Track",
    albumCover: String = "",
    photoString: String? = null,
    userPhotoString: String? = null,
    isFetchingTrack: Boolean = false,
    vm : SeeMoodVm = SeeMoodVm()
){
    if (isFetchingTrack){
        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
    else {

        Column(
            modifier = modifier
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                UserBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    userPhotoUri = if (userPhotoString != null) userPhotoString.toUri() else null,
                    userName = vm.user?.pseudo ?: "unknown"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PhotoTakenPrevisualisation(
                        modifier = Modifier
                            .fillMaxHeight(),
                        photoUri = if (photoString != null) photoString.toUri() else null
                    )
                }

                SimpleTrackPrevisualisation(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(top = 8.dp),
                    isPlaying = isPlaying,
                    onTogglePlayTrack = onTogglePlayTrack,
                    title = title,
                    artistName = artistName,
                    albumCover = albumCover
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 60)
@Composable
fun UserBanner(
    modifier: Modifier = Modifier,
    userPhotoUri: Uri? = null,
    userName: String = "Name"
){
    Row(
        modifier = modifier.padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ){
        AsyncImage(
            model = userPhotoUri,
            contentDescription = "User Photo",
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = userName,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}