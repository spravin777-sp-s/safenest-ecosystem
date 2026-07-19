package com.safenest.parent.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.safenest.parent.data.models.Message
import com.safenest.parent.data.models.AppSession

fun DocumentSnapshot.getTimestampAsLong(field: String): Long {
    return this.getTimestamp(field)?.let { it.seconds * 1000 + it.nanoseconds / 1000000 } ?: 0L
}

fun DocumentSnapshot.getTimestampAsLongOrNull(field: String): Long? {
    val ts = this.getTimestamp(field) ?: return null
    return ts.seconds * 1000 + ts.nanoseconds / 1000000
}

fun DocumentSnapshot.toMessage(): Message? {
    return this.toObject(Message::class.java)?.copy(id = this.id)
}

fun DocumentSnapshot.toAppSession(): AppSession? {
    return this.toObject(AppSession::class.java)?.copy(id = this.id)
}
