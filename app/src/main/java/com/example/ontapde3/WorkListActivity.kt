package com.example.ontapde3

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ontapde3.databinding.ActivityWorkListBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorkListActivity : AppCompatActivity() {
    lateinit var binding: ActivityWorkListBinding
    lateinit var adapter: WorkAdapter
    lateinit var db: WorkDatabase
    var workList = MutableLiveData<List<Work>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWorkListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = WorkDatabase.getInstance(this)

        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.workDao().selectAll()

            withContext(Dispatchers.Main) {
                workList.value = list
            }
        }

        adapter = WorkAdapter {
            work -> lifecycleScope.launch(Dispatchers.IO) {
                db.workDao().update(work)
            }
        }
        binding.rvWorkList.layoutManager = LinearLayoutManager(this)
        binding.rvWorkList.adapter = adapter

        workList.observe(this) {
            it?.let {
                adapter.submitList(it)
            }
        }

        binding.btBack.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.workDao().selectAll()

            withContext(Dispatchers.Main) {
                workList.value = list
            }
        }
    }
}