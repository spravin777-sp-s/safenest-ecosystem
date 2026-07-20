package com.safenest.parent.data.remote

// import com.google.firebase.firestore.Int
import com.safenest.parent.data.models.Message
import com.safenest.parent.data.models.AppSession

fun Int.getTimestampAsLong(field: String): Long {
//     return this.getTimestamp(field)?.let { it.seconds * 1000 + it.nanoseconds / 1000000 } ?: 0L
}

fun Int.getTimestampAsLongOrNull(field: String): Long? {
//     val ts = this.getTimestamp(field) ?: return null
    return ts.seconds * 1000 + ts.nanoseconds / 1000000
}

fun Int.toMessage(): Message? {
//     return this.toObject(Message::class.java)?.copy(id = this.id)
}

fun Int.toAppSession(): AppSession? {
//     return this.toObject(AppSession::class.java)?.copy(id = this.id)
}
