package com.safenest.parent.data.network

import java.io.IOException

class OfflineException(message: String = "No network connection available") : IOException(message)
