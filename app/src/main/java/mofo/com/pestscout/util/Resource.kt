package mofo.com.pestscout.util

import kotlinx.serialization.json.Json
import mofo.com.pestscout.data.remote.dto.ErrorResponseDto
import retrofit2.Response

/**
 * Sealed result type for all repository operations.
 * Unifies network and local errors into a single model.
 */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}

/**
 * Safe API call wrapper that converts Retrofit responses into Resource.
 */
suspend fun <T> safeApiCall(
    json: Json? = null,
    call: suspend () -> Response<T>
): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            response.body()?.let { Resource.Success(it) }
                ?: Resource.Error("Empty response body", response.code())
        } else {
            val errorBody = response.errorBody()?.string()
            val message = if (errorBody != null && json != null) {
                try {
                    json.decodeFromString<ErrorResponseDto>(errorBody).message
                        ?: "Request failed"
                } catch (_: Exception) {
                    errorBody
                }
            } else {
                "Request failed with code ${response.code()}"
            }
            Resource.Error(message ?: "Unknown error", response.code())
        }
    } catch (e: java.net.UnknownHostException) {
        Resource.Error("No internet connection. Data saved locally.")
    } catch (e: java.net.SocketTimeoutException) {
        Resource.Error("Connection timed out. Data saved locally.")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
    }
}
