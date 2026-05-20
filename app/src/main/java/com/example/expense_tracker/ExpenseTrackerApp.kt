package com.example.expense_tracker

import android.app.Application

class ExpenseTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase will be automatically initialized by the google-services plugin
    }
}
