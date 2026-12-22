package com.planejaflow.app

import android.content.*
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.File
import java.text.NumberFormat
import java.util.*

class MainActivity:AppCompatActivity(){
 private lateinit var store:PlanStore; private var items=mutableListOf<PlanItem>(); private var editing:String?=null
 override fun onCreate(b:Bundle?){super.onCreate(b);setContentView(R.layout.activity_main);store=PlanStore(this);items=store.load();findViewById<BottomNavigationView>(R.id.bottomNav).setOnItemSelectedListener{when(it.itemId){R.id.nav_dashboard->dashboard();R.id.nav_form->form();else->list()};true};findViewById<Button>(R.id.exportButton).setOnClickListener{exportCsv()};dashboard()}
 private fun swap(layout:Int):View{val c=findViewById<ViewGroup>(R.id.container);c.removeAllViews();return layoutInflater.inflate(layout,c,true)}
 private fun dashboard(){val v=swap(R.layout.view_dashboard);val done=items.count{it.status=="Concluído"};val doing=items.count{it.status=="Em andamento"};v.findViewById<TextView>(R.id.totalText).text=items.size.toString();v.findViewById<TextView>(R.id.summaryText).text="$doing em andamento • $done concluídas";v.findViewById<TextView>(R.id.budgetText).text=NumberFormat.getCurrencyInstance(Locale("pt","BR")).format(items.sumOf{it.budget});v.findViewById<TextView>(R.id.deadlineText).text=items.filter{it.status!="Concluído"}.sortedBy{it.due}.take(5).joinToString("

"){"${it.title} - ${it.due}"}.ifBlank{"Nenhum prazo cadastrado."}}
 private fun form(item:PlanItem?=null){val v=swap(R.layout.view_form);editing=item?.id;val priorities=listOf("Baixa","Média","Alta","Crítica");val statuses=listOf("Planejado","Em andamento","Concluído","Atrasado");val pr=v.findViewById<Spinner>(R.id.priorityInput);val st=v.findViewById<Spinner>(R.id.statusInput);pr.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,priorities);st.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,statuses);fun set(id:Int,s:String)=v.findViewById<EditText>(id).setText(s);item?.let{set(R.id.titleInput,it.title);set(R.id.areaInput,it.area);set(R.id.ownerInput,it.owner);set(R.id.startInput,it.start);set(R.id.dueInput,it.due);set(R.id.budgetInput,it.budget.toString());set(R.id.objectiveInput,it.objective);set(R.id.notesInput,it.notes);pr.setSelection(priorities.indexOf(it.priority));st.setSelection(statuses.indexOf(it.status))};v.findViewById<Button>(R.id.saveButton).setOnClickListener{val title=v.findViewById<EditText>(R.id.titleInput).text.toString().trim();val area=v.findViewById<EditText>(R.id.areaInput).text.toString().trim();val owner=v.findViewById<EditText>(R.id.ownerInput).text.toString().trim();val due=v.findViewById<EditText>(R.id.dueInput).text.toString().trim();if(title.isBlank()||area.isBlank()||owner.isBlank()||due.isBlank()){Toast.makeText(this,"Preencha atividade, área, responsável e prazo.",Toast.LENGTH_LONG).show();return@setOnClickListener};val x=PlanItem(editing?:UUID.randomUUID().toString(),title,area,owner,pr.selectedItem.toString(),v.findViewById<EditText>(R.id.startInput).text.toString(),due,st.selectedItem.toString(),v.findViewById<EditText>(R.id.budgetInput).text.toString().replace(',','.').toDoubleOrNull()?:0.0,v.findViewById<EditText>(R.id.objectiveInput).text.toString(),v.findViewById<EditText>(R.id.notesInput).text.toString());val i=items.indexOfFirst{it.id==x.id};if(i>=0)items[i]=x else items.add(0,x);store.save(items);editing=null;Toast.makeText(this,"Planejamento salvo.",Toast.LENGTH_SHORT).show();list()}}
 private fun list(){val v=swap(R.layout.view_list);val rv=v.findViewById<RecyclerView>(R.id.recycler);rv.layoutManager=LinearLayoutManager(this);val ad=PlanAdapter(items,{form(it)},{x->AlertDialog.Builder(this).setTitle("Excluir registro?").setMessage(x.title).setNegativeButton("Cancelar",null).setPositiveButton("Excluir"){_,_->items.removeAll{it.id==x.id};store.save(items);list()}.show()});rv.adapter=ad;v.findViewById<EditText>(R.id.searchInput).addTextChangedListener{q->val s=q.toString().lowercase();ad.update(items.filter{listOf(it.title,it.area,it.owner).any{z->z.lowercase().contains(s)}})}}
 private fun exportCsv(){if(items.isEmpty()){Toast.makeText(this,"Não há dados para exportar.",Toast.LENGTH_SHORT).show();return};fun q(s:Any?)=""${s.toString().replace(""","""")}"";val csv=buildString{appendLine("Atividade;Área;Responsável;Prioridade;Início;Prazo;Status;Orçamento;Objetivo;Observações");items.forEach{appendLine(listOf(it.title,it.area,it.owner,it.priority,it.start,it.due,it.status,it.budget,it.objective,it.notes).joinToString(";"){v->q(v)})}};val f=File(cacheDir,"planejamento.csv");f.writeText("﻿$csv");val uri=androidx.core.content.FileProvider.getUriForFile(this,"$packageName.provider",f);startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/csv";putExtra(Intent.EXTRA_STREAM,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Compartilhar planilha"))}
}
