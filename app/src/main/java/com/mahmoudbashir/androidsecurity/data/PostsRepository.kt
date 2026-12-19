package com.mahmoudbashir.androidsecurity.data

import com.mahmoudbashir.androidsecurity.network.PostsApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.SSLPeerUnverifiedException

sealed interface PostsResult {
    data class Success(val posts: List<Post>) : PostsResult
    data class Error(val message: String) : PostsResult
}

@Singleton
class PostsRepository @Inject constructor(private val api: PostsApi) {
    suspend fun getPosts(): PostsResult = try {
        PostsResult.Success(api.getPosts().posts)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: HttpException) {
        PostsResult.Error("Could not load posts. Please try again.")
    } catch (exception: IOException) {
        PostsResult.Error("Connection failed. Please check your network and try again.")
    } catch (exception: Exception) {
        PostsResult.Error("Something went wrong while loading posts.")
    } catch (e: SSLPeerUnverifiedException) {
        // Never retry without pinning.
        //TODO securityReporter.report("pin_failure", host = "api.yourapp.com")
        PostsResult.Error("We couldn't establish a secure connection. Please try another network.")
    }
}
