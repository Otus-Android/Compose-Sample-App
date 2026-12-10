package ru.otus.compose.core.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreUserPreferencesRepositoryTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun TestScope.createRepository() = DataStoreUserPreferencesRepository(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(tmpFolder.root, "user_preferences.preferences_pb")
        },
    )

    @Test
    fun darkTheme_isFalseByDefault_andToggleFlipsItBothWays() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()

        repository.darkTheme.test {
            assertThat(awaitItem()).isFalse()

            repository.toggleDarkTheme()
            assertThat(awaitItem()).isTrue()

            repository.toggleDarkTheme()
            assertThat(awaitItem()).isFalse()
        }
    }
}
