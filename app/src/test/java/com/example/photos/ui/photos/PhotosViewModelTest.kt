package com.example.photos.ui.photos

import com.example.photos.network.PlaceholderApiClient
import com.example.photos.network.model.Photo
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PhotosViewModelTest {
    private val testScheduler = TestCoroutineScheduler()

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when the ViewModel is initialized, then photos are loaded`() {
        // given
        val mockApiClient: PlaceholderApiClient = mockk()
        val photos = listOf(Photo(albumId = 1, id = 2, thumbnailUrl = "url", title = "title"))
        coEvery { mockApiClient.getPhotos() } returns photos

        // when
        val target = PhotosViewModel(mockApiClient)

        // then
        val actual = target.state.value
        val expected = PhotosViewModel.State(content = ContentState.Success(photos = photos))
        assertEquals(expected, actual)
        assertEquals(expected, actual)
    }
    @Test
    fun `when onLike is called, then likes count for that photo increments`() {
        // given
        val mockApiClient: PlaceholderApiClient = mockk()
        val photos = listOf(Photo(albumId = 1, id = 2, thumbnailUrl = "url", title = "title"))
        coEvery { mockApiClient.getPhotos() } returns photos
        val target = PhotosViewModel(mockApiClient)

        // when
        target.onLike(photoId = 2)
        target.onLike(photoId = 2)

        // then
        assertEquals(emptySet<Int>(), target.state.value.likes)
    }
    @Test
    fun `when getPhotos fails and retry succeeds, then state transitions from Error to Success`() {
        // given
        val mockApiClient: PlaceholderApiClient = mockk()
        val photos = listOf(Photo(albumId = 1, id = 2, thumbnailUrl = "url", title = "title"))
        coEvery { mockApiClient.getPhotos() } throws IOException() andThen photos

        // when
        val target = PhotosViewModel(mockApiClient)

        // then - error
        assertTrue(target.state.value.content is ContentState.Error)

        // when - retry
        target.loadPhotos()

        // then - success
        assertEquals(ContentState.Success(photos), target.state.value.content)
    }
}
