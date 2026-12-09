package com.example.jsonlab21

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONException

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: PlantAdapter
    private var allPlants: List<Plant> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvPlants = findViewById<RecyclerView>(R.id.rvPlants)
        val tvAvg = findViewById<TextView>(R.id.tvAvg)
        val etFilter = findViewById<EditText>(R.id.etFilter)
        val etNewName = findViewById<EditText>(R.id.etNewName)
        val etNewHeight = findViewById<EditText>(R.id.etNewHeight)
        val etNewWater = findViewById<EditText>(R.id.etNewWater)
        val etNewLight = findViewById<EditText>(R.id.etNewLight)
        val tvJson = findViewById<TextView>(R.id.tvJson)

        adapter = PlantAdapter(emptyList())
        rvPlants.layoutManager = LinearLayoutManager(this)
        rvPlants.adapter = adapter

        // 1. Читаем файл res/raw/data.json и разбираем его
        try {
            val jsonText = resources.openRawResource(R.raw.data)
                .bufferedReader().use { it.readText() }
            allPlants = PlantParser.parse(jsonText)
            adapter.update(allPlants)
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка разбора JSON: ${e.message}",
                Toast.LENGTH_LONG).show()
        }

        // 6. Среднее значение heightCm
        updateAverage(tvAvg)

        // 4. Фильтр: heightCm строго больше введённого числа
        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            val text = etFilter.text.toString().trim()
            if (text.isEmpty()) {
                etFilter.error = "Введите число"
                return@setOnClickListener
            }
            val min = text.toIntOrNull()
            if (min == null) {
                etFilter.error = "Это не число"
                return@setOnClickListener
            }
            adapter.update(allPlants.filter { it.heightCm > min })
        }

        // 5. Сортировка по name по алфавиту
        findViewById<Button>(R.id.btnSort).setOnClickListener {
            adapter.update(allPlants.sortedBy { it.name.lowercase() })
        }

        // 7. Новая запись из полей ввода + JSON-строка с отступами
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            val name = etNewName.text.toString().trim()
            val heightText = etNewHeight.text.toString().trim()
            if (name.isEmpty()) {
                etNewName.error = "Введите название"
                return@setOnClickListener
            }
            val height = heightText.toIntOrNull()
            if (height == null) {
                etNewHeight.error = "Введите высоту числом"
                return@setOnClickListener
            }

            val newPlant = Plant(
                id = (allPlants.maxOfOrNull { it.id } ?: 0) + 1,
                name = name,
                heightCm = height,
                flowering = false,
                care = Care(
                    water = etNewWater.text.toString().trim().ifEmpty { "не указано" },
                    light = etNewLight.text.toString().trim().ifEmpty { "не указано" }
                ),
                colors = emptyList()
            )
            allPlants = allPlants + newPlant
            adapter.update(allPlants)
            updateAverage(tvAvg)

            try {
                val json = PlantParser.toJson(allPlants)   // с отступами
                Log.i("JSON_LAB", json)                    // в Logcat
                tvJson.text = json                         // на экран
                tvJson.visibility = View.VISIBLE
            } catch (e: JSONException) {
                Toast.makeText(this, "Не удалось собрать JSON: ${e.message}",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateAverage(tvAvg: TextView) {
        if (allPlants.isEmpty()) {
            tvAvg.text = "Средняя высота: нет данных"
        } else {
            val avg = allPlants.sumOf { it.heightCm }.toDouble() / allPlants.size
            tvAvg.text = String.format("Средняя высота: %.1f см", avg)
        }
    }
}
