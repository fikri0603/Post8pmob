package com.fikri.post8pmob

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fikri.post8pmob.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var bookAdapter: BookAdapter
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        setupRecyclerView()

        binding.fabAddBooks.setOnClickListener {
            showAddBookDialog()
        }

        loadBooksFromFirebase()
    }

    private fun setupRecyclerView() {
        bookAdapter = BookAdapter()
        binding.rvBooks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = bookAdapter
            setHasFixedSize(true)
        }
    }

    private fun showAddBookDialog() {
        AddBookDialog(
            context = this,
            booksRef = booksRef
        ).show()
    }

    private fun loadBooksFromFirebase() {
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val booksList = mutableListOf<Pair<String, Book>>()

                for (bookSnapshot in snapshot.children) {
                    val book = bookSnapshot.getValue(Book::class.java)
                    book?.let {
                        booksList.add(Pair(bookSnapshot.key ?: "", it))
                    }
                }

                bookAdapter.updateBooks(booksList)
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        }

        booksRef.addValueEventListener(valueEventListener!!)
    }

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            booksRef.removeEventListener(it)
        }
    }
}