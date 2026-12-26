package com.example.pokeverse

import com.example.pokeverse.data.remote.PokeApi
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PokemonRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var api: PokeApi

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        api = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApi::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getPokemonListParsesResponseCorrectly() = runBlocking {
        val mockJson = """
            {
              "results": [
                {"name": "pikachu", "url": "https://pokeapi.co/api/v2/pokemon/25/"},
                {"name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/"}
              ]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(mockJson).setResponseCode(200))

        val response = api.getPokemonList(limit = 2, offset = 0)

        assertEquals(2, response.results.size)
        assertEquals("pikachu", response.results[0].name)
    }
}
