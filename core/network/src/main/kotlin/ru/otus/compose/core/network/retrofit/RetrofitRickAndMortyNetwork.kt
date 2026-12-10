package ru.otus.compose.core.network.retrofit

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.model.CharacterDto
import ru.otus.compose.core.network.model.CharactersPageDto
import ru.otus.compose.core.network.model.EpisodeDto

private const val BASE_URL = "https://rickandmortyapi.com/api/"

private interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharactersPage(@Query("page") page: Int): CharactersPageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto

    @GET("character/{ids}")
    suspend fun getCharacters(@Path("ids") ids: String): List<CharacterDto>

    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): EpisodeDto

    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") ids: String): List<EpisodeDto>
}

@Singleton
internal class RetrofitRickAndMortyNetwork @Inject constructor(
    networkJson: Json,
    okHttpCallFactory: dagger.Lazy<Call.Factory>,
) : RickAndMortyNetworkDataSource {

    private val api = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .callFactory { request -> okHttpCallFactory.get().newCall(request) }
        .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RickAndMortyApi::class.java)

    override suspend fun getCharactersPage(page: Int): CharactersPageDto = api.getCharactersPage(page)

    override suspend fun getCharacter(id: Int): CharacterDto = api.getCharacter(id)

    override suspend fun getCharacters(ids: List<Int>): List<CharacterDto> {
        val distinctIds = ids.distinct()
        // The API returns an object, not an array, for a single id; no ids means no request.
        return when (distinctIds.size) {
            0 -> emptyList()
            1 -> listOf(api.getCharacter(distinctIds.single()))
            else -> api.getCharacters(distinctIds.joinToString(separator = ","))
        }
    }

    override suspend fun getEpisode(id: Int): EpisodeDto = api.getEpisode(id)

    override suspend fun getEpisodes(ids: List<Int>): List<EpisodeDto> {
        val distinctIds = ids.distinct()
        return when (distinctIds.size) {
            0 -> emptyList()
            1 -> listOf(api.getEpisode(distinctIds.single()))
            else -> api.getEpisodes(distinctIds.joinToString(separator = ","))
        }
    }
}
