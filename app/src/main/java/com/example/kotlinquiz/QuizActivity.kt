package com.example.kotlinquiz

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {
    private val questionList = mutableListOf<Question>()
    private lateinit var progress: TextView
    private lateinit var question: TextView
    private lateinit var answers: List<Button>
    private var current = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)
        progress = findViewById(R.id.progress)
        question = findViewById(R.id.question)
        answers = listOf(
            findViewById<Button>(R.id.answer_one),
            findViewById<Button>(R.id.answer_two),
            findViewById<Button>(R.id.answer_three),
            findViewById<Button>(R.id.answer_four)
        )

        loadQuestionsFromAssets()
        if (questionList.isEmpty()) {
            progress.setText(R.string.load_error)
            answers.forEach { it.visibility = View.GONE }
            return
        }

        if (savedInstanceState != null) {
            current = savedInstanceState.getInt("current").coerceIn(0, questionList.size)
            score = savedInstanceState.getInt("score").coerceIn(0, current)
        }
        showQuestion()
    }

    private fun loadQuestionsFromAssets() {
        questionList.clear()
        try {
            BufferedReader(InputStreamReader(assets.open("questions.txt"), Charsets.UTF_8)).use { reader ->
                while (true) {
                    val line = reader.readLine() ?: break
                    val parts = line.split("|").map { it.trim() }
                    if (parts.size != 6 || parts.take(5).any { it.isBlank() }) continue
                    val correctIndex = parts[5].toIntOrNull() ?: continue
                    if (correctIndex !in 0..3) continue
                    questionList.add(Question(parts[0], parts.subList(1, 5), correctIndex))
                }
            }
        } catch (error: IOException) {
            questionList.clear()
        }
    }

    private fun showQuestion() {
        if (current == questionList.size) {
            progress.setText(R.string.finished)
            question.text = getString(R.string.result, score, questionList.size)
            answers.drop(1).forEach { it.visibility = View.GONE }
            answers.first().setText(R.string.restart)
            answers.first().setOnClickListener {
                current = 0
                score = 0
                showQuestion()
            }
            return
        }

        val item = questionList[current]
        progress.text = getString(R.string.progress, current + 1, questionList.size)
        question.text = item.questionText
        answers.forEachIndexed { index, button ->
            button.visibility = View.VISIBLE
            button.text = item.options[index]
            button.setOnClickListener {
                if (index == item.correctIndex) score++
                current++
                showQuestion()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("current", current)
        outState.putInt("score", score)
    }
}
