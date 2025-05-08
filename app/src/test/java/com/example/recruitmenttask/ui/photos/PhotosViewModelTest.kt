package com.example.recruitmenttask.ui.photos

import com.example.recruitmenttask.network.PlaceholderApiClient
import com.example.recruitmenttask.network.model.Photo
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
import org.junit.Before
import org.junit.Test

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
        val expected = PhotosViewModel.State(photos = photos)
        assertEquals(expected, actual)
    }
}
