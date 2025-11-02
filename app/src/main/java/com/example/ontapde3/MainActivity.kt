package com.example.ontapde3

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.example.ontapde3.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var db: WorkDatabase
    var errorMessage = MutableLiveData<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = WorkDatabase.getInstance(this)

        errorMessage.observe(this) {
            it?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btSubmit.setOnClickListener {
            val name = binding.etName.text.toString()
            val desc = binding.etDescription.text.toString()
            val startDate = binding.etStartDate.text.toString()
            val endDate = binding.etEndDate.text.toString()
            val priority = binding.spPriority.selectedItem.toString()

            val isValid = validateWork(name, startDate, endDate)

            if (!isValid) return@setOnClickListener

            val work = Work(
                name = name,
                description = desc,
                startDate = startDate,
                endDate = endDate,
                priority = priority,
                completed = false,
            )

            lifecycleScope.launch(Dispatchers.IO) {
                db.workDao().insert(work)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Thêm thành công", Toast.LENGTH_SHORT).show()
                    var i = Intent(this@MainActivity, WorkListActivity::class.java)
                    startActivity(i)
                }
            }
        }
    }

    private fun validateWork(name: String, startDate: String, endDate: String): Boolean {
        if (name.isBlank()) {
            errorMessage.value = "Tên không được để trống"
            return false
        }

        if (startDate.isBlank() || !isValidateDate(startDate)) {
            errorMessage.value = "Ngày bắt đầu không đúng định dạng"
            return false
        }

        if (endDate.isBlank() || !isValidateDate(endDate)) {
            errorMessage.value = "Ngày kết thúc không đúng định dạng"
            return false
        }

        return true
    }

    private fun isValidateDate(date: String): Boolean {
        try {
            val formatter = SimpleDateFormat("dd/mm/yyyy", Locale.getDefault())
            formatter.parse(date)
            return true
        } catch (_: ParseException) {
            return false
        }
    }
}