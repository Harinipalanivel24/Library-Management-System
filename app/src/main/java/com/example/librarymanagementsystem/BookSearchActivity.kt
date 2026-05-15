package com.example.librarymanagementsystem

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.FirebaseFirestore

class BookSearchActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var searchInput: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var noResultsText: TextView
    private lateinit var filterChipsContainer: LinearLayout
    private lateinit var adapter: BookAdapter

    private val allBooks = mutableListOf<Book>()
    private val filteredBooks = mutableListOf<Book>()
    private var selectedGenre: String = "All"

    private val genres = listOf(
        "All", "Fiction", "Science", "History",
        "Technology", "Romance", "Mystery", "Biography"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_search)

        db = FirebaseFirestore.getInstance()
        searchInput = findViewById(R.id.searchInput)
        recyclerView = findViewById(R.id.searchResultsRecyclerView)
        noResultsText = findViewById(R.id.noResultsText)
        filterChipsContainer = findViewById(R.id.filterChipsContainer)

        setupRecyclerView()
        setupGenreChips()
        setupSearchListener()
        loadAllBooks()
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(filteredBooks) { book ->
            // Navigate to BookListActivity since BookDetailActivity doesn't exist
            val intent = Intent(this, BookDetailActivity::class.java)
            intent.putExtra("bookId", book.id)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupGenreChips() {
        genres.forEach { genre ->
            val chip = Chip(this)
            chip.text = genre
            chip.isCheckable = true
            chip.isChecked = (genre == "All")
            chip.setOnClickListener {
                selectedGenre = genre
                filterBooks(searchInput.text.toString())
            }
            filterChipsContainer.addView(chip)
        }
    }

    private fun setupSearchListener() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterBooks(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filterBooks(query: String) {
        filteredBooks.clear()
        allBooks.forEach { book ->
            val matchesQuery = query.isEmpty() ||
                    book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true)

            val matchesGenre = selectedGenre == "All" ||
                    book.genre.equals(selectedGenre, ignoreCase = true)

            if (matchesQuery && matchesGenre) {
                filteredBooks.add(book)
            }
        }
        adapter.notifyDataSetChanged()
        noResultsText.visibility = if (filteredBooks.isEmpty()) View.VISIBLE else View.GONE
        recyclerView.visibility = if (filteredBooks.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun loadAllBooks() {
        db.collection("books")
            .orderBy("title")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Error loading books: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                allBooks.clear()
                snapshot?.documents?.forEach { doc ->
                    val book = doc.toObject(Book::class.java)?.copy(id = doc.id)
                    book?.let { allBooks.add(it) }
                }
                filterBooks(searchInput.text.toString())
            }
    }
}