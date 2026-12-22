package com.planejaflow.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PlanStore(context: Context) {
    private val prefs=context.getSharedPreferences("planejaflow",Context.MODE_PRIVATE)
    fun load():MutableList<PlanItem>{
        val arr=JSONArray(prefs.getString("items","[]")); val out=mutableListOf<PlanItem>()
        for(i in 0 until arr.length()){val o=arr.getJSONObject(i);out.add(PlanItem(o.getString("id"),o.getString("title"),o.getString("area"),o.getString("owner"),o.getString("priority"),o.optString("start"),o.getString("due"),o.getString("status"),o.optDouble("budget"),o.optString("objective"),o.optString("notes")))}
        return out
    }
    fun save(items:List<PlanItem>){val arr=JSONArray();items.forEach{x->arr.put(JSONObject().apply{put("id",x.id);put("title",x.title);put("area",x.area);put("owner",x.owner);put("priority",x.priority);put("start",x.start);put("due",x.due);put("status",x.status);put("budget",x.budget);put("objective",x.objective);put("notes",x.notes)})};prefs.edit().putString("items",arr.toString()).apply()}
}
