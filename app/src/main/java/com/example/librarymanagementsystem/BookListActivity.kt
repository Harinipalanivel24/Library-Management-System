package com.example.librarymanagementsystem

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class BookListActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var recyclerView: RecyclerView
    private val bookList = mutableListOf<Book>()  // ✅ Book class fixed
    private lateinit var adapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_list)

        db = FirebaseFirestore.getInstance()

        recyclerView = findViewById(R.id.booksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // ✅ Fix: pass onBookClick lambda as required by BookAdapter
        adapter = BookAdapter(bookList) { book ->
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("bookId", book.id)
            startActivity(intent)
        }

        recyclerView.adapter = adapter
        loadBooks()
    }

    private fun loadBooks() {
        db.collection("books")
            .orderBy("title")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                bookList.clear()
                snapshot?.documents?.forEach { doc ->
                    val title = doc.getString("title") ?: ""
                    val author = doc.getString("author") ?: ""
                    val genre = doc.getString("genre") ?: ""
                    val description = doc.getString("description") ?: ""
                    val isAvailable = doc.getBoolean("isAvailable") ?: true
                    val coverUrl = doc.getString("coverUrl") ?: ""
                    bookList.add(
                        Book(
                            id = doc.id,
                            title = title,
                            author = author,
                            genre = genre,
                            description = description,
                            isAvailable = isAvailable,
                            coverUrl = coverUrl
                        )
                    )
                }
                adapter.notifyDataSetChanged()
            }
    }
}

