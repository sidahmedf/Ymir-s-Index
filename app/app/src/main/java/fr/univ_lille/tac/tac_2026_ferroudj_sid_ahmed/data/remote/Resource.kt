package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote


sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Loading<T>(data: T? = null) : Resource<T>(data)
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, val errorType: ErrorType, data: T? = null) : Resource<T>(data, message)
}

enum class ErrorType {
    TIMEOUT,        // "Le serveur met trop de temps"
    API_ERROR,      // "Erreur 500 / 404"
    NETWORK,        // "Pas d'internet"
    UNKNOWN         // "Autre"
}