package com.example.photos.ui.photos

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.photos.R
import com.example.photos.network.model.Photo
import com.example.photos.ui.photos.PhotosViewModel.State
import com.example.photos.ui.theme.Dimensions
import com.example.photos.ui.theme.PhotosTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen(
    state: State,
    onCardClick: (Photo) -> Unit = {},
    onLikeClick: (Int) -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.photos_title)) },
            )
        },
    ) { padding ->
        when (val content = state.content) {
             ContentState.Loading ->{
                 Box(
                     modifier = Modifier
                         .fillMaxSize()
                         .padding(padding),
                     contentAlignment = Alignment.Center,
                 ) {
                     Column(
                         horizontalAlignment = Alignment.CenterHorizontally,
                         verticalArrangement = Arrangement.spacedBy(Dimensions.small),
                     ) {
                         CircularProgressIndicator()
                         Text(text = stringResource(R.string.network_loading))
                     }
                 }
             }

            is ContentState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Dimensions.small),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cloud_off),
                            contentDescription = stringResource(R.string.network_cloud_off_description),
                        )
                        Text(text = stringResource(R.string.photos_unable_to_load))
                        Button(onClick = onRetryClick) {
                            Text(text = stringResource(R.string.network_retry))
                        }
                    }
                }
            }
              is       ContentState . Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = Dimensions.small,
                        end = Dimensions.small,
                        top = padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.small),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(content.photos, key = { it.id }) {
                        PhotoCard(
                            photo = it,
                            likes = if (it.id in state.likes) 1 else 0,
                            onClick = { onCardClick(it) },
                            onLikeClick = onLikeClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(
    photo: Photo,
    likes: Int,
    onClick: () -> Unit,
    onLikeClick: (Int) -> Unit,
    ) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                modifier = Modifier.size(100.dp),
                model = ImageRequest.Builder(LocalContext.current)
                    .data(photo.photoThumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = photo.title,
            )
            Column(
                modifier = Modifier.padding(Dimensions.small)
            ) {
                Description(R.drawable.ic_image, photo.title)
                Description(R.drawable.ic_album, photo.albumId.toString())
                Row(
                    modifier = Modifier.padding(top = Dimensions.small),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Likes $likes",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            onLikeClick(photo.id)
                        }
                    ) {
                        Text(
                            text = "Like",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Description(@DrawableRes icon: Int, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimensions.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.surfaceTint
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PhotosScreenPreview() {
    PhotosTheme {
        PhotosScreen(
            state = State(
                content = ContentState.Success(
                    photos = listOf(
                        Photo(1, id = 1, title = "Photo 1", thumbnailUrl = "url"),
                        Photo(2, id = 2, title = "Photo 2", thumbnailUrl = "url1"),
                        Photo(3, id = 3, title = "Photo 3", thumbnailUrl = "url2"),
                    )
                )
            ),
        )
    }
}