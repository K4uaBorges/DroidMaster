package model.user

import errors.EmailException


data class Email(val value: String) {
    init {
        require(value.length in 3..254) {
            "Email must be between 3 and 254 characters"
        }

        require(
            Regex("^[\\p{L}0-9._%+-]+@[\\p{L}0-9.-]+\\.[\\p{L}]{2,}$")
                .matches(value)
        ) {
            "Invalid email format"
        }
    }
}

