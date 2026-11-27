package com.hairline.tracker

import android.app.Application
import com.hairline.tracker.data.HairlineDatabase
import com.hairline.tracker.data.HairlineRepository

class HairlineApp : Application() {
    val database: HairlineDatabase by lazy { HairlineDatabase.getInstance(this) }
    val repository: HairlineRepository by lazy {
        HairlineRepository(this, database.hairlineDao())
    }
}
