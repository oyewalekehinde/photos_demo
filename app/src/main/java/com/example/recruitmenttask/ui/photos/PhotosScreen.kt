package com.example.recruitmenttask.ui.photos

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.recruitmenttask.R
import com.example.recruitmenttask.network.model.Photo
import com.example.recruitmenttask.ui.photos.PhotosViewModel.State
import com.example.recruitmenttask.ui.theme.Dimensions
import com.example.recruitmenttask.ui.theme.RecruitmentTaskTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen(
    state: State,
    onCardClick: (String) -> Unit = {},
    onLikeClick: (Int) -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scrollState = rememberLazyListState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.photos_title)) },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = { ScrollToTopButton(scrollState) },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { padding ->
        LazyColumn(
            state = scrollState,
            contentPadding = PaddingValues(
                start = Dimensions.small,
                end = Dimensions.small,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(Dimensions.small),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.photos) {
                PhotoCard(it, onClick = { onCardClick(it.photoThumbnailUrl) }, onLikeClick = onLikeClick)
            }
        }
    }
}

@Composable
private fun ScrollToTopButton(scrollState: LazyListState) {
    val scope = rememberCoroutineScope()
    val isAtTopOfList by remember { derivedStateOf { scrollState.firstVisibleItemIndex == 0 } }
    AnimatedVisibility(
        visible = !isAtTopOfList,
        enter = scaleIn(),
        exit = scaleOut()
    ) {
        FloatingActionButton(
            onClick = {
                scope.launch {
                    scrollState.animateScrollToItem(0)
                }
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_upward),
                contentDescription = stringResource(R.string.photos_scroll_up)
            )
        }
    }
}

@Composable
private fun PhotoCard(
    photo: Photo,
    onClick: () -> Unit,
    onLikeClick: (Int) -> Unit,

) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(photo.photoThumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = photo.title,
                modifier = Modifier.size(100.dp)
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
                        text = "Likes 0",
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
    RecruitmentTaskTheme {
        PhotosScreen(
            state = State(
                photos = listOf(
                    Photo(1, id = 1, title = "Photo 1", thumbnailUrl = "url"),
                    Photo(2, id = 2, title = "Photo 2", thumbnailUrl = "url1"),
                    Photo(3, id = 3, title = "Photo 3", thumbnailUrl = "url2"),
                )
            ),
        )
    }
}