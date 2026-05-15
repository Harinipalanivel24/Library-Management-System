package com.example.librarymanagementsystem

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BorrowActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var recyclerView: RecyclerView
    private lateinit var countCurrently: TextView
    private lateinit var countOverdue: TextView
    private lateinit var countReturned: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_borrow)

        db   = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        recyclerView   = findViewById(R.id.borrowedBooksRecyclerView)
        countCurrently = findViewById(R.id.countCurrently)
        countOverdue   = findViewById(R.id.countOverdue)
        countReturned  = findViewById(R.id.countReturned)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadBorrowedBooks()
    }

    private fun loadBorrowedBooks() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("borrowed_books")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                var currently = 0
                var overdue   = 0
                var returned  = 0

                snapshot.documents.forEach { doc ->
                    when (doc.getString("status")) {
                        "borrowed"  -> currently++
                        "overdue"   -> overdue++
                        "returned"  -> returned++
                    }
                }

                countCurrently.text = currently.toString()
                countOverdue.text   = overdue.toString()
                countReturned.text  = returned.toString()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
