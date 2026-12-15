package com.barabara.core.model

@JvmInline
value class SignId(val value: String) {
    init {
        require(value.isNotBlank()) { "SignId must not be blank." }
    }
}

@JvmInline
value class SessionId(val value: String) {
    init {
        require(value.isNotBlank()) { "SessionId must not be blank." }
    }
}

@JvmInline
value class EventId(val value: String) {
    init {
        require(value.isNotBlank()) { "EventId must not be blank." }
    }
}

@JvmInline
value class ExposureId(val value: String) {
    init {
        require(value.isNotBlank()) { "ExposureId must not be blank." }
    }
}
