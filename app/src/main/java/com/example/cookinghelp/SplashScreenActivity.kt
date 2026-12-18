package com.example.cookinghelp

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.BounceInterpolator
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashScreenActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private val abrirLogin = Runnable {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_splash_screen)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->

            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        animarLetras()
        animarAluno()

        // Abrir o Login depois de 10 segundos
        handler.postDelayed(abrirLogin, 10_000L)
    }

    private fun animarLetras() {

        val letras = listOf(
            findViewById<TextView>(R.id.letraC),
            findViewById<TextView>(R.id.letraO1),
            findViewById<TextView>(R.id.letraO2),
            findViewById<TextView>(R.id.letraK),
            findViewById<TextView>(R.id.letraI),
            findViewById<TextView>(R.id.letraN),
            findViewById<TextView>(R.id.letraG),
            findViewById<TextView>(R.id.letraH),
            findViewById<TextView>(R.id.letraE),
            findViewById<TextView>(R.id.letraL),
            findViewById<TextView>(R.id.letraP)
        )

        letras.forEachIndexed { index, letra ->

            letra.alpha = 0f
            letra.translationY = -700f
            letra.rotation = -90f

            val queda = ObjectAnimator.ofFloat(
                letra,
                View.TRANSLATION_Y,
                -700f,
                0f
            )

            val rotacao = ObjectAnimator.ofFloat(
                letra,
                View.ROTATION,
                -90f,
                0f
            )

            val aparecer = ObjectAnimator.ofFloat(
                letra,
                View.ALPHA,
                0f,
                1f
            )

            val animacao = AnimatorSet()

            animacao.playTogether(
                queda,
                rotacao,
                aparecer
            )

            animacao.duration = 500L
            animacao.startDelay = index * 350L
            animacao.interpolator = BounceInterpolator()

            animacao.start()
        }
    }

    private fun  animarAluno() {

        val aluno = findViewById<TextView>(R.id.txtAluno)

        aluno.alpha = 0f

        val aparecer = ObjectAnimator.ofFloat(
            aluno,
            View.ALPHA,
            0f,
            1f
        )

        aparecer.duration = 1000L
        aparecer.startDelay = 4500L

        aparecer.start()
    }

    override fun onDestroy() {
        super.onDestroy()

        handler.removeCallbacks { abrirLogin }
    }
}
