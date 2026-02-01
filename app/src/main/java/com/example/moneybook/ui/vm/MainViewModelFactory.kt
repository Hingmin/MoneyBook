package com.example.moneybook.ui.vm

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.moneybook.data.local.AppDatabase
import com.example.moneybook.data.repo.TxRepository

class MainViewModelFactory(
    private val app: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.get(app)
        val repo = TxRepository(db.txDao())
        return MainViewModel(repo) as T
    }
}
