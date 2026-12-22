package com.planejaflow.app

import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView

class PlanAdapter(private var items:List<PlanItem>,private val onEdit:(PlanItem)->Unit,private val onDelete:(PlanItem)->Unit):RecyclerView.Adapter<PlanAdapter.Holder>(){
 class Holder(v:View):RecyclerView.ViewHolder(v){val title:TextView=v.findViewById(R.id.itemTitle);val meta:TextView=v.findViewById(R.id.itemMeta);val status:TextView=v.findViewById(R.id.itemStatus);val edit:Button=v.findViewById(R.id.editButton);val delete:Button=v.findViewById(R.id.deleteButton)}
 override fun onCreateViewHolder(p:ViewGroup,t:Int)=Holder(LayoutInflater.from(p.context).inflate(R.layout.item_plan,p,false))
 override fun getItemCount()=items.size
 override fun onBindViewHolder(h:Holder,p:Int){val x=items[p];h.title.text=x.title;h.meta.text="${x.area} • ${x.owner} • prazo ${x.due}";h.status.text="${x.status} • ${x.priority}";h.edit.setOnClickListener{onEdit(x)};h.delete.setOnClickListener{onDelete(x)}}
 fun update(v:List<PlanItem>){items=v;notifyDataSetChanged()}
}
