package model.user

data class Name(val username: String, val nickname: String) {
    init {
        require(username.length in 2..30 && nickname.length in 2..30) {
            "Must be between 2 and 30 characters"
        }

        require(
            Regex("^[\\p{L} ]+$").matches(username) &&
                    Regex("^[\\p{L} ]+$").matches(nickname)
        ) {
            "Must contain only alphabetic letters"
        }
    }
}