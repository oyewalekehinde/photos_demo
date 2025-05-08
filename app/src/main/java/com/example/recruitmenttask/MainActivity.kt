package com.example.recruitmenttask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.recruitmenttask.ui.photodetail.PhotoDetailScreen
import com.example.recruitmenttask.ui.photos.PhotosScreen
import com.example.recruitmenttask.ui.photos.PhotosViewModel
import com.example.recruitmenttask.ui.theme.RecruitmentTaskTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecruitmentTaskTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Photos) {
                    composable<Photos> {
                        val viewModel: PhotosViewModel by viewModels()
                        val state by viewModel.state.collectAsStateWithLifecycle()
                        PhotosScreen(
                            state = state,
                            onCardClick = { navController.navigate(PhotoDetails(it)) },
                            onLikeClick = viewModel::onLike
                        )
                    }
                    composable<PhotoDetails> {
                        val photoDetails: PhotoDetails = it.toRoute()
                        PhotoDetailScreen(url = photoDetails.url)
                    }
                }
            }
        }
    }
}

@Serializable
object Photos

@Serializable
data class PhotoDetails(val url: String)
