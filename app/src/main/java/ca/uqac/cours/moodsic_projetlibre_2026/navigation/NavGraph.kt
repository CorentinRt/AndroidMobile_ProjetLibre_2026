package ca.uqac.cours.moodsic_projetlibre_2026.navigation

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import ca.uqac.cours.moodsic_projetlibre_2026.data.SupabaseClientProvider
import ca.uqac.cours.moodsic_projetlibre_2026.components.ScaffoldApp
import ca.uqac.cours.moodsic_projetlibre_2026.screens.HomeScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.NewShareChooseMusicScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.NewShareConfirmScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.NewShareScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.RegisterScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.SeeMoodScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.SettingsScreen
import ca.uqac.cours.moodsic_projetlibre_2026.screens.UserInfosScreen
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.HomeScreenViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareGlobalViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.NewShareMusicPlayerViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.RegisterViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.SeeMoodVm
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.UploadMoodViewModel
import ca.uqac.cours.moodsic_projetlibre_2026.viewmodels.UserInfoViewModel
import io.github.jan.supabase.storage.storage

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun MoodSicApp(
    modifier: Modifier = Modifier,
    startingPage: String = "register"
){
    val context: Context = LocalContext.current

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route

    val homeAndSeeMoodRouteSubGraph = "home_and_see_mood_route_subgraph"
    val homeRoute = "home"
    val registerRoute = "register"
    val newShareRouteSubGraph = "new_share_sub_graph"
    val newShareRoute = "new_share"
    val newShareChooseMusicRoute = "new_share_choose_music"
    val newShareConfirmRoute = "new_share_confirm"
    val userInfosRoute = "user_infos"
    val settingsRoute = "settings"
    val seeMoodRoute = "seeMood"

    val newShareGlobalViewModel: NewShareGlobalViewModel = viewModel()

    val homeScreenViewModel: HomeScreenViewModel = viewModel()

    ScaffoldApp(
        modifier = modifier,
        currentDestination =
            if (currentRoute != null) currentRoute else homeRoute,
        onGoToHomeClicked = {
            navController.navigate(homeAndSeeMoodRouteSubGraph){
                popUpTo(newShareRouteSubGraph){
                    inclusive = true
                }
                popUpTo(seeMoodRoute){
                    inclusive = true
                }
            }
        },
        onGoToNewShareClicked = {
            navController.navigate(newShareRouteSubGraph){
                popUpTo(newShareRouteSubGraph){
                    inclusive = true
                }
                popUpTo(seeMoodRoute){
                    inclusive = true
                }
            }
        },
        onGoToUserInfosClicked = {
            navController.navigate(userInfosRoute){
                popUpTo(newShareRouteSubGraph){
                    inclusive = true
                }
                popUpTo(seeMoodRoute){
                    inclusive = true
                }
            }
        },
        onGoToSettingsClicked = {
            navController.navigate(settingsRoute){
                popUpTo(newShareRouteSubGraph){
                    inclusive = true
                }
                popUpTo(seeMoodRoute){
                    inclusive = true
                }
            }
        },
        onGoBackClicked = {
            navController.popBackStack()
        }
    ){
        innerPadding ->

        NavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = startingPage,
            enterTransition = {
                fadeIn(
                    animationSpec = tween(300)
                ) + slideInHorizontally(
                    initialOffsetX = { it / 4 },
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                fadeOut(
                    animationSpec = tween(300)
                ) + slideOutHorizontally(
                    targetOffsetX = { -it / 4 },
                    animationSpec = tween(300)
                )
            },
            popEnterTransition = {
                fadeIn(
                    animationSpec = tween(300)
                ) + slideInHorizontally(
                    initialOffsetX = { -it / 4 },
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                fadeOut(
                    animationSpec = tween(300)
                ) + slideOutHorizontally(
                    targetOffsetX = { it / 4 },
                    animationSpec = tween(300)
                )
            }
        ){
            navigation(
                route = homeAndSeeMoodRouteSubGraph,
                startDestination = homeRoute
            ){
                composable(homeRoute){
                    HomeScreen(
                        modifier,
                        homeScreenViewModel,
                        onGoToSeeMoodClicked = {
                            navController.navigate(seeMoodRoute)
                        }
                    )
                }

                var seeMood : SeeMoodVm = SeeMoodVm()

                composable(seeMoodRoute){ backStackEntry ->

                    val seeMoodEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(seeMoodRoute)
                    }

                    val musicPlayerViewModel: NewShareMusicPlayerViewModel = viewModel(
                        viewModelStoreOwner = seeMoodEntry,
                        factory = viewModelFactory {
                            initializer {
                                NewShareMusicPlayerViewModel(
                                    context = context.applicationContext
                                )
                            }
                        }
                    )

                    var url = ""

                    if (homeScreenViewModel.musicShown?.photo_url != null) {
                        url = SupabaseClientProvider.client.storage.from("mood-photos").publicUrl(
                            homeScreenViewModel.musicShown!!.photo_url
                        )
                    }

                    var title = "None Title"
                    var artistName = "None Name"
                    var albumCover = ""
                    var userid: String = ""


                    if (homeScreenViewModel.musicShown != null){
                        title = homeScreenViewModel.musicShown!!.track_title
                        artistName = homeScreenViewModel.musicShown!!.artist_name
                        userid = homeScreenViewModel.musicShown?.user_id ?: ""

                        if (homeScreenViewModel.musicShown!!.album_cover_url != null){
                            albumCover = homeScreenViewModel.musicShown!!.album_cover_url.toString()
                        }
                    }

                    SeeMoodScreen(
                        photoString = url,
                        title = title,
                        artistName = artistName,
                        albumCover = albumCover,
                        previewUrl = homeScreenViewModel.musicShown?.preview_url,
                        track_id = homeScreenViewModel.musicShown?.track_id,
                        newShareMusicPlayerViewModel = musicPlayerViewModel,
                        userid = userid,
                        vm = seeMood
                    )
                }
            }

            navigation(
                route = newShareRouteSubGraph,
                startDestination = newShareRoute
            ){
                composable(newShareRoute){ backStackEntry ->

                    val shareGraphEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(newShareRouteSubGraph)
                    }

                    val newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel = viewModel(
                        viewModelStoreOwner = shareGraphEntry,
                        factory = viewModelFactory {
                            initializer {
                                NewShareMusicPlayerViewModel(
                                    context = context.applicationContext
                                )
                            }
                        }
                    )

                    newShareMusicPlayerViewModel.pause()

                    NewShareScreen(
                        onNewShareTakePhotoConfirmed = { uri, location ->
                            newShareGlobalViewModel.defineCurrentPhotoTakenUri(uri)
                            newShareGlobalViewModel.defineCurrentPhotoLocation(location)
                            navController.navigate(newShareChooseMusicRoute)
                        }
                    )
                }

                composable(newShareChooseMusicRoute){ backStackEntry ->

                    val shareGraphEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(newShareRouteSubGraph)
                    }

                    val newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel = viewModel(
                        viewModelStoreOwner = shareGraphEntry,
                        factory = viewModelFactory {
                            initializer {
                                NewShareMusicPlayerViewModel(
                                    context = context.applicationContext
                                )
                            }
                        }
                    )

                    NewShareChooseMusicScreen(
                        photoUri = newShareGlobalViewModel.currentPhotoTakenUri,
                        onConfirmChooseMusicClicked = {
                            newShareGlobalViewModel.defineCurrentSelectedTrack(it)
                            navController.navigate(newShareConfirmRoute)
                        },
                        newShareMusicPlayerViewModel = newShareMusicPlayerViewModel,
                        newShareGlobalViewModel = newShareGlobalViewModel
                    )
                }

                composable(newShareConfirmRoute){ backStackEntry ->

                    val uploadMoodViewModel: UploadMoodViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                UploadMoodViewModel(
                                    context = context.applicationContext
                                )
                            }
                        }
                    )

                    val isUploaded = uploadMoodViewModel.isUploaded.value
                    val isLoading = uploadMoodViewModel.isLoading.value
                    val errorMessage = uploadMoodViewModel.errorMessage.value

                    LaunchedEffect(
                        isUploaded
                    ) {
                        if (isUploaded) {
                            navController.navigate(homeRoute) {
                                popUpTo(newShareRouteSubGraph) {
                                    inclusive = true
                                }
                            }
                        }
                    }

                    val shareGraphEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(newShareRouteSubGraph)
                    }

                    val newShareMusicPlayerViewModel: NewShareMusicPlayerViewModel = viewModel(
                        viewModelStoreOwner = shareGraphEntry,
                        factory = viewModelFactory {
                            initializer {
                                NewShareMusicPlayerViewModel(
                                    context = context.applicationContext
                                )
                            }
                        }
                    )

                    NewShareConfirmScreen(
                        photoUri = newShareGlobalViewModel.currentPhotoTakenUri,
                        selectedTrack = newShareGlobalViewModel.currentSelectedTrack,
                        onConfirmShare = { photoUri, selectedTrack ->

                            val location = newShareGlobalViewModel.currentPhotoLocation

                            if (location != null) {
                                uploadMoodViewModel.uploadMood(
                                    photoUri = photoUri,
                                    track = selectedTrack,
                                    location = location
                                )
                            }
                        },
                        newShareMusicPlayerViewModel = newShareMusicPlayerViewModel,
                        isUploading = isLoading,
                        errorMessage = errorMessage
                    )
                }
            }

            composable(userInfosRoute){
                val userInfoViewModel: UserInfoViewModel = viewModel()

                UserInfosScreen(vm = userInfoViewModel)
            }

            composable(settingsRoute){
                SettingsScreen()
            }

            composable(registerRoute){
                val registerViewModel: RegisterViewModel = viewModel()

                RegisterScreen(registerViewModel = registerViewModel,
                    onGoToHome = {
                        navController.navigate(homeRoute){
                            popUpTo(homeRoute){
                                inclusive = true
                            }
                        }
                    })
            }
        }
    }
}