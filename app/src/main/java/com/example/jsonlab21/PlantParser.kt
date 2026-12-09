package com.example.jsonlab21

import org.json.JSONArray
import org.json.JSONObject

object PlantParser {

    fun parse(jsonText: String): List<Plant> {
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("plants")
        val plants = ArrayList<Plant>()

        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val careObj = o.getJSONObject("care")
            val colors = ArrayList<String>()
            val colorsArr = o.getJSONArray("colors")
            for (j in 0 until colorsArr.length()) {
                colors.add(colorsArr.getString(j))
            }
            plants.add(
                Plant(
                    id = o.getInt("id"),
                    name = o.getString("name"),
                    heightCm = o.getInt("heightCm"),
                    flowering = o.optBoolean("flowering", false),
                    care = Care(
                        water = careObj.optString("water", ""),
                        light = careObj.optString("light", "")
                    ),
                    colors = colors
                )
            )
        }
        return plants
    }

    /** Собирает список обратно в JSON-строку с отступами (2 пробела) */
    fun toJson(plants: List<Plant>): String {
        val arr = JSONArray()
        for (p in plants) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("heightCm", p.heightCm)
            o.put("flowering", p.flowering)
            o.put("care", JSONObject()
                .put("water", p.care.water)
                .put("light", p.care.light))
            o.put("colors", JSONArray(p.colors))
            arr.put(o)
        }
        return JSONObject()
            .put("plants", arr)
            .put("total", plants.size)
            .toString(2)
    }
}
