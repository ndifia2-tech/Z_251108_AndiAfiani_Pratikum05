package com.veltix.praktikum5

import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.widget.Button
import android.widget.ListView
import android.widget.TextView


class MainActivity : LoggedActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: MahasiswaAdapter
    private lateinit var btnUrutan: Button
    private val dataMahasiswa = mutableListOf<Mahasiswa>()
    private var urutNim = false
    private var jumlahKetukUrut = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)
        adapter = MahasiswaAdapter(this, dataMahasiswa)
        btnUrutan = findViewById(R.id.btnUrutan)
        val listView = findViewById<ListView>(R.id.listMahasiswa)
        listView.adapter = adapter

        findViewById<Button>(R.id.btnTambah).setOnClickListener {
            startActivity(Intent(this, FormActivity::class.java))
        }
        btnUrutan.setOnClickListener {
            urutNim = !urutNim
            jumlahKetukUrut++
            loadData()
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra(DetailActivity.EXTRA_ID, dataMahasiswa[position].id)
            startActivity(intent)
        }

        if (savedInstanceState != null) {
            urutNim = savedInstanceState.getBoolean(KEY_URUT_NIM, false)
            jumlahKetukUrut = savedInstanceState.getInt(KEY_JUMLAH_KETUK, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        dataMahasiswa.clear()
        dataMahasiswa.addAll(db.getAllMahasiswa(urutNim))
        adapter.notifyDataSetChanged()
        btnUrutan.text = if (urutNim) "Urut: NIM" else "Urut: Nama"
        findViewById<TextView>(R.id.tvJudulDaftar).text = "Data Mahasiswa (urut diketuk: $jumlahKetukUrut x)"
        Log.i("Data", "Memuat ${dataMahasiswa.size} baris, urutNim=$urutNim, ketuk=$jumlahKetukUrut")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_URUT_NIM, urutNim)
        outState.putInt(KEY_JUMLAH_KETUK, jumlahKetukUrut)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        urutNim = savedInstanceState.getBoolean(KEY_URUT_NIM, false)
    }

    companion object {
        private const val KEY_URUT_NIM = "urut_nim"
        private const val KEY_JUMLAH_KETUK = "jumlah_ketuk_urut"
    }
}