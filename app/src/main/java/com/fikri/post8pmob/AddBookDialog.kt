package com.fikri.post8pmob

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Button
import android.widget.Toast
import com.fikri.post8pmob.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        dialogBinding.editTextRelease.setOnClickListener {
            showDatePicker(dialogBinding)
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Tugas Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            val cancelButton = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)

            saveButton.setOnClickListener {
                handleAddBook(dialogBinding, dialog, saveButton)
            }

            cancelButton.setOnClickListener {
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDatePicker(binding: UploadDialogBinding) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
            },
            year, month, day
        )

        datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    private fun handleAddBook(
        binding: UploadDialogBinding,
        dialog: androidx.appcompat.app.AlertDialog,
        button: Button
    ) {
        val title = binding.editTextTitleBook.text.toString().trim()
        val description = binding.editTextDescription.text.toString().trim()
        val deadline = binding.editTextRelease.text.toString().trim()

        when {
            title.isEmpty() -> {
                binding.editTextTitleBook.error = "Judul tugas tidak boleh kosong"
                binding.editTextTitleBook.requestFocus()
            }
            deadline.isEmpty() -> {
                binding.editTextRelease.error = "Deadline tidak boleh kosong"
                binding.editTextRelease.requestFocus()
            }
            else -> {
                button.isEnabled = false
                saveDataToFirebase(title, description, deadline, dialog, button)
            }
        }
    }

    private fun saveDataToFirebase(
        title: String,
        description: String,
        deadline: String,
        dialog: androidx.appcompat.app.AlertDialog,
        button: Button
    ) {
        val id = booksRef.push().key
        val newBook = Book(title, deadline, description)

        id?.let {
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                    button.isEnabled = true
                }
        }
    }
}