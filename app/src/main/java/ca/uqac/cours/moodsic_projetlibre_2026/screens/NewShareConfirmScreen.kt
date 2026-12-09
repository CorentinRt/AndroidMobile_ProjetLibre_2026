package ca.uqac.cours.moodsic_projetlibre_2026.screens

import android.net.Uri
import android.util.Log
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.uqac.cours.moodsic_projetlibre_2026.R
import ca.uqac.cours.moodsic_projetlibre_2026.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.components.SkeletonBox
import ca.uqac.cours.moodsic_projetlibre_2026.deezer.DeezerTrack
import ca.uqac.cours.moodsic_projetlibre_2026.utilities.CustomAppButton
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareMusicPlayerViewModel
import coil.compose.AsyncImage

@Composable
fun NewShareConfirmScreen(
    modifier: Modifier = Modifier,
    photoUri: Uri? = null,
    selectedTrack: DeezerTrack? = null,
    onConfirmShare: (Uri, DeezerTrack) -> Unit = { _, _ -> },
    newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel,
    isUploading: Boolean = false,
    errorMessage: String? = null
) {
    NewShareConfirmContent(
        modifier = modifier,
        photoUri = photoUri,
        selectedTrack = selectedTrack,
        onConfirmShare = onConfirmShare,
        isPlaying = newShareMusicPlayerViewModel.isPlaying,
        onTogglePlayTrack = {
            if (newShareMusicPlayerViewModel.isPlaying){
                newShareMusicPlayerViewModel.pause()
            }
            else{
                newShareMusicPlayerViewModel.play()
            }
        },
        isUploading = isUploading,
        errorMessage = errorMessage
    )
}

@Preview(showBackground = true)
@Composable
fun NewShareConfirmScreenPreview() {
    ScaffoldApp() { innerPadding ->
        NewShareConfirmContent(
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewShareConfirmScreenLoadingPreview() {
    ScaffoldApp() { innerPadding ->
        NewShareConfirmContent(
            modifier = Modifier.padding(innerPadding),
            isUploading = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewShareConfirmContent(
    modifier: Modifier = Modifier,
    photoUri: Uri? = null,
    selectedTrack: DeezerTrack? = null,
    isPlaying: Boolean = true,
    onTogglePlayTrack: () -> Unit = {},
    onConfirmShare: (Uri, DeezerTrack) -> Unit = { _, _ -> },
    isUploading: Boolean = false,
    errorMessage: String? = null
){
    if (isUploading){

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
    else
    {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal  = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ){
                PhotoTakenPrevisualisation(
                    modifier = Modifier
                        .fillMaxHeight(),
                    photoUri = photoUri
                )
            }

            TrackPrevisualisation(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                track = selectedTrack,
                isPlaying = isPlaying,
                onTogglePlayTrack = onTogglePlayTrack
            )

            if (errorMessage != null){
                Log.e("MUSIC", errorMessage);
                Text(
                    modifier = Modifier
                        .padding(vertical = 4.dp),
                    text = stringResource(R.string.error_prefix) + errorMessage,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            CustomAppButton(
                onClick = {
                    if (photoUri != null && selectedTrack != null){
                        onConfirmShare(
                            photoUri,
                            selectedTrack
                        )
                    }
                },
                modifier = Modifier
                    .height(60.dp).fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Confirm Share Button"
                )
            }
        }
    }

}

@Preview(showBackground = true, widthDp = 400, heightDp = 100)
@Composable
fun SimpleTrackPrevisualisation(
    modifier: Modifier = Modifier,
    title: String = "None Title",
    artistName: String = "None Name",
    albumCover: String = "",
    isPlaying: Boolean = true,
    isSelected: Boolean = false,
    onTogglePlayTrack: () -> Unit = {},
    onClickTrackPrevisualisation: () -> Unit = {}
){
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        onClick = {
            onClickTrackPrevisualisation()
        },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ){
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ){
            AsyncImage(
                model = albumCover,
                contentDescription = "Album Cover",
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(3f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ){
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.5f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ){
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.5f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ){
                    Text(
                        text = artistName,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isPlaying){
                LinearProgressIndicator(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            else{
                Spacer(Modifier.weight(1f))
            }

            Spacer(Modifier.weight(0.3f))

            Box(
                modifier = Modifier
                    .size(60.dp)
            ){
                CustomAppButton(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    onClick = onTogglePlayTrack,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ){
                    Icon(
                        painter =
                            if (isPlaying)
                                painterResource(R.drawable.pause)
                            else
                                painterResource(R.drawable.play),
                        contentDescription = "Play Track",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(Modifier.weight(0.5f))
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 100)
@Composable
fun TrackPrevisualisation(
    modifier: Modifier = Modifier,
    track: DeezerTrack? = null,
    isPlaying: Boolean = true,
    isSelected: Boolean = false,
    onTogglePlayTrack: () -> Unit = {},
    onClickTrackPrevisualisation: (DeezerTrack) -> Unit = {}
){
    var title = "None Title"
    var artistName = "None Name"
    var albumCover = ""

    if (track != null){
        title = track.title
        artistName = track.artist.name
        albumCover = track.album.cover
    }

    SimpleTrackPrevisualisation(
        modifier = modifier,
        isPlaying = isPlaying,
        isSelected = isSelected,
        onTogglePlayTrack = onTogglePlayTrack,
        onClickTrackPrevisualisation = {
            if (track != null){
                onClickTrackPrevisualisation(track)
            }
        },
        title = title,
        artistName = artistName,
        albumCover = albumCover
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 100)
@Composable
fun GhostTrackPrevisualisation(
    modifier: Modifier = Modifier
){
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ){

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ){
            SkeletonBox(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f),
                shape = RoundedCornerShape(8.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(3f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ){
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.5f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ){
                    SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.5f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ){
                    SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(14.dp)
                    )
                }
            }

            SkeletonBox(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp),
                shape = RoundedCornerShape(50)
            )

            Spacer(Modifier.weight(0.3f))

            SkeletonBox(
                modifier = Modifier
                    .size(40.dp),
                shape = CircleShape
            )

            Spacer(Modifier.weight(0.5f))
        }
    }
}